package com.yg.valomode;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.UUID;
import java.util.Optional;

/** 网络包定义。 */
public final class ValoNetwork {

    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ValoMode.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private ValoNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, UseAbilityPacket.class,
                UseAbilityPacket::encode, UseAbilityPacket::decode,
                UseAbilityPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, OpenShopPacket.class,
                OpenShopPacket::encode, OpenShopPacket::decode,
                OpenShopPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, DriftPacket.class,
                DriftPacket::encode, DriftPacket::decode,
                DriftPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SetAgentPacket.class,
                SetAgentPacket::encode, SetAgentPacket::decode,
                SetAgentPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, ArmorSyncPacket.class,
                ArmorSyncPacket::encode, ArmorSyncPacket::decode,
                ArmorSyncPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, MatchStatePacket.class,
                MatchStatePacket::encode, MatchStatePacket::decode,
                MatchStatePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, OpenAgentScreenPacket.class,
                OpenAgentScreenPacket::encode, OpenAgentScreenPacket::decode,
                OpenAgentScreenPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SidePacket.class,
                SidePacket::encode, SidePacket::decode,
                SidePacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, EnemyListPacket.class,
                EnemyListPacket::encode, EnemyListPacket::decode,
                EnemyListPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, CrouchPacket.class,
                CrouchPacket::encode, CrouchPacket::decode,
                CrouchPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ScoreboardPacket.class,
                ScoreboardPacket::encode, ScoreboardPacket::decode,
                ScoreboardPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, SpectateSwitchPacket.class,
                SpectateSwitchPacket::encode, SpectateSwitchPacket::decode,
                SpectateSwitchPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, SpikeHoldPacket.class,
                SpikeHoldPacket::encode, SpikeHoldPacket::decode,
                SpikeHoldPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, OrbHoldPacket.class,
                OrbHoldPacket::encode, OrbHoldPacket::decode,
                OrbHoldPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, UltSyncPacket.class,
                UltSyncPacket::encode, UltSyncPacket::decode,
                UltSyncPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, MatchResultPacket.class,
                MatchResultPacket::encode, MatchResultPacket::decode,
                MatchResultPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    // ---------------------------------------------------------- 客户端 → 服务端

