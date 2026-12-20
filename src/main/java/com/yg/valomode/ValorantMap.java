/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.phasetranscrystal.fpsmatch.common.packet.FPSMatchGameTypeS2CPacket
 *  com.phasetranscrystal.fpsmatch.core.data.AreaData
 *  com.phasetranscrystal.fpsmatch.core.data.PlayerData
 *  com.phasetranscrystal.fpsmatch.core.data.SpawnPointData
 *  com.phasetranscrystal.fpsmatch.core.map.BaseMap
 *  com.phasetranscrystal.fpsmatch.core.map.BaseTeam
 *  com.phasetranscrystal.fpsmatch.core.map.GiveStartKitsMap
 *  com.phasetranscrystal.fpsmatch.core.map.MapTeams
 *  com.tacz.guns.api.item.IGun
 *  com.tacz.guns.item.ModernKineticGunItem
 *  com.tacz.guns.resource.CommonAssetsManager
 *  com.tacz.guns.resource.index.CommonGunIndex
 *  com.tacz.guns.resource.pojo.data.gun.BulletData
 *  me.xjqsh.lrtactical.item.MeleeItem
 *  net.minecraftforge.registries.RegistryObject
 */
package com.yg.valomode;

import com.phasetranscrystal.fpsmatch.common.packet.FPSMatchGameTypeS2CPacket;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.PlayerData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import com.phasetranscrystal.fpsmatch.core.map.BaseMap;
import com.phasetranscrystal.fpsmatch.core.map.BaseTeam;
import com.phasetranscrystal.fpsmatch.core.map.GiveStartKitsMap;
import com.phasetranscrystal.fpsmatch.core.map.MapTeams;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.item.ModernKineticGunItem;
import com.tacz.guns.resource.CommonAssetsManager;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.pojo.data.gun.BulletData;
import com.yg.valomode.ValoBarrierBreaker;
import com.yg.valomode.ValoGunStats;
import com.yg.valomode.ValoItems;
import com.yg.valomode.ValoLoadout;
import com.yg.valomode.ValoLog;
import com.yg.valomode.ValoMode;
import com.yg.valomode.ValoNetwork;
import com.yg.valomode.ValoShop;
import com.yg.valomode.ValoSounds;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.xjqsh.lrtactical.item.MeleeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.RegistryObject;

