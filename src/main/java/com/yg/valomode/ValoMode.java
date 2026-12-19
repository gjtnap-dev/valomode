package com.yg.valomode;

import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import com.phasetranscrystal.fpsmatch.core.data.save.FPSMDataManager;
import com.phasetranscrystal.fpsmatch.core.data.save.SaveHolder;
import com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMapEvent;
import com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMSaveDataEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * ValoMode —— 基于 FPSMatch 的 Valorant 风格回合模式。
 *
 * <p>地图持久化：数据通过 FPSMatch 的 SaveHolder 读写。读取完成的时间点晚于
 * ServerStartedEvent，所以恢复动作延后到读取完成之后的第一个 tick 执行。
 */
@Mod(ValoMode.MODID)
public class ValoMode {


    public static final String MODID = "valomode";
    public static final Logger LOG = LoggerFactory.getLogger("ValoMode");
    public static final String SAVE_KEY = "valorant_maps";
    /** 近战每次挥击对冰墙造成的伤害（冰墙 80 / 强化 120 血，约 5~8 刀打碎）。 */
    private static final float MELEE_BARRIER_DAMAGE = 16f;

    private static final List<ValorantMapData> PENDING = new ArrayList<>();
    private static volatile boolean dataLoaded = false;
    private static volatile boolean restored = false;
    /** 玩家上一次的挥击计时，用于检测近战起手。 */
    private static final java.util.Map<java.util.UUID, Integer> lastSwingTime =
            new java.util.concurrent.ConcurrentHashMap<>();

    @SuppressWarnings("removal")
    public ValoMode() {
        net.minecraftforge.eventbus.api.IEventBus modBus =
                net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        ValoItems.ITEMS.register(modBus);
        ValoMenus.MENUS.register(modBus);
        ValoSounds.SOUNDS.register(modBus);
        MinecraftForge.EVENT_BUS.register(this);
        ValoNetwork.register();
        ValoConfig.load();
        ValoConfig.apply();
    }

    // ------------------------------------------------------------- gametype

    @SubscribeEvent
    public void onRegisterFPSMap(RegisterFPSMapEvent event) {
        try {
            event.registerGameType(ValorantMap.GAME_TYPE,
                    (level, mapName, area) -> new ValorantMap(level, mapName, area));
            LOG.info("[ValoMode] registered game type '{}'", ValorantMap.GAME_TYPE);
        } catch (Throwable t) {
            LOG.error("[ValoMode] failed to register game type", t);
        }
    }

    // ------------------------------------------------------------ save data

    @SubscribeEvent
    public void onRegisterSaveData(RegisterFPSMSaveDataEvent event) {
        try {
            SaveHolder<ValorantMapStore> holder = new SaveHolder.Builder<>(ValorantMapStore.CODEC)
                    .withReadHandler(store -> {
                        PENDING.clear();
                        if (store != null && store.maps() != null) {
                            PENDING.addAll(store.maps());
                        }
                        dataLoaded = true;
                        LOG.info("[ValoMode] loaded {} saved map(s)", PENDING.size());
                    })
                    .withWriteHandler((FPSMDataManager mgr) -> {
                        LOG.info("[ValoMode] writing {} map(s) to save", PENDING.size());
                        mgr.saveData(new ValorantMapStore(new ArrayList<>(PENDING)), SAVE_KEY, true);
                    })
                    .isGlobal(false)
                    .build();
            event.registerData(ValorantMapStore.class, SAVE_KEY, holder);
            LOG.info("[ValoMode] registered save data '{}'", SAVE_KEY);
        } catch (Throwable t) {
            LOG.error("[ValoMode] failed to register save data", t);
        }
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        restored = false;   // 等数据读完后由 tick 恢复
    }

