

/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.phasetranscrystal.fpsmatch.core.FPSMCore
 *  com.phasetranscrystal.fpsmatch.core.data.AreaData
 *  com.phasetranscrystal.fpsmatch.core.data.SpawnPointData
 *  com.phasetranscrystal.fpsmatch.core.data.save.SaveHolder
 *  com.phasetranscrystal.fpsmatch.core.data.save.SaveHolder$Builder
 *  com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMSaveDataEvent
 *  com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMapEvent
 *  com.phasetranscrystal.fpsmatch.core.map.BaseMap
 *  com.tacz.guns.api.event.common.EntityHurtByGunEvent$Pre
 *  com.tacz.guns.api.event.server.AmmoHitBlockEvent
 *  com.tacz.guns.api.item.IGun
 *  com.tacz.guns.item.ModernKineticGunItem
 *  me.xjqsh.lrtactical.item.MeleeItem
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.RegisterCommandsEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$ServerTickEvent
 *  net.minecraftforge.event.entity.item.ItemTossEvent
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingTickEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.EntityItemPickupEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerRespawnEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.event.level.BlockEvent$EntityPlaceEvent
 *  net.minecraftforge.event.server.ServerStartedEvent
 *  net.minecraftforge.event.server.ServerStoppingEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package com.yg.valomode;

import com.mojang.brigadier.CommandDispatcher;
import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import com.phasetranscrystal.fpsmatch.core.data.save.SaveHolder;
import com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMSaveDataEvent;
import com.phasetranscrystal.fpsmatch.core.event.RegisterFPSMapEvent;
import com.phasetranscrystal.fpsmatch.core.map.BaseMap;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.server.AmmoHitBlockEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.item.ModernKineticGunItem;
import com.yg.valomode.ValoBarrierBreaker;
import com.yg.valomode.ValoCommand;
import com.yg.valomode.ValoConfig;
import com.yg.valomode.ValoGunContext;
import com.yg.valomode.ValoGunStats;
import com.yg.valomode.ValoItems;
import com.yg.valomode.ValoLog;
import com.yg.valomode.ValoMenus;
import com.yg.valomode.ValoNetwork;
import com.yg.valomode.ValoSounds;
import com.yg.valomode.ValorantMap;
import com.yg.valomode.ValorantMapData;
import com.yg.valomode.ValorantMapStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.xjqsh.lrtactical.item.MeleeItem;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value="valomode")
public class ValoMode {

    /** 进服后延迟送到大厅的倒计时（tick）。 */
    private static final java.util.Map<java.util.UUID, Integer> LOBBY_QUEUE = new java.util.concurrent.ConcurrentHashMap<>();
    /** 延迟 tick 数：等玩家完全进入世界再传送。 */
    public static int lobbyTeleportDelay = 40;
    public static final String MODID = "valomode";
    public static final Logger LOG = LoggerFactory.getLogger((String)"ValoMode");
    public static final String SAVE_KEY = "valorant_maps";
    private static final float MELEE_BARRIER_DAMAGE = 16.0f;
    private static final List<ValorantMapData> PENDING = new ArrayList<ValorantMapData>();
    private static volatile boolean dataLoaded = false;
    private static volatile boolean restored = false;
    private static final Map<UUID, Integer> lastSwingTime = new ConcurrentHashMap<UUID, Integer>();