public class ValorantMap
extends BaseMap
implements GiveStartKitsMap<ValorantMap> {
    public static final String GAME_TYPE = "valorant";
    public static final String TEAM_ATK = "attackers";
    public static final String TEAM_DEF = "defenders";
    public static int roundsToWin = 13;
    public static int halfRounds = 12;
    public static int buySeconds = 30;
    public static int firstBuySeconds = 45;
    public static int liveSeconds = 100;
    public static int roundEndSeconds = 7;
    public static int startCredits = 800;
    public static int killCredits = 200;
    public static int winCredits = 3000;
    public static int loseCredits = 1900;
    public static int lossBonusStep = 500;
    public static int lossBonusMax = 2900;
    public static int plantBonus = 300;
    public static int plantSeconds = 4;
    public static int defuseSeconds = 7;
    public static int spikeSeconds = 45;
    public static double spikeDefuseRange = 3.0;
    public static double plantMoveTolerance = 1.5;
    public static double spikeDropForward = 2.0;
    public static double JETT_DRIFT_MAX_FALL = 0.08;
    private static final BlockState BARRIER_BLOCK = Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
    private static final int BARRIER_MAX_VOLUME = 20000;
    private boolean barrierForceReplace = false;
    private Phase phase = Phase.IDLE;
    private long phaseEndTick = 0L;
    private int roundNumber = 0;
    private boolean sidesSwapped = false;
    private final Map<String, List<ItemStack>> kits = new HashMap<String, List<ItemStack>>();
    private final Map<UUID, Integer> credits = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> lossStreak = new HashMap<UUID, Integer>();
    private BlockPos rangeOrigin = null;
    private int rangeArmor = 0;
    private final Map<UUID, Integer> rangeTargetArmor = new HashMap<UUID, Integer>();
    private final List<BlockPos> rangeSpawns = new ArrayList<BlockPos>();
    private final Map<BlockPos, UUID> rangeTargets = new LinkedHashMap<BlockPos, UUID>();
    private final Map<BlockPos, Long> rangeRespawn = new HashMap<BlockPos, Long>();
    private final Map<UUID, Integer> damageDealt = new HashMap<UUID, Integer>();
    private final List<AreaData> barrierAreas = new ArrayList<AreaData>();
    private final List<AreaData> bombAreas = new ArrayList<AreaData>();
    private final Map<BlockPos, BlockState> placedBarriers = new HashMap<BlockPos, BlockState>();
    private final Map<UUID, ItemStack> defuseSavedItems = new HashMap<UUID, ItemStack>();
    private final Map<UUID, String> agentChoice = new HashMap<UUID, String>();
    private final Map<UUID, int[]> abilityCharges = new HashMap<UUID, int[]>();
    private final Map<UUID, Integer> armorValues = new HashMap<UUID, Integer>();
    private final Map<UUID, String> armorTier = new HashMap<UUID, String>();
    private final Map<UUID, String> pistolChoice = new HashMap<UUID, String>();
    private final Map<UUID, String> rifleChoice = new HashMap<UUID, String>();
    private SpikeState spikeState = SpikeState.NONE;
    private UUID planterUuid;
    private BlockPos planterStartPos;
    private BlockPos spikePos;
    private UUID defuserId;
    private BlockPos defuseStartPos;
    private int defuseStartSlot = -1;
    private long actionStartTick = 0L;
    private long spikeExplodeTick = 0L;
    private long nextBeepTick = 0L;
    private long liveStartTick = 0L;
    private BlockPos spikeMarkerPos;
    private BlockState spikePrevBlock;
    private Display.BlockDisplay spikeDisplay;
    private ItemEntity spikeDropEntity;
    private final Map<UUID, Integer> ultPoints = new HashMap<UUID, Integer>();
    private static final int ORB_CHANNEL_TICKS = 40;
    private static final double ORB_RADIUS = 3.0;
    private static final double ORB_OUTWARD_RATIO = 0.38;
    private final List<BlockPos> orbSpawns = new ArrayList<BlockPos>();
    private final List<ItemEntity> ultOrbEntities = new ArrayList<ItemEntity>();
    private final Map<UUID, Integer> orbChannel = new HashMap<UUID, Integer>();
    private final Set<UUID> orbHolders = new HashSet<UUID>();
    private final Set<UUID> spikeHolders = new HashSet<UUID>();
    private Vec3 plantLockPos = null;
    private Vec3 defuseLockPos = null;
    private final Map<UUID, Vec3> orbLockPos = new HashMap<UUID, Vec3>();
    private final Set<UUID> crouchForced = new HashSet<UUID>();
    private final Map<UUID, Integer> killCount = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> deathCount = new HashMap<UUID, Integer>();
    private final List<ItemEntity> roundDrops = new ArrayList<ItemEntity>();
    private final Map<UUID, Long> ultDeathGuard = new HashMap<UUID, Long>();
    private final ServerBossEvent bossBar = new ServerBossEvent(Component.literal("Valorant"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    public static final double VALO_MAX_HEALTH = 100.0;
    private static final Map<UUID, Boolean> DRIFT_HELD = new ConcurrentHashMap<UUID, Boolean>();
    public static double EXPLODE_KILL_RADIUS = 32.0;
    private int agentPickTicks = 0;
    private boolean matchPointAnnounced = false;
    public static int agentPickDuration = 300;
    private final Map<UUID, Vec3> spectateAnchor = new HashMap<UUID, Vec3>();
    public static int ARMOR_MAX = 50;
    public static float ARMOR_ABSORB_RATE = 0.66f;
    private static final double GUN_PICKUP_RADIUS = 3.0;
    public static int CREDIT_CAP = 9000;
    private static volatile boolean sharedFlagsResolved = false;
    private static EntityDataAccessor<Byte> sharedFlagsAccessor;

    public boolean isBarrierForceReplace() {
        return this.barrierForceReplace;
    }

    public void setBarrierForceReplace(boolean value) {
        this.barrierForceReplace = value;
    }

    public int killsOf(UUID id) {
        return this.killCount.getOrDefault(id, 0);
    }

    public int deathsOf(UUID id) {
        return this.deathCount.getOrDefault(id, 0);
    }

    public ValorantMap(ServerLevel level, String mapName, AreaData area) {
        super(level, mapName, area);
        this.addTeam(TEAM_ATK, 5);
        this.addTeam(TEAM_DEF, 5);
    }

    public Optional<BaseTeam> attackers() {
        return this.getMapTeams().getTeamByName(TEAM_ATK);
    }

    public Optional<BaseTeam> defenders() {
        return this.getMapTeams().getTeamByName(TEAM_DEF);
    }

    public String getGameType() {
        return GAME_TYPE;
    }

    public ValorantMap getMap() {
        return this;
    }

    public void syncToClient() {
        this.sendPacketToAllPlayer(new FPSMatchGameTypeS2CPacket(this.getMapName(), GAME_TYPE));
    }

    public void startGame() {
        this.isStart = true;
        this.roundNumber = 0;
        this.sidesSwapped = false;
        this.phase = Phase.IDLE;
        this.credits.clear();
        this.lossStreak.clear();
        this.abilityCharges.clear();
        this.armorValues.clear();
        this.armorTier.clear();
        this.pistolChoice.clear();
        this.rifleChoice.clear();
        this.agentChoice.clear();
        this.resetSpike();
        this.attackers().ifPresent(t -> t.setScores(0));
        this.defenders().ifPresent(t -> t.setScores(0));
        this.bossBar.setVisible(true);
        this.autoAssignTeams();
        this.syncEnemyLists();
        this.broadcast(Component.literal("[Valorant] match start - first to " + roundsToWin).withStyle(ChatFormatting.AQUA));
        this.agentPickTicks = agentPickDuration;
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                ValoNetwork.syncTo(p, this.armorOf(p.getUUID()), this.armorTierOf(p.getUUID()), this.agentOf(p.getUUID()), true);
                ValoNetwork.openAgentScreen(p, this.agentOf(p.getUUID()));
            });
        }
        try {
            this.beginRound();
        }
        catch (Throwable t2) {
            ValoMode.LOG.error("[Valorant] first round init failed", t2);
            this.forceStop();
        }
    }

    public void resetGame() {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(this::restoreVanillaHealth);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        this.forceStop();
        if (this.rangeOrigin != null) {
            try {
                for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                    pd.getPlayer().ifPresent(this::teleportToRange);
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        this.broadcast(Component.literal("[Valorant] match stopped").withStyle(ChatFormatting.GRAY));
    }

    private void clearSageBarriers() {
        try {
            int n = ValoBarrierBreaker.clearAll(this.getServerLevel(), this.mapArea.getAABB());
            if (n > 0) {
                ValoMode.LOG.info("[Valorant] cleared {} sage barrier(s)", (Object)n);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] clear sage barriers failed", t);
        }
    }

    public void clearAllBarriersNow() {
        this.removeAllBarriers();
    }

    public int purgeBarrierBlocks(AreaData area) {
        int n = 0;
        ServerLevel level = this.getServerLevel();
        BlockPos a = area.pos1();
        BlockPos b = area.pos2();
        int x1 = Math.min(a.getX(), b.getX());
        int x2 = Math.max(a.getX(), b.getX());
        int y1 = Math.min(a.getY(), b.getY());
        int y2 = Math.max(a.getY(), b.getY());
        int z1 = Math.min(a.getZ(), b.getZ());
        int z2 = Math.max(a.getZ(), b.getZ());
        for (int x = x1; x <= x2; ++x) {
            for (int y = y1; y <= y2; ++y) {
                for (int z = z1; z <= z2; ++z) {
                    BlockPos pos = new BlockPos(x, y, z);
                    try {
                        level.getChunkAt(pos);
                        if (!level.getBlockState(pos).is(Blocks.BARRIER)) continue;
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        ++n;
                        continue;
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                }
            }
        }
        this.placedBarriers.clear();
        return n;
    }

    public int purgeGlassBlocks(AreaData area) {
        int n = 0;
        ServerLevel level = this.getServerLevel();
        BlockPos a = area.pos1();
        BlockPos b = area.pos2();
        int x1 = Math.min(a.getX(), b.getX());
        int x2 = Math.max(a.getX(), b.getX());
        int y1 = Math.min(a.getY(), b.getY());
        int y2 = Math.max(a.getY(), b.getY());
        int z1 = Math.min(a.getZ(), b.getZ());
        int z2 = Math.max(a.getZ(), b.getZ());
        for (int x = x1; x <= x2; ++x) {
            for (int y = y1; y <= y2; ++y) {
                for (int z = z1; z <= z2; ++z) {
                    BlockPos pos = new BlockPos(x, y, z);
                    try {
                        level.getChunkAt(pos);
                        BlockState st = level.getBlockState(pos);
                        if (!st.is(Blocks.LIGHT_BLUE_STAINED_GLASS) && !st.is(Blocks.GLASS)) continue;
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                        ++n;
                        continue;
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                }
            }
        }
        return n;
    }

    public int purgeAllBarrierBlocks() {
        int total = 0;
        for (AreaData area : this.barrierAreas) {
            total += this.purgeBarrierBlocks(area);
        }
        return total;
    }

    public int purgeAllGlassBlocks() {
        int total = 0;
        for (AreaData area : this.barrierAreas) {
            total += this.purgeGlassBlocks(area);
        }
        return total;
    }

    public void forceStop() {
        this.isStart = false;
        this.phase = Phase.IDLE;
        this.roundNumber = 0;
        this.sidesSwapped = false;
        this.phaseEndTick = 0L;
        this.agentPickTicks = 0;
        this.matchPointAnnounced = false;
        this.ultPoints.clear();
        this.killCount.clear();
        this.deathCount.clear();
        this.clearUltOrbs();
        this.credits.clear();
        this.lossStreak.clear();
        this.abilityCharges.clear();
        this.armorValues.clear();
        this.armorTier.clear();
        this.pistolChoice.clear();
        this.rifleChoice.clear();
        this.agentChoice.clear();
        this.resetSpike();
        this.clearRoundDrops();
        this.ultDeathGuard.clear();
        this.removeAllBarriers();
        this.clearSageBarriers();
        this.bossBar.setVisible(false);
        this.bossBar.removeAllPlayers();
        this.attackers().ifPresent(t -> t.setScores(0));
        this.defenders().ifPresent(t -> t.setScores(0));
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                try {
                    p.setGameMode(GameType.SURVIVAL);
                    ValoNetwork.syncTo(p, 0, 0, "", false);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            });
        }
    }

    public boolean victoryGoal() {
        return this.scoreOf(this.attackers()) >= roundsToWin || this.scoreOf(this.defenders()) >= roundsToWin;
    }

    public void victory() {
        int def;
        if (!this.isStart) {
            return;
        }
        int atk = this.scoreOf(this.attackers());
        String winner = atk > (def = this.scoreOf(this.defenders())) ? TEAM_ATK : (def > atk ? TEAM_DEF : "draw");
        this.broadcast(Component.literal("[Valorant] match over " + atk + " : " + def + " - " + winner).withStyle(ChatFormatting.GOLD));
        if (atk > def) {
            this.announcerToAll(ValoSounds.ANN_ATTACKER_WIN);
        } else if (def > atk) {
            this.announcerToAll(ValoSounds.ANN_DEFENDER_WIN);
        }
        try {
            ArrayList<ServerPlayer> viewers = new ArrayList<ServerPlayer>();
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(viewers::add);
            }
            ValoNetwork.sendMatchResult(viewers, winner, atk, def);
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] send victory screen failed", t);
        }
        this.forceStop();
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                try {
                    // 比赛结束：有大厅送大厅，否则回到比赛出生点
                    if (this.rangeOrigin != null) {
                        this.teleportToRange((ServerPlayer)p);
                    } else {
                        this.teleportPlayerToReSpawnPoint((ServerPlayer)p);
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            });
        }
        this.syncToClient();
    }

    public void beginRound() {
        int defNow;
        int atkNow;
        if (!this.isStart) {
            return;
        }
        ++this.roundNumber;
        try {
            if (!this.sidesSwapped && this.roundNumber == halfRounds + 1) {
                this.sidesSwapped = true;
                this.lossStreak.clear();
                Optional<BaseTeam> a = this.attackers();
                Optional<BaseTeam> d = this.defenders();
                if (a.isPresent() && d.isPresent()) {
                    MapTeams.switchAttackAndDefend((BaseMap)this, (BaseTeam)a.get(), (BaseTeam)d.get());
                    this.playAnnouncer(ValoSounds.ANN_SWITCH_SIDES, this.getServerLevel().getSharedSpawnPos());
                    this.broadcast(Component.literal("[Valorant] \u534a\u573a\u7ed3\u675f - \u5df2\u6362\u8fb9\uff0c\u7ecf\u6d4e\u4e0e\u5927\u62db\u91cd\u7f6e").withStyle(ChatFormatting.YELLOW));
                }
                this.resetHalfTimeForAll();
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] side swap failed (ignored)", t);
        }
        this.resetSpike();
        this.removeAllBarriers();
        this.clearSageBarriers();
        try {
            this.getMapTeams().startNewRound();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] reset living players failed", t);
        }
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            try {
                pd.setLiving(true);
            }
            catch (Throwable throwable) {}
        }
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                if (!this.credits.containsKey(p.getUUID())) {
                    this.credits.put(p.getUUID(), startCredits);
                }
            });
        }
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                try {
                    int[] arr;
                    if (this.roundNumber > 1) {
                        this.syncChargesFromInventory((ServerPlayer)p);
                    }
                    if ((arr = this.chargesOf(p.getUUID())).length > 2) {
                        arr[2] = Math.max(1, arr[2]);
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            });
        }
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                try {
                    this.resetForRound((ServerPlayer)p);
                }
                catch (Throwable t) {
                    ValoMode.LOG.warn("[Valorant] reset player failed: " + p.getName().getString(), t);
                }
            });
        }
        this.phase = Phase.BUY;
        if (!this.matchPointAnnounced && Math.max(atkNow = this.scoreOf(this.attackers()), defNow = this.scoreOf(this.defenders())) == roundsToWin - 1) {
            this.matchPointAnnounced = true;
            this.announcerToAll(ValoSounds.ANN_MATCH_POINT);
        }
        int buyTime = this.roundNumber == 1 ? firstBuySeconds : buySeconds;
        this.phaseEndTick = this.getServerLevel().getGameTime() + (long)buyTime * 20L;
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                ValoNetwork.syncTo(p, this.armorOf(p.getUUID()), this.armorTierOf(p.getUUID()), this.agentOf(p.getUUID()), true);
                ValoNetwork.sendUlt(p, this.ultPointsOf(p.getUUID()), this.ultMaxOf(p.getUUID()));
            });
        }
        try {
            this.placeBarriers();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] barrier placement failed", t);
        }
        try {
            this.spawnUltOrbs();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] ult orb spawn failed", t);
        }
        this.syncEnemyLists();
        try {
            this.spawnSpikeDrop();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spike drop spawn failed", t);
        }
        this.syncToClient();
    }

    public void applyValoHealth(ServerPlayer player) {
        try {
            AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null && attr.getBaseValue() != 100.0) {
                attr.setBaseValue(100.0);
            }
            if ((double)player.getHealth() > 100.0) {
                player.setHealth(100.0f);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] apply health failed", t);
        }
    }

    public void restoreVanillaHealth(ServerPlayer player) {
        try {
            AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null && attr.getBaseValue() != 20.0) {
                attr.setBaseValue(20.0);
            }
            if (player.getHealth() > 20.0f) {
                player.setHealth(20.0f);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void resetForRound(ServerPlayer player) {
        this.applyValoHealth(player);
        this.spikeHolders.remove(player.getUUID());
        this.orbHolders.remove(player.getUUID());
        this.orbChannel.remove(player.getUUID());
        this.orbLockPos.remove(player.getUUID());
        if (this.planterUuid != null && this.planterUuid.equals(player.getUUID())) {
            this.plantLockPos = null;
        }
        if (this.defuserId != null && this.defuserId.equals(player.getUUID())) {
            this.defuseLockPos = null;
        }
        player.setGameMode(GameType.SURVIVAL);
        player.setCamera(player);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().setFoodLevel(20);
        player.getFoodData().setSaturation(20.0f);
        player.removeAllEffects();
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 4, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, (buySeconds + liveSeconds + 30) * 20, 0, false, false, false));
        boolean teleported = false;
        for (String team : List.of(TEAM_ATK, TEAM_DEF)) {
            Optional teamOpt = this.getMapTeams().getTeamByName(team);
            if (teamOpt.isEmpty() || !((BaseTeam)teamOpt.get()).hasPlayer(player.getUUID())) continue;
            List<SpawnPointData> spawns = ((BaseTeam)teamOpt.get()).getSpawnPointsData();
            if (spawns == null || spawns.isEmpty()) break;
            SpawnPointData sp = (SpawnPointData)spawns.get(this.getServerLevel().getRandom().nextInt(spawns.size()));
            try {
                this.teleportToPoint(player, sp);
                teleported = true;
                break;
            }
            catch (Throwable t) {
                ValoMode.LOG.warn("[Valorant] teleport with team spawn failed", t);
                break;
            }
        }
        if (!teleported) {
            try {
                this.teleportPlayerToReSpawnPoint(player);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        try {
            this.givePlayerKits(player);
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] give kits failed", t);
        }
        try {
            this.applyLoadout(player, false);
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] apply loadout failed", t);
        }
        player.setRespawnPosition(this.getServerLevel().dimension(), player.blockPosition(), player.getYRot(), true, false);
    }

    private void startLive() {
        this.phase = Phase.LIVE;
        this.phaseEndTick = this.getServerLevel().getGameTime() + (long)liveSeconds * 20L;
        this.liveStartTick = this.getServerLevel().getGameTime();
        this.removeAllBarriers();
        try {
            int a = this.attackers().map(this::aliveCount).orElse(-1);
            int d = this.defenders().map(this::aliveCount).orElse(-1);
            ValoMode.LOG.info("[Valorant] LIVE start - alive attackers={}, defenders={}", (Object)a, (Object)d);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void spawnSpikeDrop() {
        try {
            Optional<BaseTeam> atk = this.attackers();
            if (atk.isEmpty()) {
                return;
            }
            List<SpawnPointData> spawns = this.getMapTeams().getSpawnPointsByTeam(TEAM_ATK);
            if (spawns == null || spawns.isEmpty()) {
                ValoMode.LOG.warn("[Valorant] no attacker spawn, cannot place spike drop");
                return;
            }
            SpawnPointData sp = (SpawnPointData)spawns.get(this.getServerLevel().getRandom().nextInt(spawns.size()));
            double yawRad = Math.toRadians(sp.getYaw());
            double fx = -Math.sin(yawRad) * spikeDropForward;
            double fz = Math.cos(yawRad) * spikeDropForward;
            double x = (double)sp.getX() + 0.5 + fx;
            double y = (double)sp.getY() + 0.2;
            double z = (double)sp.getZ() + 0.5 + fz;
            ItemEntity entity = new ItemEntity(this.getServerLevel(), x, y, z, new ItemStack((ItemLike)ValoItems.SPIKE.get()));
            entity.setPickUpDelay(0);
            entity.setNoGravity(false);
            this.getServerLevel().addFreshEntity(entity);
            this.trackDrop(entity);
            this.spikeDropEntity = entity;
            this.updateSpikeGlow();
            ValoMode.LOG.info("[Valorant] spike drop spawned at {}, {}, {}", new Object[]{x, y, z});
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spawn spike drop failed", t);
        }
    }

    public void dropSpikeFromInventory(ServerPlayer player) {
        try {
            boolean has = false;
            Inventory inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); ++i) {
                if (!this.isSpikeStack(inv.getItem(i))) continue;
                has = true;
                break;
            }
            if (!has) {
                return;
            }
            this.clearSpikeFromInventory(player);
            ItemEntity entity = new ItemEntity(this.getServerLevel(), player.getX(), player.getY() + 0.5, player.getZ(), new ItemStack((ItemLike)ValoItems.SPIKE.get()));
            entity.setPickUpDelay(20);
            this.getServerLevel().addFreshEntity(entity);
            this.trackDrop(entity);
            this.spikeDropEntity = entity;
            this.updateSpikeGlow();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] drop spike failed", t);
        }
    }

    private void giveSpikeToAttacker() {
        this.attackers().ifPresent(team -> {
            List<UUID> alive = team.getLivingPlayers();
            if (alive.isEmpty()) {
                return;
            }
            UUID pick = (UUID)alive.get(this.getServerLevel().getRandom().nextInt(alive.size()));
            this.getPlayerByUUID(pick).ifPresent(p -> p.getInventory().add(new ItemStack((ItemLike)ValoItems.SPIKE.get())));
        });
    }

    public SpikeState spikeState() {
        return this.spikeState;
    }

    public BlockPos spikePos() {
        return this.spikePos;
    }

    public List<AreaData> bombAreas() {
        return this.bombAreas;
    }

    public void addBombArea(AreaData area) {
        this.bombAreas.add(area);
    }

    public boolean removeBombArea(int index1Based) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.bombAreas.size()) {
            return false;
        }
        this.bombAreas.remove(i);
        return true;
    }

    public boolean setBombArea(int index1Based, AreaData area) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.bombAreas.size()) {
            return false;
        }
        this.bombAreas.set(i, area);
        return true;
    }

    public boolean expandBombArea(int index1Based, int y1, int y2) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.bombAreas.size()) {
            return false;
        }
        AreaData old = this.bombAreas.get(i);
        int lo = Math.min(y1, y2);
        int hi = Math.max(y1, y2);
        this.bombAreas.set(i, new AreaData(new BlockPos(old.pos1().getX(), lo, old.pos1().getZ()), new BlockPos(old.pos2().getX(), hi, old.pos2().getZ())));
        return true;
    }

    public boolean expandBarrierArea(int index1Based, int y1, int y2) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.barrierAreas.size()) {
            return false;
        }
        AreaData old = this.barrierAreas.get(i);
        int lo = Math.min(y1, y2);
        int hi = Math.max(y1, y2);
        this.barrierAreas.set(i, new AreaData(new BlockPos(old.pos1().getX(), lo, old.pos1().getZ()), new BlockPos(old.pos2().getX(), hi, old.pos2().getZ())));
        this.removeAllBarriers();
        return true;
    }

    public void clearBombAreas() {
        this.bombAreas.clear();
    }

    public List<AreaData> barrierAreas() {
        return this.barrierAreas;
    }

    public void addBarrierArea(AreaData area) {
        this.barrierAreas.add(area);
    }

    public boolean removeBarrierArea(int index1Based) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.barrierAreas.size()) {
            return false;
        }
        this.barrierAreas.remove(i);
        this.removeAllBarriers();
        return true;
    }

    public boolean setBarrierArea(int index1Based, AreaData area) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.barrierAreas.size()) {
            return false;
        }
        this.barrierAreas.set(i, area);
        this.removeAllBarriers();
        return true;
    }

    public void clearBarrierAreas() {
        this.removeAllBarriers();
        this.barrierAreas.clear();
    }

    public String tryStartPlant(ServerPlayer player) {
        if (!this.isMatchRunning() || this.phase != Phase.LIVE) {
            return null;
        }
        if (this.spikeState != SpikeState.NONE) {
            return null;
        }
        if (!this.isAttacker(player)) {
            return null;
        }
        if (this.bombAreas.isEmpty()) {
            return null;
        }
        if (!this.isInBombArea(player)) {
            return null;
        }
        this.spikeState = SpikeState.PLANTING;
        this.planterUuid = player.getUUID();
        this.planterStartPos = player.blockPosition();
        this.plantLockPos = player.position();
        this.actionStartTick = this.getServerLevel().getGameTime();
        this.getServerLevel().playSound(null, player.blockPosition(), (SoundEvent)ValoSounds.SPIKE_PLANT.get(), SoundSource.PLAYERS, 4.0f, 1.0f);
        return null;
    }

    private void lockInPlace(ServerPlayer player, Vec3 anchor) {
        if (player == null || anchor == null) {
            return;
        }
        this.forceCrouch(player);
        Vec3 delta = player.getDeltaMovement();
        player.setDeltaMovement(0.0, Math.min(0.0, delta.y), 0.0);
        if (player.position().distanceToSqr(anchor) > 0.0025) {
            try {
                player.connection.teleport(anchor.x, anchor.y, anchor.z, player.getYRot(), player.getXRot());
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            player.setDeltaMovement(Vec3.ZERO);
        }
    }

    private void forceCrouch(ServerPlayer player) {
        try {
            player.setShiftKeyDown(true);
            if (player.getPose() != Pose.CROUCHING) {
                player.setPose(Pose.CROUCHING);
            }
            if (this.crouchForced.add(player.getUUID())) {
                ValoNetwork.sendCrouch(player, true);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void releaseCrouch(ServerPlayer player) {
        if (player == null) {
            return;
        }
        try {
            if (player.getPose() == Pose.CROUCHING) {
                player.setPose(Pose.STANDING);
            }
            player.setShiftKeyDown(false);
            if (this.crouchForced.remove(player.getUUID())) {
                ValoNetwork.sendCrouch(player, false);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private boolean hasSpikeInInventory(ServerPlayer player) {
        for (ItemStack st : player.getInventory().items) {
            if (!this.isSpikeStack(st)) continue;
            return true;
        }
        return false;
    }

    private boolean isAttacker(ServerPlayer player) {
        return this.attackers().map(t -> t.hasPlayer(player.getUUID())).orElse(false);
    }

    private boolean isDefender(ServerPlayer player) {
        return this.defenders().map(t -> t.hasPlayer(player.getUUID())).orElse(false);
    }

    public boolean isDefenderPublic(ServerPlayer player) {
        return this.isDefender(player);
    }

    private boolean isInBombArea(ServerPlayer player) {
        BlockPos feet = player.blockPosition();
        for (AreaData area : this.bombAreas) {
            if (!ValorantMap.containsBlock(area, feet)) continue;
            return true;
        }
        return false;
    }

    private static boolean containsBlock(AreaData area, BlockPos p) {
        BlockPos a = area.pos1();
        BlockPos b = area.pos2();
        int minX = Math.min(a.getX(), b.getX());
        int maxX = Math.max(a.getX(), b.getX());
        int minY = Math.min(a.getY(), b.getY());
        int maxY = Math.max(a.getY(), b.getY());
        int minZ = Math.min(a.getZ(), b.getZ());
        int maxZ = Math.max(a.getZ(), b.getZ());
        return p.getX() >= minX && p.getX() <= maxX && p.getY() >= minY && p.getY() <= maxY && p.getZ() >= minZ && p.getZ() <= maxZ;
    }

    private void tickSpike(long now) {
        switch (this.spikeState) {
            case NONE: {
                if (this.phase != Phase.LIVE) {
                    return;
                }
                for (UUID id : this.attackers().map(BaseTeam::getPlayerList).orElse(List.of())) {
                    ServerPlayer a;
                    if (!this.isSpikeHolding(id) || (a = (ServerPlayer)this.getPlayerByUUID(id).orElse(null)) == null || !a.isAlive() || !this.isInBombArea(a) || !this.hasSpikeInInventory(a)) continue;
                    this.tryStartPlant(a);
                    return;
                }
                break;
            }
            case PLANTING: {
                LivingEntity planter;
                LivingEntity livingEntity = planter = this.planterUuid == null ? null : (ServerPlayer)this.getPlayerByUUID(this.planterUuid).orElse(null);
                if (planter == null || !planter.isAlive() || !this.isInBombArea((ServerPlayer)planter) || !this.isSpikeHolding(this.planterUuid) || this.planterStartPos == null || planter.blockPosition().distSqr(this.planterStartPos) > plantMoveTolerance * plantMoveTolerance) {
                    this.cancelPlant((ServerPlayer)planter);
                    return;
                }
                this.lockInPlace((ServerPlayer)planter, this.plantLockPos);
                if (now - this.actionStartTick < (long)plantSeconds * 20L) break;
                this.completePlant((ServerPlayer)planter);
                break;
            }
            case PLANTED: {
                if (now >= this.spikeExplodeTick) {
                    this.explodeSpike();
                    return;
                }
                if (this.spikePos == null) {
                    return;
                }
                for (UUID id : this.defenders().map(BaseTeam::getPlayerList).orElse(List.of())) {
                    ServerPlayer d = this.getPlayerByUUID(id).orElse(null);
                    if (d == null || !d.isAlive() || !this.isSpikeHolding(id) || !d.getBoundingBox().intersects(new AABB(this.spikePos))) continue;
                    this.spikeState = SpikeState.DEFUSING;
                    this.defuserId = d.getUUID();
                    this.defuseStartPos = d.blockPosition();
                    this.defuseLockPos = d.position();
                    this.defuseStartSlot = d.getInventory().selected;
                    this.actionStartTick = now;
                    this.stashMainHand(d);
                    this.playAnnouncer(ValoSounds.SPIKE_DEFUSE, this.spikePos);
                    return;
                }
                break;
            }
            case DEFUSING: {
                boolean broken;
                LivingEntity defuser = this.defuserId == null ? null : (ServerPlayer)this.getPlayerByUUID(this.defuserId).orElse(null);
                boolean bl = broken = defuser == null || !defuser.isAlive() || !this.isSpikeHolding(this.defuserId) || this.spikePos == null || !defuser.getBoundingBox().intersects(new AABB(this.spikePos));
                if (!broken) {
                    this.lockInPlace((ServerPlayer)defuser, this.defuseLockPos);
                }
                if (broken) {
                    this.releaseCrouch((ServerPlayer)defuser);
                    this.restoreMainHand((ServerPlayer)defuser);
                    this.spikeState = SpikeState.PLANTED;
                    this.defuserId = null;
                    this.defuseStartPos = null;
                    this.defuseLockPos = null;
                    return;
                }
                if (now - this.actionStartTick < (long)defuseSeconds * 20L) break;
                this.completeDefuse((ServerPlayer)defuser);
                break;
            }
        }
    }

    private void cancelPlant(ServerPlayer planter) {
        if (this.spikeState != SpikeState.PLANTING) {
            return;
        }
        this.releaseCrouch(planter);
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(this::releaseCrouch);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        this.plantLockPos = null;
        this.defuseLockPos = null;
        this.orbLockPos.clear();
        this.orbChannel.clear();
        this.spikeState = SpikeState.NONE;
        this.planterUuid = null;
        this.planterStartPos = null;
        this.plantLockPos = null;
        if (planter != null && planter.isAlive()) {
            planter.getInventory().add(new ItemStack((ItemLike)ValoItems.SPIKE.get()));
        } else {
            this.giveSpikeToAttacker();
        }
    }

    private void completePlant(ServerPlayer planter) {
        ServerLevel level;
        this.releaseCrouch(planter);
        this.spikeState = SpikeState.PLANTED;
        this.spikePos = planter.blockPosition();
        this.spikeExplodeTick = this.getServerLevel().getGameTime() + (long)spikeSeconds * 20L;
        this.planterUuid = null;
        this.plantLockPos = null;
        this.planterStartPos = null;
        this.clearSpikeFromInventory(planter);
        this.playAnnouncer(ValoSounds.ANN_SPIKE_PLANTED, this.spikePos);
        this.addUltPoint(planter, 1, "plant");
        this.clearUltOrbs();
        this.attackers().ifPresent(team -> {
            for (UUID id : team.getPlayerList()) {
                this.addCredits(id, plantBonus);
            }
        });
        try {
            level = this.getServerLevel();
            this.spikeDisplay = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
            CompoundTag tag = new CompoundTag();
            tag.put("block_state", NbtUtils.writeBlockState(Blocks.TNT.defaultBlockState()));
            this.spikeDisplay.load(tag);
            this.spikeDisplay.setPos(this.spikePos.getX(), this.spikePos.getY(), this.spikePos.getZ());
            level.addFreshEntity(this.spikeDisplay);
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spike display spawn failed", t);
        }
        level = this.getServerLevel();
        level.playSound(null, this.spikePos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.PLAYERS, 1.2f, 1.0f);
        level.sendParticles(ParticleTypes.FLAME, (double)this.spikePos.getX() + 0.5, (double)this.spikePos.getY() + 0.5, (double)this.spikePos.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.02);
        this.syncToClient();
    }

    private void stashMainHand(ServerPlayer player) {
        try {
            ItemStack main = player.getMainHandItem();
            if (main.isEmpty()) {
                return;
            }
            this.defuseSavedItems.put(player.getUUID(), main.copy());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] stash main hand failed", t);
        }
    }

    private void restoreMainHand(ServerPlayer player) {
        if (player == null) {
            return;
        }
        try {
            ItemStack saved = this.defuseSavedItems.remove(player.getUUID());
            if (saved == null || saved.isEmpty() || !player.isAlive()) {
                return;
            }
            if (player.getMainHandItem().isEmpty()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, saved);
            } else {
                player.getInventory().add(saved);
            }
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] restore main hand failed", t);
        }
    }

    private void keepNightVision() {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> {
                    if (p.isAlive() && !p.hasEffect(MobEffects.NIGHT_VISION)) {
                        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0, false, false, false));
                    }
                });
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void applyJettDrift(ServerPlayer player) {
        try {
            if (!"jett".equals(this.agentOf(player.getUUID()))) {
                return;
            }
            if (player.onGround() || player.isShiftKeyDown() || player.isFallFlying() || player.isInWater() || player.isPassenger()) {
                return;
            }
            if (!ValorantMap.isJumping(player)) {
                return;
            }
            Vec3 motion = player.getDeltaMovement();
            if (motion.y < -JETT_DRIFT_MAX_FALL) {
                player.setDeltaMovement(motion.x, -JETT_DRIFT_MAX_FALL, motion.z);
                player.hurtMarked = true;
                player.fallDistance = Math.min(player.fallDistance, 1.0f);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void setDriftHeld(UUID id, boolean held) {
        if (held) {
            DRIFT_HELD.put(id, Boolean.TRUE);
        } else {
            DRIFT_HELD.remove(id);
        }
    }

    private static boolean isJumping(ServerPlayer player) {
        return DRIFT_HELD.getOrDefault(player.getUUID(), Boolean.FALSE);
    }

    private void updateDefuseActionBar(long now) {
        if (this.spikeState != SpikeState.DEFUSING) {
            return;
        }
        if (now % 5L != 0L) {
            return;
        }
        try {
            int total = defuseSeconds * 20;
            long elapsed = now - this.actionStartTick;
            int percent = (int)Math.max(0L, Math.min(100L, elapsed * 100L / (long)Math.max(1, total)));
            int cells = 10;
            int filled = Math.min(cells, percent * cells / 100);
            StringBuilder bar = new StringBuilder();
            for (int i = 0; i < cells; ++i) {
                bar.append(i < filled ? (char)'\u2588' : '\u2591');
            }
            bar.append(' ').append(percent).append('%');
            MutableComponent msg = Component.literal(bar.toString()).withStyle(ChatFormatting.AQUA);
            for (UUID id : this.defenders().map(BaseTeam::getPlayerList).orElse(List.of())) {
                this.getPlayerByUUID(id).ifPresent(p -> {
                    if (p.isAlive()) {
                        p.displayClientMessage(msg, true);
                    }
                });
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void tickSpikeBeep(long now) {
        float pitch;
        int interval;
        if (this.spikeState != SpikeState.PLANTED && this.spikeState != SpikeState.DEFUSING) {
            return;
        }
        if (this.spikePos == null || now < this.nextBeepTick) {
            return;
        }
        long remaining = this.spikeExplodeTick - now;
        if (remaining > 400L) {
            interval = 20;
            pitch = 1.0f;
        } else if (remaining > 200L) {
            interval = 10;
            pitch = 1.1f;
        } else if (remaining > 100L) {
            interval = 5;
            pitch = 1.25f;
        } else {
            interval = 3;
            pitch = 1.4f;
        }
        this.nextBeepTick = now + (long)interval;
        this.playSpikeSound(ValoSounds.SPIKE_BEEP, this.spikePos, 4.0f, pitch);
    }

    private void autoAssignTeams() {
        try {
            BaseTeam atk = this.attackers().orElse(null);
            BaseTeam def = this.defenders().orElse(null);
            if (atk == null || def == null) {
                return;
            }
            ArrayList<ServerPlayer> pool = new ArrayList<ServerPlayer>();
            for (ServerPlayer p : this.getServerLevel().players()) {
                if (p.isSpectator() || p.isCreative() || atk.hasPlayer(p.getUUID()) || def.hasPlayer(p.getUUID())) continue;
                pool.add(p);
            }
            if (pool.isEmpty()) {
                return;
            }
            Collections.shuffle(pool, new Random());
            int atkCount = atk.getPlayerList().size();
            int defCount = def.getPlayerList().size();
            for (ServerPlayer p : pool) {
                BaseTeam target = atkCount <= defCount ? atk : def;
                try {
                    target.join(p);
                    if (target == atk) {
                        ++atkCount;
                    } else {
                        ++defCount;
                    }
                    ValoMode.LOG.info("[Valorant] auto assigned {} to {}", (Object)p.getName().getString(), (Object)target.name);
                }
                catch (Throwable t) {
                    ValoMode.LOG.warn("[Valorant] auto assign failed for {}", (Object)p.getName().getString());
                }
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] autoAssignTeams failed", t);
        }
    }

    private void announcerToAll(RegistryObject<SoundEvent> sound) {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(pl -> {
                    try {
                        pl.playNotifySound((SoundEvent)sound.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                });
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] announcerToAll failed", t);
        }
    }

    private void announcerToTeam(BaseTeam team, RegistryObject<SoundEvent> sound) {
        if (team == null) {
            return;
        }
        try {
            for (UUID id : team.getPlayerList()) {
                this.getPlayerByUUID(id).ifPresent(pl -> {
                    try {
                        pl.playNotifySound((SoundEvent)sound.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                });
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] announcerToTeam failed", t);
        }
    }

    private void playAnnouncer(RegistryObject<SoundEvent> sound, BlockPos pos) {
        try {
            if (pos == null) {
                pos = this.getServerLevel().getSharedSpawnPos();
            }
            this.getServerLevel().playSound(null, pos, (SoundEvent)sound.get(), SoundSource.PLAYERS, 6.0f, 1.0f);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void playAnnouncer(RegistryObject<SoundEvent> sound, Vec3 pos) {
        this.playAnnouncer(sound, pos == null ? null : BlockPos.containing(pos));
    }

    private void playSpikeSound(RegistryObject<SoundEvent> holder, BlockPos pos, float volume, float pitch) {
        try {
            SoundEvent sound = (SoundEvent)holder.get();
            if (sound != null) {
                this.getServerLevel().playSound(null, pos, sound, SoundSource.PLAYERS, volume, pitch);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] play spike sound failed", t);
        }
    }

    private void tickSpikeVisuals() {
        if (this.spikePos == null) {
            return;
        }
        try {
            ServerLevel level = this.getServerLevel();
            if (!level.isLoaded(this.spikePos)) {
                return;
            }
            level.sendParticles(ParticleTypes.FLAME, (double)this.spikePos.getX() + 0.5, (double)this.spikePos.getY() + 1.05, (double)this.spikePos.getZ() + 0.5, 2, 0.15, 0.05, 0.15, 0.005);
            if (this.spikeState == SpikeState.DEFUSING) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, (double)this.spikePos.getX() + 0.5, (double)this.spikePos.getY() + 1.05, (double)this.spikePos.getZ() + 0.5, 4, 0.3, 0.2, 0.3, 0.02);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void completeDefuse(ServerPlayer defuser) {
        this.broadcast(Component.literal("[Spike] " + defuser.getName().getString() + " \u62c6\u9664\u4e86\u7206\u80fd\u5668\uff01").withStyle(ChatFormatting.GREEN));
        if (this.spikePos != null) {
            this.getServerLevel().playSound(null, this.spikePos, (SoundEvent)ValoSounds.SPIKE_DEFUSE.get(), SoundSource.PLAYERS, 5.0f, 1.35f);
        }
        this.defuseLockPos = null;
        this.plantLockPos = null;
        this.releaseCrouch(defuser);
        this.addUltPoint(defuser, 1, "defuse");
        this.restoreMainHand(defuser);
        this.resetSpike();
        this.endRound(this.defenders().orElse(null));
    }

    private void explodeSpike() {
        Vec3 center;
        ServerLevel level = this.getServerLevel();
        Vec3 vec3 = center = this.spikePos == null ? Vec3.ZERO : new Vec3((double)this.spikePos.getX() + 0.5, (double)this.spikePos.getY() + 0.5, (double)this.spikePos.getZ() + 0.5);
        if (this.spikePos != null) {
            double r2 = EXPLODE_KILL_RADIUS * EXPLODE_KILL_RADIUS;
            DamageSource killSource = level.damageSources().genericKill();
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> {
                    try {
                        if (!p.isAlive() || p.distanceToSqr(center) > r2) {
                            return;
                        }
                        p.invulnerableTime = 0;
                        p.setHealth(0.5f);
                        p.hurt(killSource, Float.MAX_VALUE);
                        p.setHealth(0.0f);
                        ValoMode.LOG.info("[Valorant] spike explosion killed {}", (Object)p.getName().getString());
                    }
                    catch (Throwable t) {
                        ValoMode.LOG.warn("[Valorant] explosion kill failed", t);
                    }
                });
            }
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, this.spikePos, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4.0f, 0.6f);
        }
        this.resetSpike();
        this.endRound(this.attackers().orElse(null));
    }

    public void resetSpike() {
        try {
            for (UUID id : new ArrayList<UUID>(this.defuseSavedItems.keySet())) {
                this.restoreMainHand(this.getPlayerByUUID(id).orElse(null));
            }
            this.defuseSavedItems.clear();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (this.spikeDisplay != null) {
                this.spikeDisplay.discard();
                this.spikeDisplay = null;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        this.spikeMarkerPos = null;
        this.spikePrevBlock = null;
        this.spikeState = SpikeState.NONE;
        this.planterUuid = null;
        this.planterStartPos = null;
        this.spikePos = null;
        this.defuserId = null;
        this.defuseStartPos = null;
        this.defuseStartSlot = -1;
        this.actionStartTick = 0L;
        this.spikeExplodeTick = 0L;
        this.nextBeepTick = 0L;
    }

    public String agentOf(UUID id) {
        return this.agentChoice.getOrDefault(id, "jett");
    }

    public boolean canPickAgent() {
        return this.agentPickTicks > 0;
    }

    public boolean canPickAgentAnywhere(ServerPlayer player) {
        return this.agentPickTicks > 0 || this.inRange(player);
    }

    public String setAgent(ServerPlayer player, String agent) {
        String key = agent.toLowerCase();
        if (!ValoLoadout.isKnownAgent(key)) {
            return "unknown agent '" + agent + "', available: " + ValoLoadout.agentList();
        }
        if (!this.canPickAgentAnywhere(player)) {
            return "\u9009\u89d2\u9636\u6bb5\u5df2\u7ed3\u675f";
        }
        String previous = this.agentChoice.put(player.getUUID(), key);
        this.abilityCharges.remove(player.getUUID());
        this.chargesOf((UUID)player.getUUID())[2] = 1;
        if (previous == null || !previous.equals(key)) {
            this.ultPoints.remove(player.getUUID());
        }
        if (this.ultReady(player.getUUID())) {
            this.putUltSlot(player, true);
        }
        ValoNetwork.sendUlt(player, this.ultPointsOf(player.getUUID()), this.ultMaxOf(player.getUUID()));
        this.applyLoadout(player, false);
        return null;
    }

    private int[] chargesOf(UUID id) {
        return this.abilityCharges.computeIfAbsent(id, k -> new int[3]);
    }

    public int chargeOf(UUID id, int index) {
        int[] arr = this.abilityCharges.get(id);
        if (arr == null || index < 0 || index >= arr.length) {
            return 0;
        }
        return arr[index];
    }

    public boolean ownsAbility(UUID id, int index) {
        return this.chargeOf(id, index) > 0;
    }

    public String buyAbility(ServerPlayer player, int index) {
        if (index < 0 || index >= 3) {
            return "invalid ability index";
        }
        UUID id = player.getUUID();
        String agent = this.agentOf(id);
        int max = ValoLoadout.maxCharges(agent, index);
        int owned = this.chargeOf(id, index);
        if (owned >= max) {
            return "\u5df2\u8fbe\u4e0a\u9650 " + owned + "/" + max;
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u8d2d\u4e70";
        }
        int price = ValoLoadout.abilityPrice(agent, index);
        if (price > 0) {
            int credits = this.getCredits(id);
            if (credits < price) {
                return "\u70b9\u6570\u4e0d\u8db3 " + credits + "/" + price;
            }
            this.setCredits(id, credits - price);
        }
        this.chargesOf((UUID)id)[index] = owned + 1;
        this.putAbilitySlot(player, index);
        String path = ValoLoadout.abilityPath(agent, index);
        return "bought " + (path == null ? String.valueOf(index) : path) + " " + (owned + 1) + "/" + max;
    }

    private ItemStack abilityStack(UUID id, int index) {
        int charges = this.chargeOf(id, index);
        if (charges <= 0) {
            return ItemStack.EMPTY;
        }
        String path = ValoLoadout.abilityPath(this.agentOf(id), index);
        if (path == null) {
            return ItemStack.EMPTY;
        }
        ItemStack base = ValoLoadout.ability(path);
        if (base.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = base.copy();
        stack.setCount(Math.min(charges, stack.getMaxStackSize()));
        return stack;
    }

    public void applyLoadout(ServerPlayer player, boolean syncCharges) {
        try {
            ValoShop.Entry rifle;
            ItemStack ult;
            int i;
            if (syncCharges) {
                this.syncChargesFromInventory(player);
            }
            Inventory inv = player.getInventory();
            boolean hasSpike = false;
            for (i = 0; i < inv.getContainerSize(); ++i) {
                if (!this.isSpikeStack(inv.getItem(i))) continue;
                hasSpike = true;
                break;
            }
            for (i = 0; i < inv.getContainerSize(); ++i) {
                inv.setItem(i, ItemStack.EMPTY);
            }
            for (i = 0; i < 3; ++i) {
                ItemStack st = this.abilityStack(player.getUUID(), i);
                if (st.isEmpty()) continue;
                inv.setItem(0 + i, st);
            }
            if (this.ultReady(player.getUUID()) && !(ult = ValoLoadout.ult(this.agentOf(player.getUUID()))).isEmpty()) {
                inv.setItem(3, ult);
            }
            inv.setItem(4, ValoLoadout.defaultKnife());
            ValoShop.Entry pistol = ValoShop.get(this.pistolChoice.getOrDefault(player.getUUID(), "classic"));
            if (pistol != null) {
                inv.setItem(5, ValoLoadout.gun(pistol.namespace(), pistol.path()));
            }
            if ((rifle = ValoShop.get(this.rifleChoice.get(player.getUUID()))) != null) {
                inv.setItem(6, ValoLoadout.gun(rifle.namespace(), rifle.path()));
            }
            if (hasSpike) {
                inv.setItem(7, new ItemStack((ItemLike)ValoItems.SPIKE.get()));
            }
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] apply loadout failed", t);
        }
    }

    public String buy(ServerPlayer player, String key) {
        String oldKey;
        String current;
        ValoShop.Entry entry = ValoShop.get(key);
        if (entry == null) {
            return "no such item: " + key;
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u8d2d\u4e70";
        }
        UUID id = player.getUUID();
        String string = current = entry.slot() == 5 ? this.pistolChoice.get(id) : this.rifleChoice.get(id);
        if (entry.key().equals(current) && !player.getInventory().getItem(entry.slot()).isEmpty()) {
            return "\u4f60\u5df2\u7ecf\u62ff\u7740 " + entry.display();
        }
        int credits = this.getCredits(id);
        if (credits < entry.price()) {
            return "\u70b9\u6570\u4e0d\u8db3 (" + credits + "/" + entry.price() + ")";
        }
        this.setCredits(id, credits - entry.price());
        if (entry.slot() == 5) {
            this.pistolChoice.put(id, entry.key());
        } else {
            this.rifleChoice.put(id, entry.key());
        }
        Inventory inv = player.getInventory();
        ItemStack oldGun = inv.getItem(entry.slot());
        if (!(oldGun.isEmpty() || (oldKey = this.gunKeyOf(oldGun)) != null && oldKey.equals(entry.key()))) {
            this.dropGunOnGround(player, oldGun.copy());
        }
        inv.setItem(entry.slot(), ValoLoadout.gun(entry.namespace(), entry.path()));
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
        return "bought " + entry.display() + " for " + entry.price();
    }

    public String refund(ServerPlayer player, String key) {
        String current;
        ValoShop.Entry entry = ValoShop.get(key);
        if (entry == null) {
            return "no such item: " + key;
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u9000\u6b3e";
        }
        UUID id = player.getUUID();
        String string = current = entry.slot() == 5 ? this.pistolChoice.get(id) : this.rifleChoice.get(id);
        if (current == null || !current.equals(entry.key())) {
            return "\u4f60\u6ca1\u6709\u8fd9\u628a\u67aa";
        }
        this.setCredits(id, this.getCredits(id) + entry.price());
        if (entry.slot() == 5) {
            this.pistolChoice.remove(id);
        } else {
            this.rifleChoice.remove(id);
        }
        Inventory inv = player.getInventory();
        inv.setItem(entry.slot(), ItemStack.EMPTY);
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
        return "refunded " + entry.display() + " +" + entry.price();
    }

    public String refundAbility(ServerPlayer player, int index) {
        if (index < 0 || index >= 3) {
            return "invalid ability index";
        }
        if (ValoLoadout.isFreeAbility(index)) {
            return "\u7b7e\u540d\u6280\u80fd\u514d\u8d39\uff0c\u4e0d\u80fd\u9000\u6b3e";
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u9000\u6b3e";
        }
        UUID id = player.getUUID();
        int owned = this.chargeOf(id, index);
        if (owned <= 0) {
            return "\u4f60\u6ca1\u6709\u8be5\u6280\u80fd";
        }
        int unit = ValoLoadout.abilityPrice(this.agentOf(id), index);
        int total = unit * owned;
        this.setCredits(id, this.getCredits(id) + total);
        this.chargesOf((UUID)id)[index] = 0;
        Inventory inv = player.getInventory();
        inv.setItem(0 + index, ItemStack.EMPTY);
        inv.setChanged();
        player.inventoryMenu.broadcastChanges();
        player.containerMenu.broadcastChanges();
        return "refunded " + owned + "x ability +" + total;
    }

    private void putAbilitySlot(ServerPlayer player, int index) {
        try {
            ItemStack st = this.abilityStack(player.getUUID(), index);
            Inventory inv = player.getInventory();
            inv.setItem(0 + index, st);
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] put ability slot failed", t);
        }
    }

    private void syncChargesFromInventory(ServerPlayer player) {
        try {
            UUID id = player.getUUID();
            Inventory inv = player.getInventory();
            int[] arr = this.chargesOf(id);
            String agent = this.agentOf(id);
            for (int i = 0; i < 3; ++i) {
                ItemStack st = inv.getItem(0 + i);
                arr[i] = st.isEmpty() || this.isSpikeStack(st) || !this.isAbilityItem(agent, i, st) ? 0 : Math.min(st.getCount(), ValoLoadout.maxCharges(agent, i));
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] sync charges failed", t);
        }
    }

    private boolean isAbilityItem(String agent, int index, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String path = ValoLoadout.abilityPath(agent, index);
        if (path == null) {
            return false;
        }
        ItemStack ref = ValoLoadout.ability(path);
        return !ref.isEmpty() && ItemStack.isSameItem(ref, stack);
    }

    private void normalizeGunSlot(ServerPlayer player) {
        try {
            Inventory inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); ++i) {
                ValoShop.Entry entry;
                String key;
                ItemStack st = inv.getItem(i);
                if (st.isEmpty() || !(st.getItem() instanceof ModernKineticGunItem) || (key = this.gunKeyOf(st)) == null || (entry = ValoShop.get(key)) == null) continue;
                int target = entry.slot();
                if (i == target) {
                    if (target == 5) {
                        this.pistolChoice.put(player.getUUID(), key);
                        continue;
                    }
                    this.rifleChoice.put(player.getUUID(), key);
                    continue;
                }
                ItemStack occupied = inv.getItem(target);
                inv.setItem(target, st);
                inv.setItem(i, occupied.isEmpty() ? ItemStack.EMPTY : occupied);
                if (target == 5) {
                    this.pistolChoice.put(player.getUUID(), key);
                } else {
                    this.rifleChoice.put(player.getUUID(), key);
                }
                inv.setChanged();
                player.inventoryMenu.broadcastChanges();
                player.containerMenu.broadcastChanges();
                ValoMode.LOG.info("[Valorant] {} picked up {}", (Object)player.getName().getString(), (Object)key);
                return;
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] normalize gun slot failed", t);
        }
    }

    private void suppressNaturalRegen() {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> {
                    if (!p.isAlive()) {
                        return;
                    }
                    FoodData food = p.getFoodData();
                    if (food.getFoodLevel() >= 18) {
                        food.setFoodLevel(17);
                    }
                    if (food.getSaturationLevel() > 0.0f) {
                        food.setSaturation(0.0f);
                    }
                });
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void normalizeSpikeSlotPublic(ServerPlayer player) {
        this.normalizeSpikeSlot(player);
    }

    private void normalizeSpikeSlot(ServerPlayer player) {
        try {
            Inventory inv = player.getInventory();
            int found = -1;
            for (int i = 0; i < inv.getContainerSize(); ++i) {
                if (!this.isSpikeStack(inv.getItem(i))) continue;
                found = i;
                break;
            }
            if (found < 0 || found == 7) {
                return;
            }
            ItemStack spike = inv.getItem(found);
            ItemStack occupied = inv.getItem(7);
            inv.setItem(7, spike);
            inv.setItem(found, occupied.isEmpty() ? ItemStack.EMPTY : occupied);
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] normalize spike slot failed", t);
        }
    }

    private void validateLoadout(ServerPlayer player) {
        try {
            ItemStack sp;
            ItemStack pistol;
            ItemStack knife;
            ItemStack refUlt;
            ItemStack ultSlot;
            int i;
            if (this.spikeState == SpikeState.DEFUSING && this.defuserId != null && this.defuserId.equals(player.getUUID())) {
                return;
            }
            Inventory inv = player.getInventory();
            boolean ok = true;
            for (i = 0; i < 3; ++i) {
                ItemStack want = this.abilityStack(player.getUUID(), i);
                ItemStack have = inv.getItem(0 + i);
                if (have.isEmpty() || !want.isEmpty() && ItemStack.isSameItem(want, have)) continue;
                ok = false;
                break;
            }
            if (ok && !(ultSlot = inv.getItem(3)).isEmpty() && ((refUlt = ValoLoadout.ult(this.agentOf(player.getUUID()))).isEmpty() || !ItemStack.isSameItem(refUlt, ultSlot))) {
                ok = false;
            }
            if (ok && ((knife = inv.getItem(4)).isEmpty() || !(knife.getItem() instanceof MeleeItem))) {
                ok = false;
            }
            if (ok && !(pistol = inv.getItem(5)).isEmpty() && !(pistol.getItem() instanceof ModernKineticGunItem)) {
                ok = false;
            }
            if (ok) {
                ItemStack rifle = inv.getItem(6);
                boolean rifleEmpty = rifle.isEmpty();
                boolean rifleGun = rifle.getItem() instanceof ModernKineticGunItem;
                if (!rifleEmpty && !rifleGun) {
                    ok = false;
                }
            }
            if (ok && !(sp = inv.getItem(7)).isEmpty() && !this.isSpikeStack(sp)) {
                ok = false;
            }
            if (ok) {
                for (i = 8; i < inv.getContainerSize(); ++i) {
                    if (inv.getItem(i).isEmpty()) continue;
                    ok = false;
                    break;
                }
            }
            if (!ok) {
                this.applyLoadout(player, true);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] validate loadout failed", t);
        }
    }

    public void onPlayerRespawn(ServerPlayer player) {
        try {
            if (!this.isMatchRunning()) {
                return;
            }
            player.setGameMode(GameType.SPECTATOR);
            ServerPlayer mate = this.findLivingTeammate(player);
            if (mate != null) {
                player.setCamera(mate);
                player.setYRot(mate.getYRot());
                player.setXRot(mate.getXRot());
            } else {
                player.setCamera(player);
            }
            this.spectateAnchor.put(player.getUUID(), new Vec3(player.getX(), player.getY() + 2.5, player.getZ()));
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] respawn to spectator failed", t);
        }
    }

    private void lockSpectators() {
        long now = this.getServerLevel().getGameTime();
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> {
                Vec3 anchor;
                ServerPlayer mate;
                Entity cam;
                ServerPlayer m;
                boolean valid;
                if (!p.isSpectator() || !p.isAlive()) {
                    return;
                }
                Entity camEnt = p.getCamera();
                boolean bl = valid = camEnt instanceof ServerPlayer && (m = (ServerPlayer)camEnt) != p && m.isAlive() && !m.isSpectator() && this.isTeammate((ServerPlayer)p, m);
                if (valid) {
                    m = (ServerPlayer)camEnt;
                    p.setYRot(m.getYRot());
                    p.setXRot(m.getXRot());
                } else {
                    ServerPlayer mate2 = this.findLivingTeammate((ServerPlayer)p);
                    if (mate2 != null) {
                        p.setCamera(mate2);
                    } else if (p.getCamera() != p) {
                        p.setCamera((Entity)p);
                    }
                }
                if (now % 10L == 0L && (cam = p.getCamera()) instanceof ServerPlayer && (mate = (ServerPlayer)cam) != p && mate.isAlive() && !mate.isSpectator()) {
                    ValoNetwork.syncTo(p, this.armorOf(mate.getUUID()), this.armorTierOf(mate.getUUID()), this.agentOf(mate.getUUID()), true);
                    ValoNetwork.sendUlt(p, this.ultPointsOf(mate.getUUID()), this.ultMaxOf(mate.getUUID()));
                }
                Vec3 target = anchor = this.spectateAnchor.get(p.getUUID());
                if (this.spikePos != null) {
                    target = new Vec3((double)this.spikePos.getX() + 0.5, (double)this.spikePos.getY() + 4.0, (double)this.spikePos.getZ() + 0.5);
                }
                if (target == null) {
                    return;
                }
                if (p.distanceToSqr(target) > 0.01) {
                    p.teleportTo(this.getServerLevel(), target.x, target.y, target.z, p.getYRot(), p.getXRot());
                }
            });
        }
    }

    public boolean sameTeam(ServerPlayer a, ServerPlayer b) {
        try {
            if (a == null || b == null) {
                return false;
            }
            if (a.getUUID().equals(b.getUUID())) {
                return true;
            }
            boolean aAtk = this.isAttacker(a);
            boolean aDef = this.isDefender(a);
            boolean bAtk = this.isAttacker(b);
            boolean bDef = this.isDefender(b);
            if (!aAtk && !aDef || !bAtk && !bDef) {
                return false;
            }
            return aAtk && bAtk || aDef && bDef;
        }
        catch (Throwable t) {
            return false;
        }
    }

    private boolean isTeammate(ServerPlayer spectator, ServerPlayer target) {
        try {
            if (spectator == null || target == null || spectator.getUUID().equals(target.getUUID())) {
                return false;
            }
            boolean a = this.isAttacker(spectator);
            boolean b = this.isAttacker(target);
            return !(!a && !this.isDefender(spectator) || !b && !this.isDefender(target) || a != b);
        }
        catch (Throwable t) {
            return false;
        }
    }

    public List<ServerPlayer> livingTeammates(ServerPlayer spectator) {
        ArrayList<ServerPlayer> out = new ArrayList<ServerPlayer>();
        try {
            BaseTeam team;
            boolean isAtk = this.isAttacker(spectator);
            BaseTeam baseTeam = team = isAtk ? (BaseTeam)this.attackers().orElse(null) : (BaseTeam)this.defenders().orElse(null);
            if (team == null) {
                return out;
            }
            for (UUID id : team.getPlayerList()) {
                ServerPlayer mate;
                if (id.equals(spectator.getUUID()) || (mate = (ServerPlayer)this.getPlayerByUUID(id).orElse(null)) == null || !mate.isAlive() || mate.isSpectator()) continue;
                out.add(mate);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return out;
    }

    public boolean switchSpectate(ServerPlayer spectator, int dir) {
        try {
            ServerPlayer m;
            List<ServerPlayer> mates = this.livingTeammates(spectator);
            if (mates.isEmpty()) {
                return false;
            }
            Entity entity = spectator.getCamera();
            ServerPlayer current = entity instanceof ServerPlayer ? (m = (ServerPlayer)entity) : null;
            int idx = -1;
            for (int i = 0; i < mates.size(); ++i) {
                if (mates.get(i) != current) continue;
                idx = i;
                break;
            }
            int n = mates.size();
            int next = idx < 0 ? 0 : ((idx + dir) % n + n) % n;
            ServerPlayer target = mates.get(next);
            spectator.setCamera(target);
            spectator.setYRot(target.getYRot());
            spectator.setXRot(target.getXRot());
            ValoMode.LOG.info("[Valorant] {} spectate -> {}", (Object)spectator.getName().getString(), (Object)target.getName().getString());
            return true;
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] switch spectate failed", t);
            return false;
        }
    }

    private ServerPlayer findLivingTeammate(ServerPlayer player) {
        try {
            BaseTeam team;
            boolean isAtk = this.isAttacker(player);
            BaseTeam baseTeam = team = isAtk ? (BaseTeam)this.attackers().orElse(null) : (BaseTeam)this.defenders().orElse(null);
            if (team == null) {
                return null;
            }
            for (UUID id : team.getPlayerList()) {
                ServerPlayer mate = this.getPlayerByUUID(id).orElse(null);
                if (mate == null || mate.getUUID().equals(player.getUUID()) || !mate.isAlive() || mate.isSpectator()) continue;
                return mate;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    public int armorOf(UUID id) {
        return this.armorValues.getOrDefault(id, 0);
    }

    public void setArmor(UUID id, int value) {
        this.armorValues.put(id, Math.max(0, Math.min(ARMOR_MAX, value)));
        String tier = this.armorTier.get(id);
        int tierId = tier == null ? 0 : ("heavy_shield".equals(tier) ? 2 : 1);
        this.getPlayerByUUID(id).ifPresent(p -> ValoNetwork.syncTo(p, this.armorOf(id), tierId, this.agentOf(id), this.isMatchRunning()));
    }

    public int armorTierOf(UUID id) {
        String tier = this.armorTier.get(id);
        if (tier == null) {
            return 0;
        }
        return "heavy_shield".equals(tier) ? 2 : 1;
    }

    public String buyArmor(ServerPlayer player, String key) {
        ValoShop.Entry entry = ValoShop.get(key);
        if (entry == null || !entry.isArmor()) {
            return "no such armor";
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u8d2d\u4e70";
        }
        UUID id = player.getUUID();
        int current = this.armorOf(id);
        if (current >= entry.armorAmount()) {
            return "\u5df2\u6709\u66f4\u597d\u7684\u62a4\u7532";
        }
        int credits = this.getCredits(id);
        if (credits < entry.price()) {
            return "\u70b9\u6570\u4e0d\u8db3 " + credits + "/" + entry.price();
        }
        this.setCredits(id, credits - entry.price());
        this.setArmor(id, entry.armorAmount());
        this.armorTier.put(id, entry.key());
        return "bought " + entry.display() + " (" + entry.armorAmount() + " armor)";
    }

    public String refundArmor(ServerPlayer player, String key) {
        ValoShop.Entry entry = ValoShop.get(key);
        if (entry == null || !entry.isArmor()) {
            return "no such armor";
        }
        if (!this.isMatchRunning() || this.phase != Phase.BUY) {
            return "\u53ea\u80fd\u5728\u8d2d\u4e70\u9636\u6bb5\u9000\u6b3e";
        }
        UUID id = player.getUUID();
        String tier = this.armorTier.get(id);
        if (tier == null || !tier.equals(entry.key())) {
            return "\u4f60\u6ca1\u6709\u8fd9\u4ef6\u62a4\u7532";
        }
        if (this.armorOf(id) < entry.armorAmount()) {
            return "\u62a4\u7532\u5df2\u53d7\u635f\uff0c\u4e0d\u80fd\u9000\u6b3e";
        }
        this.setCredits(id, this.getCredits(id) + entry.price());
        this.setArmor(id, 0);
        this.armorTier.remove(id);
        return "refunded " + entry.display() + " +" + entry.price();
    }

    public float applyArmor(ServerPlayer player, float damage) {
        int armor = this.armorOf(player.getUUID());
        if (armor <= 0 || damage <= 0.0f) {
            return damage;
        }
        float wantAbsorb = damage * ARMOR_ABSORB_RATE;
        float actualAbsorb = Math.min(wantAbsorb, (float)armor);
        this.setArmor(player.getUUID(), armor - (int)Math.ceil(actualAbsorb));
        return Math.max(0.0f, damage - actualAbsorb);
    }

    private void endRound(BaseTeam winner) {
        if (winner == null || this.phase == Phase.ROUND_END || this.phase == Phase.MATCH_END) {
            return;
        }
        this.clearUltOrbs();
        this.clearRoundDrops();
        winner.setScores(winner.getScores() + 1);
        BaseTeam loser = winner == this.attackers().orElse(null) ? (BaseTeam)this.defenders().orElse(null) : (BaseTeam)this.attackers().orElse(null);
        for (UUID id : winner.getPlayerList()) {
            this.addCredits(id, winCredits);
            this.lossStreak.put(id, 0);
        }
        if (loser != null) {
            for (UUID id : loser.getPlayerList()) {
                int streak = this.lossStreak.getOrDefault(id, 0) + 1;
                this.lossStreak.put(id, streak);
                int bonus = Math.min(loseCredits + (streak - 1) * lossBonusStep, lossBonusMax);
                this.addCredits(id, bonus);
            }
        }
        this.broadcast(Component.literal("[Valorant] round " + this.roundNumber + " end - " + winner.name + " scores (" + this.scoreOf(this.attackers()) + " : " + this.scoreOf(this.defenders()) + ")").withStyle(ChatFormatting.YELLOW));
        if (this.victoryGoal()) {
            this.victory();
            return;
        }
        this.phase = Phase.ROUND_END;
        this.phaseEndTick = this.getServerLevel().getGameTime() + (long)roundEndSeconds * 20L;
        this.syncToClient();
    }

    public void tick() {
        if (!this.isStart) {
            return;
        }
        long now = this.getServerLevel().getGameTime();
        this.updateBossBar(now);
        this.keepSpikeDropAlive();
        this.tickRangeTargets(now);
        if (now % 10L == 0L) {
            this.grantRangeCredits();
        }
        if (now % 20L == 0L) {
            this.updateSpikeGlow();
        }
        if (now % 20L == 0L) {
            this.keepNightVision();
        }
        if (now % 10L == 0L) {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> {
                    if (this.spikeState == SpikeState.DEFUSING && this.defuserId != null && this.defuserId.equals(p.getUUID())) {
                        return;
                    }
                    this.normalizeSpikeSlot((ServerPlayer)p);
                    this.normalizeGunSlot((ServerPlayer)p);
                    this.validateLoadout((ServerPlayer)p);
                });
            }
        }
        if (this.agentPickTicks > 0) {
            --this.agentPickTicks;
        }
        this.suppressNaturalRegen();
        this.lockSpectators();
        this.tickUltOrbs();
        if (now % 20L == 0L) {
            this.broadcastScoreboard();
            this.ensureGlowTags();
            this.ensureValoHealth();
        }
        this.tickAutoPickupGuns();
        this.repairBarriers(now);
        this.updateDefuseActionBar(now);
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(this::applyJettDrift);
        }
        switch (this.phase) {
            case BUY: {
                if (now < this.phaseEndTick) break;
                this.startLive();
                break;
            }
            case LIVE: {
                boolean defOnline;
                this.tickSpike(now);
                if (this.spikeState == SpikeState.PLANTED || this.spikeState == SpikeState.DEFUSING) {
                    this.tickSpikeVisuals();
                    this.tickSpikeBeep(now);
                    return;
                }
                Optional<BaseTeam> atk = this.attackers();
                Optional<BaseTeam> def = this.defenders();
                if (atk.isEmpty() || def.isEmpty()) {
                    return;
                }
                int aliveAtk = this.aliveCount(atk.get());
                int aliveDef = this.aliveCount(def.get());
                boolean atkOnline = !atk.get().hasNoOnlinePlayers();
                boolean bl = defOnline = !def.get().hasNoOnlinePlayers();
                if (now - this.liveStartTick < 40L) {
                    if (now >= this.phaseEndTick) {
                        this.endRound(def.get());
                    }
                    return;
                }
                if (atkOnline && aliveAtk == 0 && defOnline && aliveDef == 0) {
                    this.endRound(atk.get());
                    break;
                }
                if (atkOnline && aliveAtk == 0) {
                    this.endRound(def.get());
                    break;
                }
                if (defOnline && aliveDef == 0 && aliveAtk > 0) {
                    this.endRound(atk.get());
                    break;
                }
                if (now < this.phaseEndTick) break;
                this.endRound(def.get());
                break;
            }
            case ROUND_END: {
                if (now < this.phaseEndTick) break;
                this.beginRound();
                break;
            }
        }
    }

    private void tickAutoPickupGuns() {
        if (this.phase != Phase.LIVE && this.phase != Phase.BUY) {
            return;
        }
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                ItemEntity nearest;
                ServerPlayer player;
                Optional opt = pd.getPlayer();
                if (opt.isEmpty() || !(player = (ServerPlayer)opt.get()).isAlive() || player.isSpectator() || (nearest = this.findNearbyGun(player, true)) == null) continue;
                this.pickupGun(player, nearest, false);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] auto pickup failed", t);
        }
    }

    private ItemEntity findNearbyGun(ServerPlayer player, boolean emptySlotOnly) {
        try {
            ServerLevel level = this.getServerLevel();
            List<ItemEntity> found = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(3.0));
            ItemEntity best = null;
            double bestDist = Double.MAX_VALUE;
            Inventory inv = player.getInventory();
            for (ItemEntity e : found) {
                double d;
                int target;
                String key;
                ValoShop.Entry entry;
                ItemStack st;
                if (e == null || !e.isAlive() || (st = e.getItem()).isEmpty() || !(st.getItem() instanceof ModernKineticGunItem) || (entry = (key = this.gunKeyOf(st)) == null ? null : ValoShop.get(key)) == null || (target = entry.slot()) != 5 && target != 6 || emptySlotOnly && !inv.getItem(target).isEmpty() || !((d = e.distanceToSqr(player)) < bestDist)) continue;
                bestDist = d;
                best = e;
            }
            return best;
        }
        catch (Throwable t) {
            return null;
        }
    }

    private boolean pickupGun(ServerPlayer player, ItemEntity entity, boolean manual) {
        try {
            ValoShop.Entry entry;
            ItemStack st = entity.getItem();
            String key = this.gunKeyOf(st);
            ValoShop.Entry entry2 = entry = key == null ? null : ValoShop.get(key);
            if (entry == null) {
                return false;
            }
            int target = entry.slot();
            Inventory inv = player.getInventory();
            ItemStack old = inv.getItem(target);
            if (!old.isEmpty()) {
                this.dropGunOnGround(player, old.copy());
            }
            inv.setItem(target, st.copy());
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
            if (target == 5) {
                this.pistolChoice.put(player.getUUID(), key);
            } else {
                this.rifleChoice.put(player.getUUID(), key);
            }
            entity.discard();
            this.getServerLevel().playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 1.0f + this.getServerLevel().getRandom().nextFloat() * 0.2f);
            ValoMode.LOG.info("[Valorant] {} picked up {}{}", new Object[]{player.getName().getString(), key, manual ? " (F)" : " (auto)"});
            return true;
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] pickup gun failed", t);
            return false;
        }
    }

    private void dropGunOnGround(ServerPlayer player, ItemStack gun) {
        try {
            ItemEntity drop = new ItemEntity(this.getServerLevel(), player.getX(), player.getY() + 0.4, player.getZ(), gun);
            drop.setPickUpDelay(30);
            this.getServerLevel().addFreshEntity(drop);
            this.trackDrop(drop);
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] drop old gun failed", t);
        }
    }

    public boolean tryPickupGunOnInteract(ServerPlayer player) {
        ItemEntity gun = this.findNearbyGun(player, false);
        if (gun == null) {
            return false;
        }
        return this.pickupGun(player, gun, true);
    }

    private void forceGlowSync() {
        try {
            EntityDataAccessor<Byte> accessor = ValorantMap.getSharedFlags();
            if (accessor == null) {
                return;
            }
            ArrayList<ServerPlayer> all = new ArrayList<>();
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(all::add);
            }
            for (ServerPlayer target : all) {
                byte flags = target.getEntityData().get(accessor);
                byte glowing = (byte)(flags | 0x40);
                SynchedEntityData.DataValue<Byte> value = SynchedEntityData.DataValue.create(accessor, glowing);
                ClientboundSetEntityDataPacket packet = new ClientboundSetEntityDataPacket(target.getId(), List.of(value));
                for (ServerPlayer observer : all) {
                    if (observer == target) continue;
                    try {
                        observer.connection.send(packet);
                    }
                    catch (Throwable throwable) {}
                }
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] forceGlowSync failed", t);
        }
    }

    private void ensureValoHealth() {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(this::applyValoHealth);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] ensure health failed", t);
        }
    }

    private void ensureGlowTags() {
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> {
                    if (!p.hasGlowingTag()) {
                        p.setGlowingTag(true);
                    }
                });
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] ensure glow tags failed", t);
        }
    }

    public void broadcastScoreboard() {
        try {
            List<ValoNetwork.BoardPlayer> atkList = this.buildBoardPlayers(this.attackers().map(BaseTeam::getPlayerList).orElse(List.of()));
            List<ValoNetwork.BoardPlayer> defList = this.buildBoardPlayers(this.defenders().map(BaseTeam::getPlayerList).orElse(List.of()));
            String phaseName = switch (this.phase) {
                case BUY -> "\u8d2d\u4e70\u9636\u6bb5";
                case LIVE -> "\u6218\u6597\u9636\u6bb5";
                case ROUND_END -> "\u56de\u5408\u7ed3\u675f";
                default -> "\u7b49\u5f85";
            };
            ValoNetwork.ScoreboardPacket packet = new ValoNetwork.ScoreboardPacket(this.scoreOf(this.attackers()), this.scoreOf(this.defenders()), this.roundNumber, roundsToWin, phaseName, this.attackers().map(this::aliveCount).orElse(0), this.defenders().map(this::aliveCount).orElse(0), atkList, defList);
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(p -> ValoNetwork.sendScoreboard(p, packet));
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] broadcast scoreboard failed", t);
        }
    }

    private List<ValoNetwork.BoardPlayer> buildBoardPlayers(List<UUID> ids) {
        ArrayList<ValoNetwork.BoardPlayer> out = new ArrayList<ValoNetwork.BoardPlayer>();
        for (UUID id : ids) {
            ServerPlayer p = this.getPlayerByUUID(id).orElse(null);
            if (p == null) continue;
            out.add(new ValoNetwork.BoardPlayer(p.getName().getString(), this.killsOf(id), this.deathsOf(id), this.ultPointsOf(id), this.ultMaxOf(id), p.isAlive() && !p.isSpectator(), this.getCredits(id), this.agentOf(id), this.damageDealt.getOrDefault(id, 0)));
        }
        out.sort((a, b) -> {
            if (a.kills() != b.kills()) {
                return b.kills() - a.kills();
            }
            return a.deaths() - b.deaths();
        });
        return out;
    }

    public void syncEnemyLists() {
        try {
            List<UUID> atkIds = this.attackers().map(BaseTeam::getPlayerList).orElse(List.of());
            List<UUID> defIds = this.defenders().map(BaseTeam::getPlayerList).orElse(List.of());
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                Optional opt = pd.getPlayer();
                if (opt.isEmpty()) continue;
                ServerPlayer p = (ServerPlayer)opt.get();
                boolean isAtk = atkIds.contains(p.getUUID());
                List<UUID> foes = isAtk ? defIds : atkIds;
                ValoNetwork.sendSide(p, isAtk);
                ArrayList<String> foeNames = new ArrayList<String>();
                for (UUID fid : foes) {
                    this.getPlayerByUUID(fid).ifPresent(m -> foeNames.add(m.getName().getString()));
                }
                ValoNetwork.sendEnemyList(p, foes, foeNames);
                ValoLog.dbg("[Valorant] enemy list -> {}: {} foes {} (atk={}, def={})", p.getName().getString(), foes.size(), foeNames, atkIds.size(), defIds.size());
                p.setGlowingTag(true);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] sync enemy lists failed", t);
        }
    }

    private int ultGuardTicks(String agent) {
        String a;
        return switch (a = agent == null ? "" : agent.toLowerCase()) {
            case "phoenix" -> 300;
            default -> 0;
        };
    }

    private boolean hasUltDeathGuard(ServerPlayer player) {
        Long until = this.ultDeathGuard.get(player.getUUID());
        if (until == null) {
            return false;
        }
        if (this.getServerLevel().getGameTime() > until) {
            this.ultDeathGuard.remove(player.getUUID());
            return false;
        }
        return true;
    }

    private void trackDrop(ItemEntity entity) {
        if (entity != null) {
            this.roundDrops.add(entity);
        }
    }

    public void clearRoundDrops() {
        for (ItemEntity e : this.roundDrops) {
            try {
                if (e == null || !e.isAlive()) continue;
                e.discard();
            }
            catch (Throwable throwable) {}
        }
        this.roundDrops.clear();
        try {
            ServerLevel level = this.getServerLevel();
            ArrayList<ItemEntity> stray = new ArrayList<ItemEntity>();
            AABB box = new AABB(this.mapArea.pos1().getX() - 16, level.getMinBuildHeight(), this.mapArea.pos1().getZ() - 16, this.mapArea.pos2().getX() + 16, level.getMaxBuildHeight(), this.mapArea.pos2().getZ() + 16);
            for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box)) {
                ItemStack st = e.getItem();
                if (!st.is((Item)ValoItems.SPIKE.get()) && !(st.getItem() instanceof ModernKineticGunItem)) continue;
                stray.add(e);
            }
            for (ItemEntity e : stray) {
                e.discard();
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] stray drop cleanup failed", t);
        }
    }

    private void repairBarriers(long now) {
        if (this.phase != Phase.BUY || this.barrierAreas.isEmpty()) {
            return;
        }
        if (now % 5L != 0L) {
            return;
        }
        try {
            ServerLevel level = this.getServerLevel();
            BlockState target = BARRIER_BLOCK;
            for (Map.Entry<BlockPos, BlockState> entry : new ArrayList<Map.Entry<BlockPos, BlockState>>(this.placedBarriers.entrySet())) {
                BlockPos pos = entry.getKey();
                try {
                    BlockState cur = level.getBlockState(pos);
                    if (cur.is(target.getBlock())) continue;
                    level.setBlock(pos, target, 3);
                }
                catch (Throwable throwable) {}
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] barrier repair failed", t);
        }
    }

    public int ultPointsOf(UUID id) {
        return this.ultPoints.getOrDefault(id, 0);
    }

    public int ultMaxOf(UUID id) {
        return ValoLoadout.ultMax(this.agentOf(id));
    }

    public boolean ultReady(UUID id) {
        return this.ultPointsOf(id) >= this.ultMaxOf(id);
    }

    public void addUltPoint(ServerPlayer player, int amount, String reason) {
        try {
            if (player == null || amount <= 0) {
                return;
            }
            UUID id = player.getUUID();
            if (!this.abilityCharges.containsKey(id) && !this.agentChoice.containsKey(id)) {
                return;
            }
            int max = this.ultMaxOf(id);
            int before = this.ultPointsOf(id);
            if (before >= max) {
                return;
            }
            int after = Math.min(max, before + amount);
            this.ultPoints.put(id, after);
            if (after >= max && before < max) {
                this.putUltSlot(player, true);
                player.sendSystemMessage(Component.literal("[\u5927\u62db] \u51c6\u5907\u5b8c\u6bd5\uff0c\u6309 X \u4f7f\u7528").withStyle(ChatFormatting.AQUA));
            }
            ValoNetwork.sendUlt(player, after, max);
            ValoMode.LOG.info("[Valorant] ult {} +{} ({}) -> {}/{}", new Object[]{player.getName().getString(), amount, reason, after, max});
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] addUltPoint failed", t);
        }
    }

    public void consumeUlt(ServerPlayer player) {
        try {
            UUID id = player.getUUID();
            this.ultPoints.put(id, 0);
            player.getInventory().setItem(3, ItemStack.EMPTY);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
            ValoNetwork.sendUlt(player, 0, this.ultMaxOf(id));
            int guard = this.ultGuardTicks(this.agentOf(id));
            if (guard > 0) {
                this.ultDeathGuard.put(id, this.getServerLevel().getGameTime() + (long)guard);
            } else {
                this.ultDeathGuard.remove(id);
            }
            ValoMode.LOG.info("[Valorant] ult consumed by {}", (Object)player.getName().getString());
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] consumeUlt failed", t);
        }
    }

    private void putUltSlot(ServerPlayer player, boolean give) {
        try {
            Inventory inv = player.getInventory();
            if (give) {
                ItemStack ult = ValoLoadout.ult(this.agentOf(player.getUUID()));
                if (!ult.isEmpty()) {
                    inv.setItem(3, ult);
                }
            } else {
                inv.setItem(3, ItemStack.EMPTY);
            }
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] putUltSlot failed", t);
        }
    }

    public void spawnUltOrbs() {
        this.clearUltOrbs();
        if (this.orbSpawns.isEmpty()) {
            ValoMode.LOG.info("[Valorant] no ult orb spawn configured (\u7528 /valo orb add <pos> \u8bbe\u7f6e)");
            return;
        }
        try {
            for (int i = 0; i < this.orbSpawns.size(); ++i) {
                BlockPos base = this.orbSpawns.get(i);
                BlockPos ground = this.findGround(base);
                this.spawnOrbAt((double)ground.getX() + 0.5, (double)ground.getY() + 0.4, (double)ground.getZ() + 0.5);
                ValoMode.LOG.info("[Valorant] ult orb #{} at {}", (Object)(i + 1), (Object)ground);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spawn ult orbs failed", t);
        }
    }

    public void setOrbHolding(UUID id, boolean holding) {
        if (holding) {
            ServerPlayer holder = this.getPlayerByUUID(id).orElse(null);
            if (holder != null && this.tryPickupGunOnInteract(holder)) {
                return;
            }
            this.orbHolders.add(id);
        } else {
            this.orbHolders.remove(id);
            this.orbChannel.remove(id);
            this.orbLockPos.remove(id);
            this.getPlayerByUUID(id).ifPresent(this::releaseCrouch);
        }
    }

    public void setSpikeHolding(UUID id, boolean holding) {
        if (holding) {
            this.spikeHolders.add(id);
        } else {
            this.spikeHolders.remove(id);
        }
    }

    public boolean isSpikeHolding(UUID id) {
        return this.spikeHolders.contains(id);
    }

    public List<BlockPos> orbSpawns() {
        return this.orbSpawns;
    }

    public int addOrbSpawn(BlockPos pos) {
        this.orbSpawns.add(pos);
        if (this.isMatchRunning()) {
            this.spawnUltOrbs();
        }
        return this.orbSpawns.size();
    }

    public boolean removeOrbSpawn(int index1Based) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.orbSpawns.size()) {
            return false;
        }
        this.orbSpawns.remove(i);
        if (this.isMatchRunning()) {
            this.spawnUltOrbs();
        }
        return true;
    }

    public boolean setOrbSpawn(int index1Based, BlockPos pos) {
        int i = index1Based - 1;
        if (i < 0 || i >= this.orbSpawns.size()) {
            return false;
        }
        this.orbSpawns.set(i, pos);
        if (this.isMatchRunning()) {
            this.spawnUltOrbs();
        }
        return true;
    }

    public void clearOrbSpawns() {
        this.orbSpawns.clear();
        this.clearUltOrbs();
    }

    public String debugRespawnOrbs() {
        this.spawnUltOrbs();
        return "ult orbs respawned: " + this.ultOrbEntities.size() + " (spawn points: " + this.orbSpawns.size() + ")";
    }

    public String debugGunTable() {
        StringBuilder sb = new StringBuilder("\n");
        sb.append(String.format("%-10s %8s %8s %6s %8s %8s%n", "\u67aa\u68b0", "\u5b98\u65b9\u8eab\u4f53", "\u5b98\u65b9\u7206\u5934", "\u5f39\u4e38", "json\u4f24\u5bb3", "json\u500d\u7387"));
        try {
            CommonAssetsManager manager = CommonAssetsManager.getInstance();
            for (String key : ValoGunStats.keys()) {
                Float body = ValoGunStats.bodyDamage(key);
                Float hm = ValoGunStats.headMultiplier(key);
                float head = body == null ? 0.0f : body.floatValue() * (hm == null ? 1.0f : hm.floatValue());
                String jsonDmg = "?";
                String jsonMult = "?";
                String pellets = "?";
                try {
                    BulletData bullet;
                    ResourceLocation id = new ResourceLocation(GAME_TYPE, key);
                    CommonGunIndex index = manager.getGunIndex(id);
                    if (index != null && index.getGunData() != null && (bullet = index.getGunData().getBulletData()) != null) {
                        jsonDmg = String.format("%.1f", Float.valueOf(bullet.getDamageAmount()));
                        pellets = String.valueOf(bullet.getBulletAmount());
                        if (bullet.getExtraDamage() != null) {
                            jsonMult = String.format("%.3f", Float.valueOf(bullet.getExtraDamage().getHeadShotMultiplier()));
                        }
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                sb.append(String.format("%-10s %8.1f %8.1f %6s %8s %8s%n", key, Float.valueOf(body == null ? 0.0f : body.floatValue()), Float.valueOf(head), pellets, jsonDmg, jsonMult));
            }
        }
        catch (Throwable t) {
            sb.append("\u8bfb\u53d6\u5931\u8d25: ").append(t);
        }
        return sb.toString();
    }

    public String debugSetUlt(ServerPlayer player, int points) {
        UUID id = player.getUUID();
        int max = this.ultMaxOf(id);
        int v = Math.max(0, Math.min(max, points));
        this.ultPoints.put(id, v);
        if (v >= max) {
            this.putUltSlot(player, true);
        } else {
            this.putUltSlot(player, false);
        }
        ValoNetwork.sendUlt(player, v, max);
        return "ult " + v + "/" + max;
    }

    private Vec3 attackerSpawnCenter() {
        try {
            List<SpawnPointData> spawns = this.getMapTeams().getSpawnPointsByTeam(TEAM_ATK);
            if (spawns != null && !spawns.isEmpty()) {
                double sx = 0.0;
                double sy = 0.0;
                double sz = 0.0;
                for (SpawnPointData sp : spawns) {
                    sx += (double)sp.getX();
                    sy += (double)sp.getY();
                    sz += (double)sp.getZ();
                }
                int n = spawns.size();
                return new Vec3(sx / (double)n, sy / (double)n, sz / (double)n);
            }
        }
        catch (Throwable spawns) {
            // empty catch block
        }
        BlockPos shared = this.getServerLevel().getSharedSpawnPos();
        return new Vec3(shared.getX(), shared.getY(), shared.getZ());
    }

    private BlockPos findGround(BlockPos from) {
        ServerLevel level = this.getServerLevel();
        BlockPos p = from.above(4);
        for (int i = 0; i < 16; ++i) {
            if (level.getBlockState(p).isSolid() && level.getBlockState(p.above()).isAir()) {
                return p.above();
            }
            p = p.below();
        }
        return from;
    }

    private void spawnOrbAt(double x, double y, double z) {
        try {
            ItemStack orb = new ItemStack((ItemLike)ValoItems.ENERGY_ORB.get());
            ItemEntity entity = new ItemEntity(this.getServerLevel(), x, y, z, orb);
            entity.setNoGravity(false);
            entity.setPickUpDelay(Short.MAX_VALUE);
            entity.lifespan = Integer.MAX_VALUE;
            entity.setNeverPickUp();
            this.getServerLevel().addFreshEntity(entity);
            this.ultOrbEntities.add(entity);
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spawn orb failed", t);
        }
    }

    public void clearUltOrbs() {
        for (ItemEntity e : this.ultOrbEntities) {
            try {
                if (e == null || !e.isAlive()) continue;
                e.discard();
            }
            catch (Throwable throwable) {}
        }
        this.ultOrbEntities.clear();
        this.orbChannel.clear();
        this.orbLockPos.clear();
    }

    private void tickUltOrbs() {
        if (this.ultOrbEntities.isEmpty() || this.phase == Phase.IDLE || this.phase == Phase.MATCH_END || this.phase == Phase.ROUND_END) {
            this.orbChannel.clear();
            return;
        }
        try {
            HashSet<UUID> stillChanneling = new HashSet<>();
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(player -> {
                    UUID id = player.getUUID();
                    if (!player.isAlive() || player.isSpectator()) {
                        this.orbChannel.remove(id);
                        return;
                    }
                    ItemEntity nearest = null;
                    double bestDist = 3.0;
                    for (ItemEntity orb : this.ultOrbEntities) {
                        double d;
                        if (orb == null || !orb.isAlive() || !((d = orb.position().distanceTo(player.position())) <= bestDist)) continue;
                        bestDist = d;
                        nearest = orb;
                    }
                    if (nearest == null || !this.orbHolders.contains(id)) {
                        this.orbChannel.remove(id);
                        this.orbLockPos.remove(id);
                        return;
                    }
                    int ticks = this.orbChannel.getOrDefault(id, 0) + 1;
                    this.orbChannel.put(id, ticks);
                    stillChanneling.add(id);
                    Vec3 anchor = this.orbLockPos.computeIfAbsent(id, k -> player.position());
                    this.lockInPlace((ServerPlayer)player, anchor);
                    if (ticks >= 40) {
                        this.orbChannel.remove(id);
                        this.orbLockPos.remove(id);
                        this.releaseCrouch((ServerPlayer)player);
                        this.absorbOrb((ServerPlayer)player, nearest);
                    } else {
                        this.showOrbProgress((ServerPlayer)player, ticks);
                    }
                });
            }
            this.orbChannel.keySet().removeIf(id -> !stillChanneling.contains(id));
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] tick ult orbs failed", t);
        }
    }

    private void absorbOrb(ServerPlayer player, ItemEntity orb) {
        try {
            this.ultOrbEntities.remove(orb);
            orb.discard();
            this.addUltPoint(player, 1, "orb");
            this.getServerLevel().playSound(null, player.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.6f);
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] absorb orb failed", t);
        }
    }

    private void showOrbProgress(ServerPlayer player, int ticks) {
        int total = 10;
        int filled = Math.min(total, ticks * total / 40);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < total; ++i) {
            sb.append(i < filled ? (char)'\u2588' : '\u2591');
        }
        sb.append(' ').append(ticks * 100 / 40).append('%');
        player.displayClientMessage(Component.literal(sb.toString()).withStyle(ChatFormatting.AQUA), true);
    }

    private void updateBossBar(long now) {
        try {
            long remain = Math.max(0L, this.phaseEndTick - now);
            int sec = (int)Math.ceil((double)remain / 20.0);
            String phaseName = switch (this.phase) {
                case BUY -> "\u8d2d\u4e70\u9636\u6bb5";
                case LIVE -> "\u6218\u6597\u9636\u6bb5";
                case ROUND_END -> "\u56de\u5408\u7ed3\u675f";
                default -> "\u7b49\u5f85";
            };
            int total = switch (this.phase) {
                case BUY -> {
                    if (this.roundNumber == 1) {
                        yield firstBuySeconds;
                    }
                    yield buySeconds;
                }
                case LIVE -> liveSeconds;
                case ROUND_END -> roundEndSeconds;
                default -> 1;
            };
            float progress = total <= 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, (float)remain / ((float)total * 20.0f)));
            int atkScore = this.scoreOf(this.attackers());
            int defScore = this.scoreOf(this.defenders());
            boolean isMatchPoint = Math.max(atkScore, defScore) == roundsToWin - 1;
            String mpSuffix = isMatchPoint && this.phase == Phase.BUY ? " \u00b7 \u3010\u8d5b\u70b9\u3011" : "";
            BossEvent.BossBarColor color = switch (this.phase) {
                case BUY -> {
                    if (isMatchPoint) {
                        yield BossEvent.BossBarColor.PINK;
                    }
                    yield BossEvent.BossBarColor.YELLOW;
                }
                case LIVE -> BossEvent.BossBarColor.RED;
                default -> BossEvent.BossBarColor.BLUE;
            };
            String text = String.format("\u7b2c %d \u56de\u5408 \u00b7 %s %02d:%02d \u00b7 %d : %d%s", this.roundNumber, phaseName, sec / 60, sec % 60, atkScore, defScore, mpSuffix);
            if (this.spikeState == SpikeState.PLANTED || this.spikeState == SpikeState.DEFUSING) {
                text = String.format("\u7206\u80fd\u5668\u5df2\u5b89\u653e \u00b7 %d : %d", this.scoreOf(this.attackers()), this.scoreOf(this.defenders()));
                progress = 1.0f;
                color = BossEvent.BossBarColor.PURPLE;
            }
            this.bossBar.setName(Component.literal(text));
            this.bossBar.setProgress(progress);
            this.bossBar.setColor(color);
            HashSet<ServerPlayer> shouldSee = new HashSet<>();
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                pd.getPlayer().ifPresent(shouldSee::add);
            }
            for (ServerPlayer p : new ArrayList<ServerPlayer>(this.bossBar.getPlayers())) {
                if (shouldSee.contains(p)) continue;
                this.bossBar.removePlayer(p);
            }
            for (ServerPlayer p : shouldSee) {
                if (this.bossBar.getPlayers().contains(p)) continue;
                this.bossBar.addPlayer(p);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] bossbar update failed", t);
        }
    }

    public boolean blocksBreakingAt(BlockPos pos) {
        if (this.phase != Phase.BUY) {
            return false;
        }
        for (AreaData area : this.barrierAreas) {
            if (!area.isBlockPosInArea(pos)) continue;
            return true;
        }
        return this.placedBarriers.containsKey(pos);
    }

    private void placeBarriers() {
        this.removeAllBarriers();
        ServerLevel level = this.getServerLevel();
        int total = 0;
        int skipped = 0;
        for (AreaData area : this.barrierAreas) {
            BlockPos a = area.pos1();
            BlockPos b = area.pos2();
            int x1 = Math.min(a.getX(), b.getX());
            int x2 = Math.max(a.getX(), b.getX());
            int y1 = Math.min(a.getY(), b.getY());
            int y2 = Math.max(a.getY(), b.getY());
            int z1 = Math.min(a.getZ(), b.getZ());
            int z2 = Math.max(a.getZ(), b.getZ());
            int volume = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
            if (volume > 20000) {
                ValoMode.LOG.warn("[Valorant] barrier area too large ({} blocks), skipped", (Object)volume);
                continue;
            }
            int placed = 0;
            int skip = 0;
            for (int x = x1; x <= x2; ++x) {
                for (int y = y1; y <= y2; ++y) {
                    for (int z = z1; z <= z2; ++z) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!level.isLoaded(pos)) continue;
                        BlockState old = level.getBlockState(pos);
                        if (!old.isAir() && !this.barrierForceReplace) {
                            ++skip;
                            continue;
                        }
                        if (old == BARRIER_BLOCK) continue;
                        level.setBlock(pos, BARRIER_BLOCK, 3);
                        this.placedBarriers.put(pos, old);
                        ++placed;
                    }
                }
            }
            total += placed;
            skipped += skip;
            ValoLog.dbg("[Valorant] barrier {} -> {} block(s), skipped {} non-air", a.toShortString() + ".." + b.toShortString(), placed, skip);
        }
        ValoMode.LOG.info("[Valorant] placed {} barrier block(s) in {} area(s), skipped {}", new Object[]{total, this.barrierAreas.size(), skipped});
        if (total == 0) {
            ValoMode.LOG.warn("[Valorant] no barrier placed! area may be inside solid blocks. Use /valo barrier force on to replace non-air blocks.");
        }
    }

    private void removeAllBarriers() {
        if (this.placedBarriers.isEmpty()) {
            return;
        }
        ServerLevel level = this.getServerLevel();
        ArrayList<Map.Entry<BlockPos, BlockState>> entries = new ArrayList<Map.Entry<BlockPos, BlockState>>(this.placedBarriers.entrySet());
        entries.sort((e1, e2) -> Integer.compare(((BlockPos)e1.getKey()).getY(), ((BlockPos)e2.getKey()).getY()));
        int restored = 0;
        int failed = 0;
        for (Map.Entry entry : entries) {
            BlockPos pos = (BlockPos)entry.getKey();
            try {
                level.getChunkAt(pos);
                level.setBlock(pos, (BlockState)entry.getValue(), 3);
                this.placedBarriers.remove(pos);
                ++restored;
            }
            catch (Throwable t) {
                ++failed;
                ValoMode.LOG.warn("[Valorant] restore barrier failed at {}", (Object)pos, (Object)t);
            }
        }
        if (restored > 0 || failed > 0) {
            ValoMode.LOG.info("[Valorant] barriers restored={} failed={} remaining={}", new Object[]{restored, failed, this.placedBarriers.size()});
        }
    }

    private void resetHalfTimeForAll() {
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            Optional opt = pd.getPlayer();
            if (opt.isEmpty()) continue;
            ServerPlayer sp = (ServerPlayer)opt.get();
            try {
                UUID id = sp.getUUID();
                this.credits.put(id, startCredits);
                this.lossStreak.put(id, 0);
                this.ultPoints.remove(id);
                this.abilityCharges.remove(id);
                this.chargesOf((UUID)id)[2] = 1;
                this.putUltSlot(sp, false);
                ValoNetwork.sendUlt(sp, this.ultPointsOf(id), this.ultMaxOf(id));
                this.applyLoadout(sp, false);
                sp.sendSystemMessage(Component.literal("credits: " + startCredits).withStyle(ChatFormatting.AQUA));
            }
            catch (Throwable t) {
                ValoMode.LOG.warn("[Valorant] half-time reset failed for one player", t);
            }
        }
        ValoMode.LOG.info("[Valorant] half-time reset: credits={}, ult/skills cleared", (Object)startCredits);
    }

    public int refillPracticeAmmo(ServerPlayer player) {
        int n = 0;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); ++i) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) continue;
            try {
                Item item = stack.getItem();
                if (!(item instanceof IGun)) continue;
                IGun gun = (IGun)item;
                gun.setMaxDummyAmmoAmount(stack, 9999);
                gun.setDummyAmmoAmount(stack, 9999);
                ++n;
                continue;
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return n;
    }

    public BlockPos rangeOrigin() {
        return this.rangeOrigin;
    }

    public void setRangeOrigin(BlockPos pos) {
        this.rangeOrigin = pos;
    }

    public List<BlockPos> rangeSpawns() {
        return this.rangeSpawns;
    }

    public int rangeArmor() {
        return this.rangeArmor;
    }

    public void setRangeArmor(int level) {
        this.rangeArmor = Math.max(0, Math.min(2, level));
    }

    public boolean inRange(Entity ent) {
        if (this.rangeOrigin == null || ent == null) {
            return false;
        }
        return ent.blockPosition().distSqr(this.rangeOrigin) < 9216.0;
    }

    private void grantRangeCredits() {
        if (this.rangeOrigin == null) {
            return;
        }
        try {
            for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
                ServerPlayer p;
                Optional opt = pd.getPlayer();
                if (opt.isEmpty() || !this.inRange(p = (ServerPlayer)opt.get()) || this.getCredits(p.getUUID()) >= CREDIT_CAP) continue;
                this.credits.put(p.getUUID(), CREDIT_CAP);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void addRangeSpawnRaw(BlockPos pos) {
        if (!this.rangeSpawns.contains(pos)) {
            this.rangeSpawns.add(pos.immutable());
        }
    }

    public boolean teleportToRange(ServerPlayer player) {
        if (this.rangeOrigin == null) {
            return false;
        }
        player.teleportTo(this.getServerLevel(), (double)this.rangeOrigin.getX() + 0.5, this.rangeOrigin.getY(), (double)this.rangeOrigin.getZ() + 0.5, player.getYRot(), player.getXRot());
        return true;
    }

    private static int rangeArmorValue(int level) {
        return level >= 2 ? ARMOR_MAX : (level == 1 ? ARMOR_MAX / 2 : 0);
    }

    private void dressRangeTarget(Mob mob) {
        try {
            mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public float applyRangeArmor(UUID targetId, float damage) {
        int armor = this.rangeTargetArmor.getOrDefault(targetId, 0);
        if (armor <= 0 || damage <= 0.0f) {
            return damage;
        }
        float wantAbsorb = damage * ARMOR_ABSORB_RATE;
        float actualAbsorb = Math.min(wantAbsorb, (float)armor);
        this.rangeTargetArmor.put(targetId, armor - (int)Math.ceil(actualAbsorb));
        return Math.max(0.0f, damage - actualAbsorb);
    }

    public boolean isRangeTarget(Entity ent) {
        return ent != null && ent.getTags().contains("valo_range_target");
    }

    public String addRangeSpawn(ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        if (!this.rangeSpawns.contains(pos)) {
            this.rangeSpawns.add(pos.immutable());
        }
        return "\u9776\u4f4d\u5df2\u6dfb\u52a0: " + pos.toShortString() + "\uff08\u5171 " + this.rangeSpawns.size() + " \u4e2a\uff09";
    }

    public String clearRange() {
        for (UUID id : this.rangeTargets.values()) {
            Entity ent = this.getServerLevel().getEntity(id);
            if (ent == null) continue;
            ent.discard();
        }
        this.rangeTargets.clear();
        this.rangeRespawn.clear();
        this.rangeTargetArmor.clear();
        int n = this.rangeSpawns.size();
        this.rangeSpawns.clear();
        return "\u5df2\u6e05\u7406 " + n + " \u4e2a\u9776\u4f4d";
    }

    public String spawnRangeTargets() {
        for (BlockPos pos : this.rangeSpawns) {
            this.spawnOneRangeTarget(pos);
        }
        return "\u5df2\u751f\u6210 " + this.rangeSpawns.size() + " \u4e2a\u9776\u5b50";
    }

    private void spawnOneRangeTarget(BlockPos pos) {
        try {
            ServerLevel level = this.getServerLevel();
            Zombie zombie = EntityType.ZOMBIE.create(level);
            if (zombie == null) {
                return;
            }
            zombie.moveTo((double)pos.getX() + 0.5, pos.getY(), (double)pos.getZ() + 0.5, 0.0f, 0.0f);
            zombie.setNoAi(true);
            zombie.setSilent(true);
            zombie.setPersistenceRequired();
            zombie.setCustomName(Component.literal("\u9776\u5b50"));
            zombie.setCustomNameVisible(false);
            zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
            AttributeInstance attr = zombie.getAttribute(Attributes.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(100.0);
            }
            zombie.setHealth(100.0f);
            this.dressRangeTarget(zombie);
            zombie.addTag("valo_range_target");
            this.rangeTargetArmor.put(zombie.getUUID(), ValorantMap.rangeArmorValue(this.rangeArmor));
            level.addFreshEntity(zombie);
            this.rangeTargets.put(pos, zombie.getUUID());
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] spawn range target failed", t);
        }
    }

    private void tickRangeTargets(long now) {
        if (this.rangeSpawns.isEmpty()) {
            return;
        }
        for (BlockPos pos : this.rangeSpawns) {
            boolean needRespawn;
            UUID id = this.rangeTargets.get(pos);
            if (id == null) {
                needRespawn = true;
            } else {
                Entity ent = this.getServerLevel().getEntity(id);
                boolean bl = needRespawn = ent == null || !ent.isAlive();
                if (needRespawn && ent != null) {
                    ent.discard();
                    this.rangeTargets.remove(pos);
                }
            }
            if (!needRespawn) {
                this.rangeRespawn.remove(pos);
                continue;
            }
            Long due = this.rangeRespawn.get(pos);
            if (due == null) {
                this.rangeRespawn.put(pos, now + 60L);
                continue;
            }
            if (now < due) continue;
            this.rangeRespawn.remove(pos);
            this.spawnOneRangeTarget(pos);
        }
    }

    public void addDamageDealt(UUID id, float amount) {
        if (amount > 0.0f) {
            this.damageDealt.merge(id, Math.round(amount), Integer::sum);
        }
    }

    public int damageDealtOf(UUID id) {
        return this.damageDealt.getOrDefault(id, 0);
    }

    public int getCredits(UUID id) {
        return this.credits.getOrDefault(id, 0);
    }

    public void setCredits(UUID id, int value) {
        this.credits.put(id, Math.max(0, Math.min(CREDIT_CAP, value)));
        this.getPlayerByUUID(id).ifPresent(p -> p.sendSystemMessage(Component.literal("credits: " + this.getCredits(id)).withStyle(ChatFormatting.AQUA)));
    }

    public void addCredits(UUID id, int delta) {
        this.setCredits(id, this.getCredits(id) + delta);
    }

    public void handleKill(ServerPlayer victim, ServerPlayer killer) {
        if (killer != null && killer != victim) {
            this.addCredits(killer.getUUID(), killCredits);
            this.addUltPoint(killer, 1, "kill");
            this.killCount.merge(killer.getUUID(), 1, Integer::sum);
        }
        this.deathCount.merge(victim.getUUID(), 1, Integer::sum);
        try {
            this.dropSpikeFromInventory(victim);
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] drop spike on death failed", t);
        }
        this.syncToClient();
    }

    public void onPlayerDeath(ServerPlayer victim) {
        try {
            UUID id = victim.getUUID();
            boolean wasCarrier = false;
            for (ItemStack st : victim.getInventory().items) {
                if (!this.isSpikeStack(st)) continue;
                wasCarrier = true;
                break;
            }
            if (wasCarrier) {
                this.announcerToAll(ValoSounds.ANN_CARRIER_KILLED);
            }
            this.checkLastPlayerLeft();
            WarStore pistol = new WarStore(ValoShop.get(this.pistolChoice.get(id)), 5);
            WarStore rifle = new WarStore(ValoShop.get(this.rifleChoice.get(id)), 6);
            WarStore drop = null;
            if (rifle.entry != null && pistol.entry != null) {
                drop = rifle.entry.price() >= pistol.entry.price() ? rifle : pistol;
            } else if (rifle.entry != null) {
                drop = rifle;
            } else if (pistol.entry != null) {
                drop = pistol;
            }
            if (drop == null) {
                return;
            }
            Inventory inv = victim.getInventory();
            ItemStack gun = inv.getItem(drop.slot);
            if (gun.isEmpty()) {
                return;
            }
            inv.setItem(drop.slot, ItemStack.EMPTY);
            int otherSlot = drop.slot == 6 ? 5 : 6;
            inv.setItem(otherSlot, ItemStack.EMPTY);
            inv.setChanged();
            victim.inventoryMenu.broadcastChanges();
            victim.containerMenu.broadcastChanges();
            if (this.hasUltDeathGuard(victim)) {
                ValoMode.LOG.info("[Valorant] {} died during ult, no drop", (Object)victim.getName().getString());
                return;
            }
            ItemEntity entity = new ItemEntity(this.getServerLevel(), victim.getX(), victim.getY() + 0.5, victim.getZ(), gun.copy());
            entity.setPickUpDelay(20);
            this.getServerLevel().addFreshEntity(entity);
            this.trackDrop(entity);
            this.pistolChoice.remove(id);
            this.rifleChoice.remove(id);
            ValoMode.LOG.info("[Valorant] {} dropped {} on death", (Object)victim.getName().getString(), (Object)drop.entry.display());
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] death weapon drop failed", t);
        }
    }

    public void onWeaponDropped(ServerPlayer player, ItemStack stack) {
        try {
            UUID id = player.getUUID();
            String gunKey = this.gunKeyOf(stack);
            if (gunKey == null) {
                return;
            }
            ValoShop.Entry entry = ValoShop.get(gunKey);
            if (entry == null) {
                return;
            }
            if (entry.slot() == 5) {
                this.pistolChoice.remove(id);
            } else {
                this.rifleChoice.remove(id);
            }
            ValoMode.LOG.info("[Valorant] {} dropped {}", (Object)player.getName().getString(), (Object)gunKey);
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] weapon dropped handling failed", t);
        }
    }

    public String gunKeyOf(ItemStack stack) {
        try {
            IGun gun = IGun.getIGunOrNull((ItemStack)stack);
            if (gun == null) {
                return null;
            }
            ResourceLocation gunId = gun.getGunId(stack);
            if (gunId == null) {
                return null;
            }
            String path = gunId.getPath();
            return ValoShop.get(path) != null ? path : null;
        }
        catch (Throwable t) {
            return null;
        }
    }

    public boolean canPickupSpike(ServerPlayer player) {
        return !this.isDefender(player);
    }

    public boolean isSpikeStack(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is((Item)ValoItems.SPIKE.get());
    }

    public void clearSpikeFromInventory(ServerPlayer player) {
        try {
            ItemStack main;
            Inventory inv = player.getInventory();
            for (int i = 0; i < inv.getContainerSize(); ++i) {
                if (!this.isSpikeStack(inv.getItem(i))) continue;
                inv.setItem(i, ItemStack.EMPTY);
            }
            if (this.isSpikeStack(player.getOffhandItem())) {
                player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            }
            if (this.isSpikeStack(main = player.getMainHandItem())) {
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            }
            inv.setChanged();
            player.inventoryMenu.broadcastChanges();
            player.containerMenu.broadcastChanges();
            ValoMode.LOG.info("[Valorant] cleared spike from {} inventory", (Object)player.getName().getString());
        }
        catch (Throwable t) {
            ValoMode.LOG.warn("[Valorant] clear spike from inventory failed", t);
        }
    }

    private void keepSpikeDropAlive() {
        try {
            if (this.spikeDropEntity != null) {
                if (!this.spikeDropEntity.isAlive()) {
                    this.spikeDropEntity = null;
                } else {
                    this.spikeDropEntity.setExtendedLifetime();
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void updateSpikeGlow() {
        try {
            if (this.spikeDropEntity != null && this.spikeDropEntity.isAlive()) {
                this.spikeDropEntity.setGlowingTag(true);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] spike glow failed", t);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static EntityDataAccessor<Byte> getSharedFlags() {
        if (sharedFlagsResolved) return sharedFlagsAccessor;
        Class<ValorantMap> clazz = ValorantMap.class;
        synchronized (ValorantMap.class) {
            if (sharedFlagsResolved) return sharedFlagsAccessor;
            try {
                Field f = ObfuscationReflectionHelper.findField(Entity.class, "DATA_SHARED_FLAGS_ID");
                f.setAccessible(true);
                sharedFlagsAccessor = (EntityDataAccessor)f.get(null);
                if (sharedFlagsAccessor != null) {
                    ValoLog.dbg("[Valorant] DATA_SHARED_FLAGS_ID resolved", new Object[0]);
                }
            }
            catch (Throwable t) {
                ValoMode.LOG.warn("[Valorant] cannot resolve DATA_SHARED_FLAGS_ID, spike glow for attackers disabled", t);
            }
            sharedFlagsResolved = true;
            // ** MonitorExit[var0] (shouldn't be in output)
            return sharedFlagsAccessor;
        }
    }

    public ArrayList<ItemStack> getKits(BaseTeam team) {
        return new ArrayList<ItemStack>(this.kits.computeIfAbsent(team.name, k -> new ArrayList()));
    }

    public void addKits(BaseTeam team, ItemStack stack) {
        this.kits.computeIfAbsent(team.name, k -> new ArrayList()).add(stack.copy());
    }

    public void setStartKits(Map<String, ArrayList<ItemStack>> data) {
        this.kits.clear();
        data.forEach((k, v) -> this.kits.put((String)k, new ArrayList(v)));
    }

    public void setAllTeamKits(ItemStack stack) {
        this.kits.clear();
        this.attackers().ifPresent(t -> this.kits.put(t.name, new ArrayList<ItemStack>(List.of(stack.copy()))));
        this.defenders().ifPresent(t -> this.kits.put(t.name, new ArrayList<ItemStack>(List.of(stack.copy()))));
    }

    public Map<String, List<ItemStack>> getStartKits() {
        HashMap<String, List<ItemStack>> out = new HashMap<String, List<ItemStack>>();
        this.kits.forEach((k, v) -> out.put((String)k, new ArrayList(v)));
        return out;
    }

    private int scoreOf(Optional<BaseTeam> team) {
        return team.map(BaseTeam::getScores).orElse(0);
    }

    private void checkLastPlayerLeft() {
        try {
            for (BaseTeam team : new BaseTeam[]{this.attackers().orElse(null), this.defenders().orElse(null)}) {
                if (team == null || team.getPlayerList().size() <= 1 || this.aliveCount(team) != 1) continue;
                this.announcerToTeam(team, ValoSounds.ANN_LAST_PLAYER);
            }
        }
        catch (Throwable t) {
            ValoMode.LOG.debug("[Valorant] checkLastPlayerLeft failed", t);
        }
    }

    public boolean debugSkipBuy() {
        if (this.phase != Phase.BUY) {
            return false;
        }
        this.startLive();
        return true;
    }

    public int debugKillTeam(String side) {
        BaseTeam team = this.teamBySide(side);
        if (team == null) {
            return -1;
        }
        int n = 0;
        for (UUID id : new ArrayList<>(team.getPlayerList())) {
            ServerPlayer p = this.getPlayerByUUID(id).orElse(null);
            if (p == null || !p.isAlive() || p.isSpectator()) continue;
            p.invulnerableTime = 0;
            p.setHealth(0.0f);
            ++n;
        }
        return n;
    }

    public boolean debugWinRound(String side) {
        BaseTeam team = this.teamBySide(side);
        if (team == null) {
            return false;
        }
        this.endRound(team);
        return true;
    }

    public void debugSetScore(int atk, int def) {
        this.attackers().ifPresent(t -> t.setScores(atk));
        this.defenders().ifPresent(t -> t.setScores(def));
    }

    public String debugPlantNow(ServerPlayer planter) {
        if (this.spikeState == SpikeState.PLANTED || this.spikeState == SpikeState.DEFUSING) {
            return "already planted";
        }
        if (!this.isInBombArea(planter)) {
            return "not in bomb site";
        }
        this.spikeState = SpikeState.PLANTING;
        this.planterUuid = planter.getUUID();
        this.planterStartPos = planter.blockPosition();
        this.actionStartTick = this.getServerLevel().getGameTime();
        this.completePlant(planter);
        return this.spikePos == null ? "plant failed" : "planted at " + this.spikePos.toShortString();
    }

    public String debugDefuseNow(ServerPlayer defuser) {
        if (this.spikeState != SpikeState.PLANTED) {
            return "no planted spike";
        }
        this.completeDefuse(defuser);
        return "defused";
    }

    public int debugReviveAll() {
        int n = 0;
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            Optional opt = pd.getPlayer();
            if (opt.isEmpty()) continue;
            ServerPlayer p = (ServerPlayer)opt.get();
            if (!p.isAlive()) {
                p.respawn();
            }
            p.setHealth(p.getMaxHealth());
            p.getFoodData().setFoodLevel(20);
            p.getFoodData().setSaturation(0.0f);
            ++n;
        }
        return n;
    }

    public int debugGiveCredits(String side, int amount) {
        BaseTeam team = this.teamBySide(side);
        if (team == null) {
            return -1;
        }
        for (UUID id : team.getPlayerList()) {
            this.addCredits(id, amount);
        }
        return team.getPlayerList().size();
    }

    private BaseTeam teamBySide(String side) {
        if (side == null) {
            return null;
        }
        String s = side.toLowerCase();
        if (s.startsWith("atk") || s.startsWith("a")) {
            return this.attackers().orElse(null);
        }
        if (s.startsWith("def") || s.startsWith("d")) {
            return this.defenders().orElse(null);
        }
        return null;
    }

    private int aliveCount(BaseTeam team) {
        int n = 0;
        for (UUID id : team.getPlayerList()) {
            ServerPlayer p = this.getPlayerByUUID(id).orElse(null);
            if (p == null || !p.isAlive() || p.isSpectator() || !(p.getHealth() > 0.0f)) continue;
            ++n;
        }
        return n;
    }

    private void broadcast(Component message) {
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> p.sendSystemMessage(message));
        }
    }

    private void actionBarAll(Component message) {
        for (PlayerData pd : this.getMapTeams().getJoinedPlayers()) {
            pd.getPlayer().ifPresent(p -> p.displayClientMessage(message, true));
        }
    }

    public Phase phase() {
        return this.phase;
    }

    public int roundNumber() {
        return this.roundNumber;
    }

    public boolean isMatchRunning() {
        return this.isStart && this.phase != Phase.IDLE && this.phase != Phase.MATCH_END;
    }

    public static enum Phase {
        IDLE,
        BUY,
        LIVE,
        ROUND_END,
        MATCH_END;

    }

    public static enum SpikeState {
        NONE,
        PLANTING,
        PLANTED,
        DEFUSING;

    }

    private static final class WarStore {
        final ValoShop.Entry entry;
        final int slot;

        WarStore(ValoShop.Entry entry, int slot) {
            this.entry = entry;
            this.slot = slot;
        }
    }
}