    /** 服务器关闭前务必还原所有屏障，避免残留到存档里。 */
    @SubscribeEvent
    public void onServerStopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        try {
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                map.forceStop();
            }
            LOG.info("[ValoMode] cleaned up all maps on server stop");
        } catch (Throwable t) {
            LOG.warn("[ValoMode] cleanup on server stop failed", t);
        }
    }

    /** 存档读取完成后的第一个 tick 里恢复地图。 */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || restored || !dataLoaded) {
            return;
        }
        if (!FPSMCore.initialized()) {
            return;
        }
        restored = true;
        try {
            var server = event.getServer();
            if (server == null) {
                return;
            }
            ServerLevel level = server.overworld();
            int count = 0;
            for (ValorantMapData data : new ArrayList<>(PENDING)) {
                if (FPSMCore.getInstance().getMapByName(data.mapName()).isPresent()) {
                    continue;
                }
                restoreMap(level, data);
                count++;
            }
            LOG.info("[ValoMode] restored {} map(s) from save", count);
        } catch (Throwable t) {
            LOG.error("[ValoMode] failed to restore saved maps", t);
        }
    }

    private static void restoreMap(ServerLevel level, ValorantMapData data) {
        AreaData area = new AreaData(data.pos1(), data.pos2());
        ValorantMap map = new ValorantMap(level, data.mapName(), area);
        if (data.attackerSpawns() != null) {
            for (SpawnPointData sp : data.attackerSpawns()) {
                map.getMapTeams().defineSpawnPoint(ValorantMap.TEAM_ATK, sp);
            }
        }
        if (data.defenderSpawns() != null) {
            for (SpawnPointData sp : data.defenderSpawns()) {
                map.getMapTeams().defineSpawnPoint(ValorantMap.TEAM_DEF, sp);
            }
        }
        if (data.barrierAreas() != null) {
            for (AreaData b : data.barrierAreas()) {
                map.addBarrierArea(b);
            }
        }
        if (data.bombAreas() != null) {
            for (AreaData b : data.bombAreas()) {
                map.addBombArea(b);
            }
        }
        if (data.orbSpawns() != null) {
            for (BlockPos p : data.orbSpawns()) {
                map.addOrbSpawn(p);
            }
        }
        // 大厅（等待区）
        data.lobbyOrigin().ifPresent(map::setLobbyOrigin);
        FPSMCore.getInstance().registerMap(ValorantMap.GAME_TYPE, map);
        LOG.info("[ValoMode] restored map '{}' ({} barrier, {} bombsite, {} orb spawn)",
                data.mapName(),
                data.barrierAreas() == null ? 0 : data.barrierAreas().size(),
                data.bombAreas() == null ? 0 : data.bombAreas().size(),
                data.orbSpawns() == null ? 0 : data.orbSpawns().size());
    }

    // ------------------------------------------------------- pending access

    public static List<ValorantMapData> pending() {
        return PENDING;
    }

    /** 记录/更新一座地图的持久化数据（改完立即触发一次保存）。 */
    public static void remember(ValorantMap map) {
        try {
            var atk = map.getMapTeams().getSpawnPointsByTeam(ValorantMap.TEAM_ATK);
            var def = map.getMapTeams().getSpawnPointsByTeam(ValorantMap.TEAM_DEF);
            PENDING.removeIf(d -> d.mapName().equals(map.getMapName()));
            PENDING.add(new ValorantMapData(map.getMapName(),
                    map.mapArea.pos1(), map.mapArea.pos2(),
                    new ArrayList<>(atk == null ? List.of() : atk),
                    new ArrayList<>(def == null ? List.of() : def),
                    new ArrayList<>(map.barrierAreas()),
                    new ArrayList<>(map.bombAreas()),
                    new ArrayList<>(map.orbSpawns()),
                    java.util.Optional.ofNullable(map.lobbyOrigin())));
            saveNow();
        } catch (Throwable t) {
            LOG.warn("[ValoMode] remember map failed", t);
        }
    }

    /** 立即落盘（不等服务器关闭）。 */
    public static void saveNow() {
        try {
            if (!FPSMCore.initialized()) {
                return;
            }
            FPSMCore.getInstance().getFPSMDataManager()
                    .saveData(new ValorantMapStore(new ArrayList<>(PENDING)), SAVE_KEY, true);
            LOG.info("[ValoMode] saved {} map(s)", PENDING.size());
        } catch (Throwable t) {
            LOG.warn("[ValoMode] saveNow failed", t);
        }
    }

    // ----------------------------------------------------------- lifecycle

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ValoCommand.register(event.getDispatcher());
    }

    /** 防守方不能拾取 Spike 掉落物；比赛中也不能捡其他东西。 */
    @SubscribeEvent
    public void onItemPickup(net.minecraftforge.event.entity.player.EntityItemPickupEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            var itemEntity = event.getItem();
            if (itemEntity == null) {
                return;
            }
            ItemStack stack = itemEntity.getItem();
            if (!FPSMCore.initialized()) {
                return;
            }
            // 能量球：永不可直接拾取，靠距离引导（见 tickUltOrbs）
            if (stack.is(ValoItems.ENERGY_ORB.get())) {
                event.setCanceled(true);
                return;
            }
            boolean isSpike = stack.is(ValoItems.SPIKE.get());
            boolean isGun = stack.getItem() instanceof com.tacz.guns.item.ModernKineticGunItem;
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) {
                    continue;
                }
                if (isSpike) {
                    // 守方不能拿 Spike
                    if (map.isDefenderPublic(sp)) {
                        event.setCanceled(true);
                        return;
                    }
                    // 拿到 Spike 后立即归位到 8 号槽，
                    // 避免它占用技能槽被当成充能计入
                    com.yg.valomode.ValorantMap finalMap = map;
                    sp.server.execute(() -> {
                        try {
                            finalMap.normalizeSpikeSlotPublic(sp);
                        } catch (Throwable ignored) {
                        }
                    });
                } else {
                    // 枪由 mod 的捡枪系统处理（F 键 / 空槽自动），
                    // 原版自动拾取一律取消，避免装进随便一个格子
                    event.setCanceled(true);
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] item pickup guard failed", t);
        }
    }

    /** 比赛中只允许丢枪；技能和刀不能丢。 */
    @SubscribeEvent
    public void onItemToss(net.minecraftforge.event.entity.item.ItemTossEvent event) {
        try {
            if (!(event.getPlayer() instanceof ServerPlayer sp)) {
                return;
            }
            ItemStack stack = event.getEntity().getItem();
            // Spike 与枪允许丢出
            if (stack.is(ValoItems.SPIKE.get())
                    || stack.getItem() instanceof com.tacz.guns.item.ModernKineticGunItem) {
                if (!FPSMCore.initialized()) {
                    return;
                }
                for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                    if (map.checkGameHasPlayer(sp) && map.isMatchRunning()) {
                        map.onWeaponDropped(sp, stack);
                        return;
                    }
                }
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(sp) && map.isMatchRunning()) {
                    event.setCanceled(true);
                    // 取消丢弃时物品已从背包移出，必须还回去
                    ItemStack back = stack.copy();
                    if (sp.getMainHandItem().isEmpty()) {
                        sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, back);
                    } else {
                        sp.getInventory().add(back);
                    }
                    sp.getInventory().setChanged();
                    sp.inventoryMenu.broadcastChanges();
                    sp.containerMenu.broadcastChanges();
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] item toss guard failed", t);
        }
    }

    /** 重生时把比赛中死掉的玩家切成旁观者并贴到队友身上。 */
    /**
     * 玩家进入服务器：若已设置大厅，且比赛未开始，把人送到大厅。
     *
     * <p>这就是「/valo start 之前默认在大厅」实现方式：
     * 玩家进服时自动就位，不用每次手动输命令。
     */
    @SubscribeEvent
    public void onPlayerLoggedIn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.lobbyOrigin() == null) {
                    continue;
                }
                if (map.isMatchRunning()) {
                    continue;
                }
                if (!map.checkGameHasPlayer(sp)) {
                    continue;
                }
                map.teleportToLobby(sp);
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] lobby teleport on join failed", t);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(sp)) {
                    map.onPlayerRespawn(sp);
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] respawn handling failed", t);
        }
    }

    /** 伤害先扣护甲。 */
    @SubscribeEvent
    public void onLivingHurt(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(sp) && map.isMatchRunning()) {
                    // 诊断：打印真实伤害 + 武器 + 血量
                    if (event.getAmount() >= 10f
                            && event.getSource().getEntity() instanceof ServerPlayer dbgAtk) {
                        String gun = "-";
                        try {
                            var g = com.tacz.guns.api.item.IGun.getIGunOrNull(
                                    dbgAtk.getMainHandItem());
                            if (g != null) {
                                var gid = g.getGunId(dbgAtk.getMainHandItem());
                                gun = gid == null ? "?" : gid.getPath();
                            }
                        } catch (Throwable ignored) {
                        }

                    }
                    // 1) 友伤：同队之间任何伤害都不生效（任何阶段）
                    if (event.getSource().getEntity() instanceof ServerPlayer atk
                            && map.sameTeam(sp, atk)) {
                        event.setCanceled(true);
                        return;
                    }
                    // 2) 买枪阶段禁止玩家对玩家造成伤害：
                    //    屏障外的偷袭会破坏经济平衡与每局起点公平
                    if (map.phase() == ValorantMap.Phase.BUY
                            && event.getSource().getEntity() instanceof ServerPlayer attacker
                            && attacker != sp) {
                        event.setCanceled(true);
                        return;
                    }
                    // 统计：敌人造成的有效伤害（受护甲前的实际值）
                    try {
                        if (event.getSource().getEntity() instanceof ServerPlayer atk2
                                && atk2 != sp && !map.sameTeam(sp, atk2)) {
                            map.addDamageDealt(atk2.getUUID(), event.getAmount());
                        }
                    } catch (Throwable ignored) {
                    }
                    event.setAmount(map.applyArmor(sp, event.getAmount()));
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] armor damage handling failed", t);
        }
    }

    /**
     * 把 TACZ 子弹伤害归一化到 Valorant 官方数值，并处理「一发子弹同时命中头与身体」的双次结算。
     *
     * <p>实测：TACZ 头部伤害 = 身体 × 1.5（json 里的 head_shot_multiplier 不生效）。
     * 因此用 「实际值 / 官方身体值」的比值判断部位，再用同 tick 去重保证总伤害 = 单部位最大值。
     *
     * @return 本次应当生效的伤害；-1 表示不归一化
     */
    /**
     * 同一 tick 内同一受害者的 TACZ 伤害去重。
     *
     * <p>一发子弹可能对头部与身体分别结算，两笔叠加会导致超额伤害。
     * 这里保留两笔中的最大值，第二笔只补差额。
     *
     * @return 本次应生效的伤害；-1 表示不处理
     */
    /**
     * 接管 TACZ 子弹的伤害数值，输出 Valorant 官方值。
     *
     * <p>这是**零 Mixin** 的切入点。TACZ 的 {@code EntityHurtByGunEvent.Pre}
     * 在拆分伤害之前触发，并同时提供：
     * <ul>
     *   <li>{@link net.minecraftforge.eventbus.api.Event#isCanceled()} —— 可取消</li>
     *   <li>{@code isHeadShot()} —— TACZ 自己判定的爆头结果</li>
     *   <li>{@code setBaseAmount(float)} —— 未乘爆头倍率的基础伤害</li>
     *   <li>{@code setHeadshotMultiplier(float)} —— 爆头倍率</li>
     * </ul>
     *
     * <p>事件之后的字节码（{@code EntityKineticBullet} offset 338-348）是：
     * <pre>
     *   if (isHeadShot) damage = damage * headMult;
     *   tacAttackEntity(multipart, damage, sources);   // 再按 armorIgnore 拆成两笔
     * </pre>
     * 因此只要在这里设好「官方身体值」与「官方爆头倍率」，
     * 最终伤害与后续的护甲拆分都由 TACZ 自己完成，不需要额外干预。
     */
    @SubscribeEvent
    public void onGunHurt(com.tacz.guns.api.event.common.EntityHurtByGunEvent.Pre event) {
        try {
            if (event.getLogicalSide() != net.minecraftforge.fml.LogicalSide.SERVER) {
                return;
            }
            var gunId = event.getGunId();
            if (gunId == null) {
                return;
            }
            String path = gunId.getPath();
            Float body = ValoGunStats.bodyDamage(path);
            if (body == null) {
                return;
            }
            Float mult = ValoGunStats.headMultiplier(path);
            float headMult = mult == null ? 1f : mult;

            boolean head = event.isHeadShot();
            float headValue = body * headMult;

            // 事件层仍设置一次（无害，且对某些路径可能有效），
            // 真正的数值由 BulletAttackMixin 在 tacAttackEntity 入口替换
            event.setBaseAmount(body);
            event.setHeadshotMultiplier(headMult);
            ValoGunContext.arm(head, body, headValue);
            ValoLog.dbg("[ValoGun] gun={} head={} official={}", path, head,
                    String.format("%.1f", headValue));
        } catch (Throwable t) {
            LOG.debug("[ValoMode] gun hurt override failed", t);
        }
    }

    /** 子弹命中方块 → 若该位置有冰墙，用子弹伤害打冰墙。 */
    @SubscribeEvent
    public void onAmmoHitBlock(com.tacz.guns.api.event.server.AmmoHitBlockEvent event) {
        try {
            if (!(event.getLevel() instanceof ServerLevel level)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            BlockPos hitPos = event.getHitResult().getBlockPos();
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.mapArea.isBlockPosInArea(hitPos)) {
                    continue;
                }
                boolean hit = ValoBarrierBreaker.onBulletHitBlock(
                        level, map.mapArea.getAABB(), event.getAmmo(), hitPos);
                if (!hit && level.getGameTime() % 20L == 0L) {
                    ValoLog.dbg("[Barrier] bullet hit block {} but no barrier there", 
                            hitPos.toShortString());
                }
                return;
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] ammo hit block failed", t);
        }
    }

    /** 近战挥击检测冰墙：靠 swingTime 归零判断新的一次挥击。 */
    @SubscribeEvent
    public void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            Integer last = lastSwingTime.put(sp.getUUID(), sp.swingTime);
            if (last == null || sp.swingTime >= last) {
                return;   // 没有新的挥击
            }
            if (!(sp.getMainHandItem().getItem()
                    instanceof me.xjqsh.lrtactical.item.MeleeItem)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(sp) && map.isMatchRunning()) {
                    ValoBarrierBreaker.onMeleeSwing(sp, map.mapArea.getAABB(), MELEE_BARRIER_DAMAGE);
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] melee barrier hit failed", t);
        }
    }
    @SubscribeEvent
    public void onBlockBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent event) {
        try {
            if (!ValoConfig.blockProtection) {
                return;
            }
            if (!(event.getPlayer() instanceof ServerPlayer sp)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.isMatchRunning() && map.checkGameHasPlayer(sp)) {
                    event.setCanceled(true);
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] block break guard failed", t);
        }
    }

    /** 比赛中禁止放置方块。 */
    @SubscribeEvent
    public void onBlockPlace(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent event) {
        try {
            if (!ValoConfig.blockProtection) {
                return;
            }
            if (!(event.getEntity() instanceof ServerPlayer sp)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.isMatchRunning() && map.checkGameHasPlayer(sp)) {
                    event.setCanceled(true);
                    return;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] block place guard failed", t);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer victim)) {
            return;
        }
        ServerPlayer killer = null;
        if (event.getSource().getEntity() instanceof ServerPlayer sp && sp != victim) {
            killer = sp;
        }
        try {
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(victim)) {
                    map.handleKill(victim, killer);
                    map.onPlayerDeath(victim);
                    break;
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] kill credit handling failed", t);
        }
    }
}