    public ValoMode() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ValoItems.ITEMS.register(modBus);
        ValoMenus.MENUS.register(modBus);
        ValoSounds.SOUNDS.register(modBus);
        MinecraftForge.EVENT_BUS.register((Object)this);
        ValoNetwork.register();
        ValoConfig.load();
        ValoConfig.apply();
    }

    @SubscribeEvent
    public void onRegisterFPSMap(RegisterFPSMapEvent event) {
        try {
            event.registerGameType("valorant", (level, mapName, area) -> new ValorantMap((ServerLevel)level, (String)mapName, (AreaData)area));
            LOG.info("[ValoMode] registered game type '{}'", (Object)"valorant");
        }
        catch (Throwable t) {
            LOG.error("[ValoMode] failed to register game type", t);
        }
    }

    @SubscribeEvent
    public void onRegisterSaveData(RegisterFPSMSaveDataEvent event) {
        try {
            SaveHolder holder = new SaveHolder.Builder<ValorantMapStore>(ValorantMapStore.CODEC)
                    .withReadHandler((ValorantMapStore store) -> {
                PENDING.clear();
                if (store != null && store.maps() != null) {
                    PENDING.addAll(store.maps());
                }
                dataLoaded = true;
                LOG.info("[ValoMode] loaded {} saved map(s)", (Object)PENDING.size());
            }).withWriteHandler((com.phasetranscrystal.fpsmatch.core.data.save.FPSMDataManager mgr) -> {
                LOG.info("[ValoMode] writing {} map(s) to save", (Object)PENDING.size());
                mgr.saveData(new ValorantMapStore(new ArrayList<ValorantMapData>(PENDING)), SAVE_KEY, true);
            }).isGlobal(false).build();
            event.registerData(ValorantMapStore.class, SAVE_KEY, holder);
            LOG.info("[ValoMode] registered save data '{}'", (Object)SAVE_KEY);
        }
        catch (Throwable t) {
            LOG.error("[ValoMode] failed to register save data", t);
        }
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        restored = false;
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        try {
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                map.forceStop();
            }
            LOG.info("[ValoMode] cleaned up all maps on server stop");
        }
        catch (Throwable t) {
            LOG.warn("[ValoMode] cleanup on server stop failed", t);
        }
    }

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
            MinecraftServer server = event.getServer();
            if (server == null) {
                return;
            }
            ServerLevel level = server.overworld();
            int count = 0;
            for (ValorantMapData data : new ArrayList<ValorantMapData>(PENDING)) {
                if (FPSMCore.getInstance().getMapByName(data.mapName()).isPresent()) continue;
                ValoMode.restoreMap(level, data);
                ++count;
            }
            LOG.info("[ValoMode] restored {} map(s) from save", (Object)count);
        }
        catch (Throwable t) {
            LOG.error("[ValoMode] failed to restore saved maps", t);
        }
    }

    private static void restoreMap(ServerLevel level, ValorantMapData data) {
        AreaData area = new AreaData(data.pos1(), data.pos2());
        ValorantMap map = new ValorantMap(level, data.mapName(), area);
        if (data.attackerSpawns() != null) {
            for (SpawnPointData sp : data.attackerSpawns()) {
                map.getMapTeams().defineSpawnPoint("attackers", sp);
            }
        }
        if (data.defenderSpawns() != null) {
            for (SpawnPointData sp : data.defenderSpawns()) {
                map.getMapTeams().defineSpawnPoint("defenders", sp);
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
        data.rangeOrigin().ifPresent(map::setRangeOrigin);
        if (data.rangeSpawns() != null) {
            for (BlockPos p : data.rangeSpawns()) {
                map.addRangeSpawnRaw(p);
            }
        }
        map.setRangeArmor(data.rangeArmor());
        FPSMCore.getInstance().registerMap("valorant", (BaseMap)map);
        LOG.info("[ValoMode] restored map '{}' ({} barrier, {} bombsite, {} orb spawn)", new Object[]{data.mapName(), data.barrierAreas() == null ? 0 : data.barrierAreas().size(), data.bombAreas() == null ? 0 : data.bombAreas().size(), data.orbSpawns() == null ? 0 : data.orbSpawns().size()});
    }

    public static List<ValorantMapData> pending() {
        return PENDING;
    }

    public static void remember(ValorantMap map) {
        try {
            List<SpawnPointData> atk = map.getMapTeams().getSpawnPointsByTeam("attackers");
            List<SpawnPointData> def = map.getMapTeams().getSpawnPointsByTeam("defenders");
            PENDING.removeIf(d -> d.mapName().equals(map.getMapName()));
            PENDING.add(new ValorantMapData(map.getMapName(), map.mapArea.pos1(), map.mapArea.pos2(), new ArrayList<SpawnPointData>(atk == null ? List.of() : atk), new ArrayList<SpawnPointData>(def == null ? List.of() : def), new ArrayList<AreaData>(map.barrierAreas()), new ArrayList<AreaData>(map.bombAreas()), new ArrayList<BlockPos>(map.orbSpawns()), Optional.ofNullable(map.rangeOrigin()), new ArrayList<BlockPos>(map.rangeSpawns()), map.rangeArmor()));
            ValoMode.saveNow();
        }
        catch (Throwable t) {
            LOG.warn("[ValoMode] remember map failed", t);
        }
    }

    public static void saveNow() {
        try {
            if (!FPSMCore.initialized()) {
                return;
            }
            FPSMCore.getInstance().getFPSMDataManager().saveData((Object)new ValorantMapStore(new ArrayList<ValorantMapData>(PENDING)), SAVE_KEY, true);
            LOG.info("[ValoMode] saved {} map(s)", (Object)PENDING.size());
        }
        catch (Throwable t) {
            LOG.warn("[ValoMode] saveNow failed", t);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        ValoCommand.register((CommandDispatcher<CommandSourceStack>)event.getDispatcher());
    }

    @SubscribeEvent
    public void onItemPickup(EntityItemPickupEvent event) {
        try {
            Player player = event.getEntity();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)player;
            ItemEntity itemEntity = event.getItem();
            if (itemEntity == null) {
                return;
            }
            ItemStack stack = itemEntity.getItem();
            if (!FPSMCore.initialized()) {
                return;
            }
            if (stack.is((Item)ValoItems.ENERGY_ORB.get())) {
                event.setCanceled(true);
                return;
            }
            boolean isSpike = stack.is((Item)ValoItems.SPIKE.get());
            boolean isGun = stack.getItem() instanceof ModernKineticGunItem;
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) continue;
                if (isSpike) {
                    if (map.isDefenderPublic(sp)) {
                        event.setCanceled(true);
                        return;
                    }
                    ValorantMap finalMap = map;
                    sp.server.execute(() -> {
                        try {
                            finalMap.normalizeSpikeSlotPublic(sp);
                        }
                        catch (Throwable throwable) {
                            // empty catch block
                        }
                    });
                    continue;
                }
                event.setCanceled(true);
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] item pickup guard failed", t);
        }
    }

    @SubscribeEvent
    public void onItemToss(ItemTossEvent event) {
        try {
            Player player = event.getPlayer();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)player;
            ItemStack stack = event.getEntity().getItem();
            if (stack.is((Item)ValoItems.SPIKE.get()) || stack.getItem() instanceof ModernKineticGunItem) {
                if (!FPSMCore.initialized()) {
                    return;
                }
                for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                    if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) continue;
                    map.onWeaponDropped(sp, stack);
                    return;
                }
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) continue;
                event.setCanceled(true);
                ItemStack back = stack.copy();
                if (sp.getMainHandItem().isEmpty()) {
                    sp.setItemInHand(InteractionHand.MAIN_HAND, back);
                } else {
                    sp.getInventory().add(back);
                }
                sp.getInventory().setChanged();
                sp.inventoryMenu.broadcastChanges();
                sp.containerMenu.broadcastChanges();
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] item toss guard failed", t);
        }
    }

    /**
     * 玩家进入服务器时排队，延迟几秒后送到大厅。
     *
     * <p>不直接传送的原因：刚登录那一瞬玩家还没加入对局，
     * {@code checkGameHasPlayer} 返回 false，无法判断是否应该送。
     */
    @SubscribeEvent
    public void onPlayerLoggedIn(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        try {
            if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
                LOBBY_QUEUE.put(sp.getUUID(), lobbyTeleportDelay);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 每 tick 检查待送大厅的玩家。 */
    @SubscribeEvent
    public void onLobbyTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        if (LOBBY_QUEUE.isEmpty()) {
            return;
        }
        try {
            var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server == null || !FPSMCore.initialized()) {
                return;
            }
            var it = LOBBY_QUEUE.entrySet().iterator();
            while (it.hasNext()) {
                var e = it.next();
                int left = e.getValue() - 1;
                if (left > 0) {
                    e.setValue(left);
                    continue;
                }
                it.remove();
                var sp = server.getPlayerList().getPlayer(e.getKey());
                if (sp == null) {
                    continue;
                }
                for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                    if (map.rangeOrigin() == null || map.isMatchRunning()) {
                        continue;
                    }
                    map.teleportToRange(sp);
                }
            }
        } catch (Throwable t) {
            LOG.debug("[ValoMode] lobby tick failed", t);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        try {
            Player player = event.getEntity();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)player;
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(sp)) continue;
                map.onPlayerRespawn(sp);
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] respawn handling failed", t);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        try {
            LivingEntity victim = event.getEntity();
            if (victim.getTags().contains("valo_range_target")) {
                if (!FPSMCore.initialized()) {
                    return;
                }
                for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                    if (!map.isRangeTarget(victim)) continue;
                    event.setAmount(map.applyRangeArmor(victim.getUUID(), event.getAmount()));
                    return;
                }
                return;
            }
            LivingEntity livingEntity = event.getEntity();
            if (!(livingEntity instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)livingEntity;
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                ServerPlayer attacker;
                ServerPlayer atk;
                Entity entity;
                if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) continue;
                if (event.getAmount() >= 10.0f && (entity = event.getSource().getEntity()) instanceof ServerPlayer) {
                    ServerPlayer dbgAtk = (ServerPlayer)entity;
                    String gun = "-";
                    try {
                        IGun g = IGun.getIGunOrNull((ItemStack)dbgAtk.getMainHandItem());
                        if (g != null) {
                            ResourceLocation gid = g.getGunId(dbgAtk.getMainHandItem());
                            gun = gid == null ? "?" : gid.getPath();
                        }
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                }
                if ((entity = event.getSource().getEntity()) instanceof ServerPlayer && map.sameTeam(sp, atk = (ServerPlayer)entity)) {
                    event.setCanceled(true);
                    return;
                }
                if (map.phase() == ValorantMap.Phase.BUY && (entity = event.getSource().getEntity()) instanceof ServerPlayer && (attacker = (ServerPlayer)entity) != sp) {
                    event.setCanceled(true);
                    return;
                }
                try {
                    ServerPlayer atk2;
                    entity = event.getSource().getEntity();
                    if (entity instanceof ServerPlayer && (atk2 = (ServerPlayer)entity) != sp && !map.sameTeam(sp, atk2)) {
                        map.addDamageDealt(atk2.getUUID(), event.getAmount());
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                event.setAmount(map.applyArmor(sp, event.getAmount()));
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] armor damage handling failed", t);
        }
    }

    @SubscribeEvent
    public void onGunHurt(EntityHurtByGunEvent.Pre event) {
        try {
            if (event.getLogicalSide() != LogicalSide.SERVER) {
                return;
            }
            ResourceLocation gunId = event.getGunId();
            if (gunId == null) {
                return;
            }
            String path = gunId.getPath();
            Float body = ValoGunStats.bodyDamage(path);
            if (body == null) {
                return;
            }
            Float mult = ValoGunStats.headMultiplier(path);
            float headMult = mult == null ? 1.0f : mult.floatValue();
            boolean head = event.isHeadShot();
            float headValue = body.floatValue() * headMult;
            event.setBaseAmount(body.floatValue());
            event.setHeadshotMultiplier(headMult);
            ValoGunContext.arm(head, body.floatValue(), headValue);
            ValoLog.dbg("[ValoGun] gun={} head={} official={}", path, head, String.format("%.1f", Float.valueOf(headValue)));
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] gun hurt override failed", t);
        }
    }

    @SubscribeEvent
    public void onAmmoHitBlock(AmmoHitBlockEvent event) {
        try {
            Level level = event.getLevel();
            if (!(level instanceof ServerLevel)) {
                return;
            }
            ServerLevel level2 = (ServerLevel)level;
            if (!FPSMCore.initialized()) {
                return;
            }
            BlockPos hitPos = event.getHitResult().getBlockPos();
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.mapArea.isBlockPosInArea(hitPos)) continue;
                boolean hit = ValoBarrierBreaker.onBulletHitBlock(level2, map.mapArea.getAABB(), event.getAmmo(), hitPos);
                if (!hit && level2.getGameTime() % 20L == 0L) {
                    ValoLog.dbg("[Barrier] bullet hit block {} but no barrier there", hitPos.toShortString());
                }
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] ammo hit block failed", t);
        }
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        try {
            LivingEntity livingEntity = event.getEntity();
            if (!(livingEntity instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)livingEntity;
            Integer last = lastSwingTime.put(sp.getUUID(), sp.swingTime);
            if (last == null || sp.swingTime >= last) {
                return;
            }
            if (!(sp.getMainHandItem().getItem() instanceof MeleeItem)) {
                return;
            }
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(sp) || !map.isMatchRunning()) continue;
                ValoBarrierBreaker.onMeleeSwing(sp, map.mapArea.getAABB(), 16.0f);
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] melee barrier hit failed", t);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        try {
            if (!ValoConfig.blockProtection) {
                return;
            }
            Player player = event.getPlayer();
            if (!(player instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)player;
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.isMatchRunning() || !map.checkGameHasPlayer(sp)) continue;
                event.setCanceled(true);
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] block break guard failed", t);
        }
    }

    @SubscribeEvent
    public void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        try {
            if (!ValoConfig.blockProtection) {
                return;
            }
            Entity entity = event.getEntity();
            if (!(entity instanceof ServerPlayer)) {
                return;
            }
            ServerPlayer sp = (ServerPlayer)entity;
            if (!FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.isMatchRunning() || !map.checkGameHasPlayer(sp)) continue;
                event.setCanceled(true);
                return;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] block place guard failed", t);
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        Object sp;
        LivingEntity livingEntity = event.getEntity();
        if (!(livingEntity instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer victim = (ServerPlayer)livingEntity;
        Object killer = null;
        Entity entity = event.getSource().getEntity();
        if (entity instanceof ServerPlayer && (sp = (ServerPlayer)entity) != victim) {
            killer = sp;
        }
        try {
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(victim)) continue;
                map.handleKill(victim, (ServerPlayer)killer);
                map.onPlayerDeath(victim);
                break;
            }
        }
        catch (Throwable t) {
            LOG.debug("[ValoMode] kill credit handling failed", t);
        }
    }
}