    /** 请求使用第 index 个技能（0~2）。 */
    public record UseAbilityPacket(int index) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(index);
        }

        public static UseAbilityPacket decode(FriendlyByteBuf buf) {
            return new UseAbilityPacket(buf.readVarInt());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    useAbility(player, index);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 告知客户端自己是攻方还是守方。 */
    public record SidePacket(boolean attacker) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(attacker);
        }

        public static SidePacket decode(FriendlyByteBuf buf) {
            return new SidePacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setClientAttacker(attacker));
            context.setPacketHandled(true);
        }
    }

    /**
     * 同步敌人列表（UUID + 名字双保险）。
     *
     * <p>只用 UUID 在两个客户端版本不一致时可能对不上，
     * 因此同时传输玩家名，客户端任一匹配即可判定为敌人。
     */
    public record EnemyListPacket(java.util.List<UUID> enemies,
                                  java.util.List<String> enemyNames) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(enemies.size());
            for (UUID id : enemies) {
                buf.writeUUID(id);
            }
            buf.writeVarInt(enemyNames.size());
            for (String s : enemyNames) {
                buf.writeUtf(s);
            }
        }

        public static EnemyListPacket decode(FriendlyByteBuf buf) {
            int n = buf.readVarInt();
            java.util.List<UUID> ids = new java.util.ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                ids.add(buf.readUUID());
            }
            int m = buf.readVarInt();
            java.util.List<String> names = new java.util.ArrayList<>(m);
            for (int i = 0; i < m; i++) {
                names.add(buf.readUtf());
            }
            return new EnemyListPacket(ids, names);
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setEnemies(enemies, enemyNames));
            context.setPacketHandled(true);
        }
    }

    /** 强制下蹲（吸取 / 下包 / 拆包期间）。 */
    public record CrouchPacket(boolean force) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(force);
        }

        public static CrouchPacket decode(FriendlyByteBuf buf) {
            return new CrouchPacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setForceCrouch(force));
            context.setPacketHandled(true);
        }
    }

    /** Tab 记分板的一行玩家数据。 */
    public record BoardPlayer(String name, int kills, int deaths,
                              int ultPoints, int ultMax, boolean alive,
                              int credits, String agent, int damage) {

        void encode(FriendlyByteBuf buf) {
            buf.writeUtf(name);
            buf.writeVarInt(kills);
            buf.writeVarInt(deaths);
            buf.writeVarInt(ultPoints);
            buf.writeVarInt(ultMax);
            buf.writeBoolean(alive);
            buf.writeVarInt(credits);
            buf.writeUtf(agent == null ? "" : agent);
            buf.writeVarInt(damage);
        }

        static BoardPlayer decode(FriendlyByteBuf buf) {
            return new BoardPlayer(buf.readUtf(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readBoolean(),
                    buf.readVarInt(), buf.readUtf(), buf.readVarInt());
        }
    }

    /** Tab 记分板数据。 */
    public record ScoreboardPacket(
            int atkScore, int defScore, int round, int roundsToWin,
            String phase, int atkAlive, int defAlive,
            java.util.List<BoardPlayer> atkPlayers,
            java.util.List<BoardPlayer> defPlayers) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(atkScore);
            buf.writeVarInt(defScore);
            buf.writeVarInt(round);
            buf.writeVarInt(roundsToWin);
            buf.writeUtf(phase);
            buf.writeVarInt(atkAlive);
            buf.writeVarInt(defAlive);
            buf.writeVarInt(atkPlayers.size());
            for (BoardPlayer p : atkPlayers) {
                p.encode(buf);
            }
            buf.writeVarInt(defPlayers.size());
            for (BoardPlayer p : defPlayers) {
                p.encode(buf);
            }
        }

        public static ScoreboardPacket decode(FriendlyByteBuf buf) {
            int a = buf.readVarInt();
            int d = buf.readVarInt();
            int r = buf.readVarInt();
            int win = buf.readVarInt();
            String ph = buf.readUtf();
            int aa = buf.readVarInt();
            int da = buf.readVarInt();
            int na = buf.readVarInt();
            java.util.List<BoardPlayer> al = new java.util.ArrayList<>(na);
            for (int i = 0; i < na; i++) {
                al.add(BoardPlayer.decode(buf));
            }
            int nd = buf.readVarInt();
            java.util.List<BoardPlayer> dl = new java.util.ArrayList<>(nd);
            for (int i = 0; i < nd; i++) {
                dl.add(BoardPlayer.decode(buf));
            }
            return new ScoreboardPacket(a, d, r, win, ph, aa, da, al, dl);
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setScoreboard(this));
            context.setPacketHandled(true);
        }
    }

    /** 切换观战队友（dir=+1 下一个，-1 上一个）。 */
    public record SpectateSwitchPacket(int dir) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeByte(dir);
        }

        public static SpectateSwitchPacket decode(FriendlyByteBuf buf) {
            return new SpectateSwitchPacket(buf.readByte());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                ValorantMap map = findMap(player);
                if (map != null) {
                    map.switchSpectate(player, dir >= 0 ? 1 : -1);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 长按交互键（4）的状态：用于下包 / 拆包。 */
    public record SpikeHoldPacket(boolean holding) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(holding);
        }

        public static SpikeHoldPacket decode(FriendlyByteBuf buf) {
            return new SpikeHoldPacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    handleSpikeHold(player, holding);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 按住 F 吸取能量球的状态。 */
    public record OrbHoldPacket(boolean holding) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(holding);
        }

        public static OrbHoldPacket decode(FriendlyByteBuf buf) {
            return new OrbHoldPacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    ValorantMap map = findMap(player);
                    if (map != null) {
                        map.setOrbHolding(player.getUUID(), holding);
                    }
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 请求打开商店（只有购买阶段有效）。 */
    public record OpenShopPacket() {

        public void encode(FriendlyByteBuf buf) {
        }

        public static OpenShopPacket decode(FriendlyByteBuf buf) {
            return new OpenShopPacket();
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    openShopIfAllowed(player);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 客户端上报跳跃键是否按住（Jett 缓降）。 */
    public record DriftPacket(boolean holding) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(holding);
        }

        public static DriftPacket decode(FriendlyByteBuf buf) {
            return new DriftPacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    ValorantMap.setDriftHeld(player.getUUID(), holding);
                }
            });
            context.setPacketHandled(true);
        }
    }

    /** 选择英雄。 */
    public record SetAgentPacket(String agent) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(agent);
        }

        public static SetAgentPacket decode(FriendlyByteBuf buf) {
            return new SetAgentPacket(buf.readUtf());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) {
                    return;
                }
                try {
                    if (!com.phasetranscrystal.fpsmatch.core.FPSMCore.initialized()) {
                        return;
                    }
                    for (ValorantMap map : com.phasetranscrystal.fpsmatch.core.FPSMCore.getInstance()
                            .getMapByClass(ValorantMap.class)) {
                        if (map.checkGameHasPlayer(player)) {
                            String msg = map.setAgent(player, agent);
                            if (msg != null && !msg.isEmpty()) {
                                player.displayClientMessage(
                                        net.minecraft.network.chat.Component.literal(msg), true);
                            }
                            return;
                        }
                    }
                } catch (Throwable t) {
                    ValoMode.LOG.debug("[ValoNetwork] set agent failed", t);
                }
            });
            context.setPacketHandled(true);
        }
    }

    // ---------------------------------------------------------- 服务端 → 客户端

    /** 同步护甲值、护甲类型、当前英雄和比赛状态。 */
    public record ArmorSyncPacket(int armor, int tier, String agent) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(armor);
            buf.writeVarInt(tier);
            buf.writeUtf(agent == null ? "" : agent);
        }

        public static ArmorSyncPacket decode(FriendlyByteBuf buf) {
            return new ArmorSyncPacket(buf.readVarInt(), buf.readVarInt(), buf.readUtf());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setClientArmor(armor, tier, agent));
            context.setPacketHandled(true);
        }
    }

    /** 同步大招点数。 */
    public record UltSyncPacket(int points, int max) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeVarInt(points);
            buf.writeVarInt(max);
        }

        public static UltSyncPacket decode(FriendlyByteBuf buf) {
            return new UltSyncPacket(buf.readVarInt(), buf.readVarInt());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setClientUlt(points, max));
            context.setPacketHandled(true);
        }
    }

    /** 是否处于比赛（决定是否接管 HUD）。 */
    public record MatchStatePacket(boolean inMatch) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeBoolean(inMatch);
        }

        public static MatchStatePacket decode(FriendlyByteBuf buf) {
            return new MatchStatePacket(buf.readBoolean());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> ValoHud.setInMatch(inMatch));
            context.setPacketHandled(true);
        }
    }

    /** 比赛结束画面：胜方、比分、是否平局。 */
    public record MatchResultPacket(String winner, int atkScore, int defScore) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(winner);
            buf.writeVarInt(atkScore);
            buf.writeVarInt(defScore);
        }

        public static MatchResultPacket decode(FriendlyByteBuf buf) {
            return new MatchResultPacket(buf.readUtf(), buf.readVarInt(), buf.readVarInt());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                var mc = net.minecraft.client.Minecraft.getInstance();
                mc.setScreen(new ValoVictoryScreen(winner, atkScore, defScore));
            });
            context.setPacketHandled(true);
        }
    }

    /** 通知所有参赛玩家比赛已结束。 */
    public static void sendMatchResult(java.util.List<ServerPlayer> players,
                                       String winner, int atk, int def) {
        for (ServerPlayer p : players) {
            try {
                CHANNEL.sendTo(new MatchResultPacket(winner, atk, def), p.connection.connection,
                        NetworkDirection.PLAY_TO_CLIENT);
            } catch (Throwable t) {
                ValoMode.LOG.debug("[ValoNetwork] sendMatchResult failed", t);
            }
        }
    }

    /** 让客户端弹出英雄选择界面。 */
    public record OpenAgentScreenPacket(String currentAgent) {

        public void encode(FriendlyByteBuf buf) {
            buf.writeUtf(currentAgent == null ? "" : currentAgent);
        }

        public static OpenAgentScreenPacket decode(FriendlyByteBuf buf) {
            return new OpenAgentScreenPacket(buf.readUtf());
        }

        public void handle(java.util.function.Supplier<net.minecraftforge.network.NetworkEvent.Context> ctx) {
            var context = ctx.get();
            context.enqueueWork(() -> {
                var mc = net.minecraft.client.Minecraft.getInstance();
                mc.setScreen(new ValoAgentScreen(
                        currentAgent == null || currentAgent.isEmpty() ? "jett" : currentAgent));
            });
            context.setPacketHandled(true);
        }
    }

    // ------------------------------------------------------------- 工具方法

    public static void syncTo(ServerPlayer player, int armor, int tier, String agent, boolean inMatch) {
        try {
            CHANNEL.sendTo(new ArmorSyncPacket(armor, tier, agent), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
            CHANNEL.sendTo(new MatchStatePacket(inMatch), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] syncTo failed", t);
        }
    }

    /** 同步自己的阵营到客户端。 */
    public static void sendSide(ServerPlayer player, boolean attacker) {
        try {
            CHANNEL.sendTo(new SidePacket(attacker), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] sendSide failed", t);
        }
    }

    /** 同步 Tab 记分板。 */
    public static void sendScoreboard(ServerPlayer player, ScoreboardPacket packet) {
        try {
            CHANNEL.sendTo(packet, player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] sendScoreboard failed", t);
        }
    }

    /** 同步敌人列表到客户端。 */
    public static void sendEnemyList(ServerPlayer player,
                                     java.util.List<UUID> enemies,
                                     java.util.List<String> names) {
        try {
            CHANNEL.sendTo(new EnemyListPacket(enemies, names), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] sendEnemyList failed", t);
        }
    }

    /** 告知客户端强制下蹲。 */
    public static void sendCrouch(ServerPlayer player, boolean force) {
        try {
            CHANNEL.sendTo(new CrouchPacket(force), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] sendCrouch failed", t);
        }
    }

    /** 同步大招点数到客户端。 */
    public static void sendUlt(ServerPlayer player, int points, int max) {
        try {
            CHANNEL.sendTo(new UltSyncPacket(points, max), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] sendUlt failed", t);
        }
    }

    /** 通知客户端弹出选角界面。 */
    public static void openAgentScreen(ServerPlayer player, String currentAgent) {
        try {
            CHANNEL.sendTo(new OpenAgentScreenPacket(currentAgent), player.connection.connection,
                    NetworkDirection.PLAY_TO_CLIENT);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] openAgentScreen failed", t);
        }
    }

    private static void useAbility(ServerPlayer player, int index) {
        try {
            // 大招（第 4 格）走独立通道
            if (index == ValoLoadout.ULT_INDEX) {
                useUlt(player);
                return;
            }
            if (index < 0 || index >= ValoLoadout.ABILITY_COUNT) {
                return;
            }
            // 购买阶段只允许位移技能
            ValorantMap map = findMap(player);
            if (map != null && map.phase() == ValorantMap.Phase.BUY) {
                String path = ValoLoadout.abilityPath(map.agentOf(player.getUUID()), index);
                if (!ValoLoadout.isMovementAbility(path)) {
                    return;
                }
            }
            int slot = ValoLoadout.SLOT_ABILITY_1 + index;
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) {
                return;
            }
            var inv = player.getInventory();
            int previous = inv.selected;
            inv.selected = slot;
            try {
                var result = stack.use(player.serverLevel(), player, InteractionHand.MAIN_HAND);
                if (result.getResult().consumesAction()) {
                    player.swing(InteractionHand.MAIN_HAND, true);
                }
            } finally {
                inv.selected = previous;
                player.connection.send(
                        new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(previous));
            }
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] use ability failed", t);
        }
    }

    /** 处理长按交互键。 */
    private static void handleSpikeHold(ServerPlayer player, boolean holding) {
        try {
            ValorantMap map = findMap(player);
            if (map != null) {
                map.setSpikeHolding(player.getUUID(), holding);
            }
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] handle spike hold failed", t);
        }
    }

    /** 使用大招：需满点，用完点数归零。 */
    private static void useUlt(ServerPlayer player) {
        try {
            ValorantMap map = findMap(player);
            if (map == null) {
                return;
            }
            if (!map.ultReady(player.getUUID())) {
                return;
            }
            int slot = ValoLoadout.SLOT_ABILITY_4;
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) {
                return;
            }
            var inv = player.getInventory();
            int previous = inv.selected;
            inv.selected = slot;
            try {
                stack.use(player.serverLevel(), player, InteractionHand.MAIN_HAND);
            } finally {
                inv.selected = previous;
                player.connection.send(
                        new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(previous));
            }
            // 用掉后清空点数与槽位
            map.consumeUlt(player);
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] use ult failed", t);
        }
    }

    /** 找到玩家所在的 valorant 地图。 */
    private static ValorantMap findMap(ServerPlayer player) {
        try {
            if (!com.phasetranscrystal.fpsmatch.core.FPSMCore.initialized()) {
                return null;
            }
            for (ValorantMap map : com.phasetranscrystal.fpsmatch.core.FPSMCore.getInstance()
                    .getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(player)) {
                    return map;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void openShopIfAllowed(ServerPlayer player) {
        try {
            if (!com.phasetranscrystal.fpsmatch.core.FPSMCore.initialized()) {
                return;
            }
            for (ValorantMap map : com.phasetranscrystal.fpsmatch.core.FPSMCore.getInstance()
                    .getMapByClass(ValorantMap.class)) {
                if (!map.checkGameHasPlayer(player)) {
                    continue;
                }
                if (!map.isMatchRunning() || map.phase() != ValorantMap.Phase.BUY) {
                    return;
                }
                ValoShopMenu.open(player);
                return;
            }
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoNetwork] open shop failed", t);
        }
    }
}
