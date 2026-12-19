package com.yg.valomode;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * /valo 命令集。
 *
 * 输出策略：sb.m_240600_(...) 写进执行者聊天栏 + 广播 + 服务端日志，
 * 三重保障，任何情况下都能看到结果。
 */
public final class ValoCommand {

    private ValoCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("valo")
                .requires(src -> src.hasPermission(2))

                .then(Commands.literal("map")
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                                .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                        .executes(ctx -> createMap(ctx.getSource(),
                                                                StringArgumentType.getString(ctx, "name"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p2")))))))
                        .then(Commands.literal("list").executes(ctx -> listMaps(ctx.getSource()))))

                .then(Commands.literal("spawn")
                        .then(Commands.literal("set")
                                .then(Commands.argument("team", StringArgumentType.word())
                                        .executes(ctx -> setSpawn(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "team"), true))))
                        .then(Commands.literal("add")
                                .then(Commands.argument("team", StringArgumentType.word())
                                        .executes(ctx -> setSpawn(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "team"), false))))
                        .then(Commands.literal("clear")
                                .then(Commands.argument("team", StringArgumentType.word())
                                        .executes(ctx -> clearSpawn(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "team")))))
                        .then(Commands.literal("info").executes(ctx -> spawnInfo(ctx.getSource()))))

                // 包点区域：攻方必须在这些区域内安放 Spike
                .then(Commands.literal("bombsite")
                        .then(Commands.literal("add")
                                .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                        .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                .executes(ctx -> addBombsite(ctx.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p2"))))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                                .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                        .executes(ctx -> setBombsite(ctx.getSource(),
                                                                IntegerArgumentType.getInteger(ctx, "index"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p2")))))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .executes(ctx -> removeBombsite(ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "index")))))
                        .then(Commands.literal("expand")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("y1", IntegerArgumentType.integer())
                                                .then(Commands.argument("y2", IntegerArgumentType.integer())
                                                        .executes(ctx -> expandBombsite(ctx.getSource(),
                                                                IntegerArgumentType.getInteger(ctx, "index"),
                                                                IntegerArgumentType.getInteger(ctx, "y1"),
                                                                IntegerArgumentType.getInteger(ctx, "y2")))))))
                        .then(Commands.literal("here")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .executes(ctx -> hereBombsite(ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "index")))))
                        .then(Commands.literal("clear").executes(ctx -> clearBombsite(ctx.getSource())))
                        .then(Commands.literal("info").executes(ctx -> bombsiteInfo(ctx.getSource()))))

                .then(Commands.literal("spike")
                        .then(Commands.literal("give").executes(ctx -> giveSpike(ctx.getSource())))
                        .then(Commands.literal("info").executes(ctx -> withMap(ctx.getSource(), map ->
                                succeed(ctx.getSource(), "spike=" + map.spikeState()
                                        + " pos=" + (map.spikePos() == null ? "-" : map.spikePos().toShortString()))))))

                // 屏障区域：手工框定两个对角坐标
                .then(Commands.literal("barrier")
                        .then(Commands.literal("add")
                                .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                        .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                .executes(ctx -> addBarrier(ctx.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p2"))))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                                .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                        .executes(ctx -> setBarrier(ctx.getSource(),
                                                                IntegerArgumentType.getInteger(ctx, "index"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                                BlockPosArgument.getLoadedBlockPos(ctx, "p2")))))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .executes(ctx -> removeBarrier(ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "index")))))
                        .then(Commands.literal("clear").executes(ctx -> clearBarrier(ctx.getSource())))
                        .then(Commands.literal("purge").executes(ctx -> purgeBarrier(ctx.getSource())))
                        .then(Commands.literal("purgeglass").executes(ctx -> purgeGlass(ctx.getSource())))
                        .then(Commands.literal("force")
                                .then(Commands.argument("value", StringArgumentType.word())
                                        .executes(ctx -> setBarrierForce(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "value")))))
                        .then(Commands.literal("purgeat")
                                .then(Commands.argument("p1", BlockPosArgument.blockPos())
                                        .then(Commands.argument("p2", BlockPosArgument.blockPos())
                                                .executes(ctx -> purgeBarrierAt(ctx.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p1"),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "p2"))))))
                        .then(Commands.literal("info").executes(ctx -> barrierInfo(ctx.getSource()))))

                // 终极能量球刷新点：每回合在这些点生成
                .then(Commands.literal("orb")
                        .then(Commands.literal("add")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> addOrbSpawn(ctx.getSource(),
                                                BlockPosArgument.getLoadedBlockPos(ctx, "pos")))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                                .executes(ctx -> setOrbSpawn(ctx.getSource(),
                                                        IntegerArgumentType.getInteger(ctx, "index"),
                                                        BlockPosArgument.getLoadedBlockPos(ctx, "pos"))))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("index", IntegerArgumentType.integer(1))
                                        .executes(ctx -> removeOrbSpawn(ctx.getSource(),
                                                IntegerArgumentType.getInteger(ctx, "index")))))
                        .then(Commands.literal("clear").executes(ctx -> clearOrbSpawn(ctx.getSource())))
                        .then(Commands.literal("list").executes(ctx -> listOrbSpawn(ctx.getSource())))
                        .then(Commands.literal("spawn").executes(ctx -> withMap(ctx.getSource(), map ->
                                succeed(ctx.getSource(), map.debugRespawnOrbs())))))

                // 英雄选择：决定 1~4 格技能
                .then(Commands.literal("agent")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .executes(ctx -> setAgent(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "name"))))
                        .then(Commands.literal("list").executes(ctx ->
                                succeed(ctx.getSource(), "agents: " + ValoLoadout.agentList()))))

                // 商店：GUI 打开，list 查看文字版
                .then(Commands.literal("shop")
                        .executes(ctx -> openShop(ctx.getSource()))
                        .then(Commands.literal("list").executes(ctx -> showShop(ctx.getSource()))))
                .then(Commands.literal("buy")
                        .then(Commands.argument("item", StringArgumentType.word())
                                .executes(ctx -> doBuy(ctx.getSource(),
                                        StringArgumentType.getString(ctx, "item")))))

                .then(Commands.literal("start").executes(ctx -> {
                    try {
                        var src = ctx.getSource();
                        // 先把在线玩家拉进对局，否则分队与播报都是空转
                        Integer joined = withMapResult(src, m -> m.ensureAllPlayersJoined());
                        withMap(src, ValorantMap::startGame);
                        return succeed(src, "比赛已开始（新加入 " 
                                + (joined == null ? 0 : joined) + " 人）");
                    } catch (Throwable t) {
                        ValoMode.LOG.error("[Valo] start failed", t);
                        return fail(ctx.getSource(), "start failed: " + t);
                    }
                }))

                // 热重载：改 config/valomode.json 后执行，立即生效
                .then(Commands.literal("reload").executes(ctx -> {
                    try {
                        ValoConfig.load();
                        ValoConfig.apply();
                        return succeed(ctx.getSource(), "config reloaded: rounds="
                                + ValoConfig.roundsToWin + " buy=" + ValoConfig.buySeconds + "s live="
                                + ValoConfig.liveSeconds + "s spike=" + ValoConfig.spikeSeconds + "s");
                    } catch (Throwable t) {
                        return fail(ctx.getSource(), "reload failed: " + t);
                    }
                }))
                .then(Commands.literal("stop").executes(ctx -> withMap(ctx.getSource(), ValorantMap::resetGame)))
                .then(Commands.literal("round").executes(ctx -> withMap(ctx.getSource(), ValorantMap::beginRound)))
                .then(Commands.literal("lobby")
                        .executes(ctx -> {
                            var sp = ctx.getSource().getPlayerOrException();
                            boolean ok = withMapResult(ctx.getSource(),
                                    m -> m.teleportToLobby(sp) ? 1 : 0) > 0;
                            return ok ? succeed(ctx.getSource(), "已传送到大厅")
                                    : fail(ctx.getSource(),
                                            "尚未设置大厅，先用 /valo lobby set");
                        })
                        .then(Commands.literal("set").executes(ctx -> {
                            var sp = ctx.getSource().getPlayerOrException();
                            var pos = sp.blockPosition().immutable();
                            withMapResult(ctx.getSource(), m -> {
                                m.setLobbyOrigin(pos);
                                return 0;
                            });
                            return succeed(ctx.getSource(),
                                    "大厅原点已设为 " + pos.toShortString()
                                            + "（比赛结束后会送回此处）");
                        })))

                .then(Commands.literal("debug")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("live").executes(ctx -> withMap(ctx.getSource(), map -> {
                            if (map.debugSkipBuy()) {
                                succeed(ctx.getSource(), "skip buy -> LIVE");
                            } else {
                                fail(ctx.getSource(), "not in BUY phase");
                            }
                        })))
                        .then(Commands.literal("kill")
                                .then(Commands.argument("side", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String side = StringArgumentType.getString(ctx, "side");
                                            int n = withMapResult(ctx.getSource(),
                                                    m -> m.debugKillTeam(side));
                                            if (n < 0) {
                                                return fail(ctx.getSource(), "bad side: " + side);
                                            }
                                            return succeed(ctx.getSource(),
                                                    "killed " + n + " player(s) of " + side);
                                        })))
                        .then(Commands.literal("win")
                                .then(Commands.argument("side", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String side = StringArgumentType.getString(ctx, "side");
                                            boolean ok = withMapResult(ctx.getSource(),
                                                    m -> m.debugWinRound(side));
                                            return ok ? succeed(ctx.getSource(), side + " win round")
                                                      : fail(ctx.getSource(), "bad side: " + side);
                                        })))
                        .then(Commands.literal("score")
                                .then(Commands.argument("atk", IntegerArgumentType.integer(0, 30))
                                        .then(Commands.argument("def", IntegerArgumentType.integer(0, 30))
                                                .executes(ctx -> {
                                                    int a = IntegerArgumentType.getInteger(ctx, "atk");
                                                    int d = IntegerArgumentType.getInteger(ctx, "def");
                                                    withMap(ctx.getSource(), m -> m.debugSetScore(a, d));
                                                    return succeed(ctx.getSource(),
                                                            "score set " + a + ":" + d);
                                                }))))
                        .then(Commands.literal("plant").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayer();
                            if (p == null) {
                                return fail(ctx.getSource(), "player only");
                            }
                            String r = withMapResult(ctx.getSource(), m -> m.debugPlantNow(p));
                            return r.startsWith("planted") ? succeed(ctx.getSource(), r)
                                    : fail(ctx.getSource(), r);
                        }))
                        .then(Commands.literal("defuse").executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayer();
                            if (p == null) {
                                return fail(ctx.getSource(), "player only");
                            }
                            String r = withMapResult(ctx.getSource(), m -> m.debugDefuseNow(p));
                            return r.equals("defused") ? succeed(ctx.getSource(), r)
                                    : fail(ctx.getSource(), r);
                        }))
                        .then(Commands.literal("revive").executes(ctx -> {
                            int n = withMapResult(ctx.getSource(), ValorantMap::debugReviveAll);
                            return succeed(ctx.getSource(), "revived " + n);
                        }))
                        .then(Commands.literal("orb").executes(ctx -> {
                            String r = withMapResult(ctx.getSource(),
                                    ValorantMap::debugRespawnOrbs);
                            return succeed(ctx.getSource(), r);
                        }))
                        .then(Commands.literal("guns").executes(ctx -> {
                            String r = withMapResult(ctx.getSource(),
                                    ValorantMap::debugGunTable);
                            return succeed(ctx.getSource(), r);
                        }))
                        .then(Commands.literal("ult")
                                .then(Commands.argument("points", IntegerArgumentType.integer(0, 20))
                                        .executes(ctx -> {
                                            ServerPlayer p = ctx.getSource().getPlayer();
                                            if (p == null) {
                                                return fail(ctx.getSource(), "player only");
                                            }
                                            int pts = IntegerArgumentType.getInteger(ctx, "points");
                                            String r = withMapResult(ctx.getSource(),
                                                    m -> m.debugSetUlt(p, pts));
                                            return succeed(ctx.getSource(), r);
                                        })))
                        .then(Commands.literal("credits")
                                .then(Commands.argument("side", StringArgumentType.word())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(0, 90000))
                                                .executes(ctx -> {
                                                    String side = StringArgumentType.getString(ctx, "side");
                                                    int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                                    int n = withMapResult(ctx.getSource(),
                                                            m -> m.debugGiveCredits(side, amt));
                                                    if (n < 0) {
                                                        return fail(ctx.getSource(), "bad side: " + side);
                                                    }
                                                    return succeed(ctx.getSource(),
                                                            "gave " + amt + " to " + n + " player(s)");
                                                })))))

                .then(Commands.literal("info").executes(ctx -> withMap(ctx.getSource(), map ->
                        succeed(ctx.getSource(), "map=" + map.getMapName()
                                + " round=" + map.roundNumber()
                                + " phase=" + map.phase()
                                + " score " + map.attackers().map(t -> t.getScores()).orElse(0)
                                + ":" + map.defenders().map(t -> t.getScores()).orElse(0)))))

                .then(Commands.literal("credits")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 90000))
                                        .executes(ctx -> {
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                            int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                            return withMap(ctx.getSource(),
                                                    map -> map.setCredits(target.getUUID(), amount));
                                        }))))

                .then(Commands.literal("team")
                        .then(Commands.literal("join")
                                .then(Commands.argument("team", StringArgumentType.word())
                                        .executes(ctx -> joinTeam(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "team"))))));

        dispatcher.register(root);
    }

    // ------------------------------------------------------------------ map

    private static int createMap(CommandSourceStack src, String name, BlockPos p1, BlockPos p2) {
        try {
            ServerLevel level = (ServerLevel) src.getLevel();
            if (!FPSMCore.initialized()) {
                return fail(src, "FPSMatch not initialized");
            }
            if (FPSMCore.getInstance().getMapByName(name).isPresent()) {
                return fail(src, "map '" + name + "' already exists");
            }
            ValorantMap map = new ValorantMap(level, name, new AreaData(p1, p2));
            FPSMCore.getInstance().registerMap(ValorantMap.GAME_TYPE, map);
            ValoMode.remember(map);
            return succeed(src, "created map '" + name + "' " + p1.toShortString()
                    + " -> " + p2.toShortString());
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] map create failed", t);
            return fail(src, "map create failed: " + t);
        }
    }

    private static int listMaps(CommandSourceStack src) {
        try {
            if (!FPSMCore.initialized()) {
                return fail(src, "FPSMatch not initialized");
            }
            List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
            if (maps.isEmpty()) {
                return fail(src, "no map yet: /valo map create <name> <x1> <y1> <z1> <x2> <y2> <z2>");
            }
            StringBuilder sb = new StringBuilder("maps: ");
            for (ValorantMap m : maps) {
                sb.append(m.getMapName()).append(" ");
            }
            return succeed(src, sb.toString().trim());
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] map list failed", t);
            return fail(src, "map list failed: " + t);
        }
    }

    // ---------------------------------------------------------------- spawn

    private static int setSpawn(final CommandSourceStack src, String team, boolean replace) {
        try {
            final ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            return withMap(src, map -> {
                if (!map.getMapTeams().checkTeam(team)) {
                    fail(src, "no team '" + team + "', available: " + map.getMapTeams().getTeamsName());
                    return;
                }
                if (replace) {
                    map.getMapTeams().resetSpawnPoints(team);
                }
                map.getMapTeams().defineSpawnPoint(team,
                        new SpawnPointData(p.serverLevel().dimension(),
                                p.blockPosition(), p.getYRot(), p.getXRot()));
                ValoMode.remember(map);
                succeed(src, (replace ? "set " : "added ") + team + " spawn at "
                        + p.blockPosition().toShortString());
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] spawn set failed", t);
            return fail(src, "spawn set failed: " + t);
        }
    }

    private static int clearSpawn(CommandSourceStack src, String team) {
        try {
            return withMap(src, map -> {
                map.getMapTeams().resetSpawnPoints(team);
                ValoMode.remember(map);
                succeed(src, "cleared spawns for " + team);
            });
        } catch (Throwable t) {
            return fail(src, "spawn clear failed: " + t);
        }
    }

    private static int spawnInfo(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                StringBuilder sb = new StringBuilder("spawns: ");
                map.getMapTeams().getAllSpawnPoints().forEach((team, list) ->
                        sb.append(team).append("=").append(list.size()).append(" "));
                succeed(src, sb.toString().trim());
            });
        } catch (Throwable t) {
            return fail(src, "spawn info failed: " + t);
        }
    }

    // ----------------------------------------------------------------- team

    private static int joinTeam(final CommandSourceStack src, final String team) {
        try {
            final ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            return withMap(src, map -> {
                if (!map.getMapTeams().checkTeam(team)) {
                    fail(src, "no team '" + team + "', available: " + map.getMapTeams().getTeamsName());
                    return;
                }
                map.getMapTeams().joinTeam(team, p);
                succeed(src, p.getName().getString() + " joined " + team);
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] team join failed", t);
            return fail(src, "team join failed: " + t);
        }
    }

    // -------------------------------------------------------------- barrier

    private static int addBarrier(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return withMap(src, map -> {
                map.addBarrierArea(new AreaData(p1, p2));
                ValoMode.remember(map);
                int vol = (Math.abs(p1.getX() - p2.getX()) + 1)
                        * (Math.abs(p1.getY() - p2.getY()) + 1)
                        * (Math.abs(p1.getZ() - p2.getZ()) + 1);
                succeed(src, "barrier area added " + p1.toShortString() + " -> "
                        + p2.toShortString() + " (" + vol + " blocks)");
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier add failed", t);
            return fail(src, "barrier add failed: " + t);
        }
    }

    private static int setBarrier(CommandSourceStack src, int index, BlockPos p1, BlockPos p2) {
        try {
            return withMap(src, map -> {
                if (map.setBarrierArea(index, new AreaData(p1, p2))) {
                    ValoMode.remember(map);
                    succeed(src, "barrier #" + index + " updated to "
                            + p1.toShortString() + " -> " + p2.toShortString());
                } else {
                    fail(src, "no barrier #" + index + " (total " + map.barrierAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            return fail(src, "barrier set failed: " + t);
        }
    }

    private static int removeBarrier(CommandSourceStack src, int index) {
        try {
            return withMap(src, map -> {
                if (map.removeBarrierArea(index)) {
                    ValoMode.remember(map);
                    succeed(src, "barrier #" + index + " removed, remaining " + map.barrierAreas().size());
                } else {
                    fail(src, "no barrier #" + index + " (total " + map.barrierAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            return fail(src, "barrier remove failed: " + t);
        }
    }

    /** 清除所有已登记屏障区域里的残留隐形屏障方块。 */
    private static int purgeBarrier(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                int n = map.purgeAllBarrierBlocks();
                ValoMode.remember(map);
                succeed(src, "purged " + n + " barrier block(s) in "
                        + map.barrierAreas().size() + " area(s)");
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purge failed", t);
            return fail(src, "barrier purge failed: " + t);
        }
    }

    /** 切换屏障是否强制替换非空气方块。 */
    private static int setBarrierForce(CommandSourceStack src, String value) {
        try {
            boolean on = value.equalsIgnoreCase("on") || value.equalsIgnoreCase("true")
                    || value.equals("1");
            return withMap(src, map -> {
                map.setBarrierForceReplace(on);
                succeed(src, "barrier force replace = " + on
                        + (on ? " (警告：会替换区域内的门/活板门等方块)" : " (只替换空气，安全)"));
            });
        } catch (Throwable t) {
            return fail(src, "barrier force failed: " + t);
        }
    }

    /** 清除所有已登记屏障区域里的玻璃类屏障。 */
    private static int purgeGlass(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                int n = map.purgeAllGlassBlocks();
                ValoMode.remember(map);
                succeed(src, "purged " + n + " glass block(s) in "
                        + map.barrierAreas().size() + " area(s)");
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purgeglass failed", t);
            return fail(src, "barrier purgeglass failed: " + t);
        }
    }

    /** 清除指定坐标范围内的残留隐形屏障方块。 */
    private static int purgeBarrierAt(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return withMap(src, map -> {
                int n = map.purgeBarrierBlocks(new AreaData(p1, p2));
                ValoMode.remember(map);
                succeed(src, "purged " + n + " barrier block(s) in "
                        + p1.toShortString() + " -> " + p2.toShortString());
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purgeat failed", t);
            return fail(src, "barrier purgeat failed: " + t);
        }
    }

    private static int clearBarrier(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                map.clearBarrierAreas();
                ValoMode.remember(map);
                succeed(src, "all barrier areas cleared");
            });
        } catch (Throwable t) {
            return fail(src, "barrier clear failed: " + t);
        }
    }

    private static int barrierInfo(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                var areas = map.barrierAreas();
                if (areas.isEmpty()) {
                    succeed(src, "no barrier area; use /valo barrier add <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                StringBuilder sb = new StringBuilder("barrier areas: ");
                int i = 1;
                for (AreaData a : areas) {
                    sb.append("#").append(i++).append(" ")
                            .append(a.pos1().toShortString()).append("->")
                            .append(a.pos2().toShortString()).append("  ");
                }
                succeed(src, sb.toString().trim());
            });
        } catch (Throwable t) {
            return fail(src, "barrier info failed: " + t);
        }
    }

    // ------------------------------------------------------------- ult orb

    private static int addOrbSpawn(CommandSourceStack src, BlockPos pos) {
        try {
            return withMap(src, map -> {
                int n = map.addOrbSpawn(pos);
                ValoMode.remember(map);
                succeed(src, "orb spawn #" + n + " at " + pos.toShortString()
                        + "; total " + map.orbSpawns().size());
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb add failed", t);
            return fail(src, "orb add failed: " + t);
        }
    }

    private static int setOrbSpawn(CommandSourceStack src, int index, BlockPos pos) {
        try {
            return withMap(src, map -> {
                if (map.setOrbSpawn(index, pos)) {
                    ValoMode.remember(map);
                    succeed(src, "orb spawn #" + index + " moved to " + pos.toShortString());
                } else {
                    fail(src, "no orb spawn #" + index + " (total " + map.orbSpawns().size() + ")");
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb set failed", t);
            return fail(src, "orb set failed: " + t);
        }
    }

    private static int removeOrbSpawn(CommandSourceStack src, int index) {
        try {
            return withMap(src, map -> {
                if (map.removeOrbSpawn(index)) {
                    ValoMode.remember(map);
                    succeed(src, "orb spawn #" + index + " removed; remaining "
                            + map.orbSpawns().size());
                } else {
                    fail(src, "no orb spawn #" + index + " (total " + map.orbSpawns().size() + ")");
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb remove failed", t);
            return fail(src, "orb remove failed: " + t);
        }
    }

    private static int clearOrbSpawn(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                map.clearOrbSpawns();
                ValoMode.remember(map);
                succeed(src, "all orb spawn points cleared");
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb clear failed", t);
            return fail(src, "orb clear failed: " + t);
        }
    }

    private static int listOrbSpawn(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                var list = map.orbSpawns();
                if (list.isEmpty()) {
                    succeed(src, "no orb spawn point; use /valo orb add <x> <y> <z>");
                } else {
                    StringBuilder sb = new StringBuilder("orb spawn points: ");
                    for (int i = 0; i < list.size(); i++) {
                        sb.append("#").append(i + 1).append(" ")
                                .append(list.get(i).toShortString()).append("  ");
                    }
                    succeed(src, sb.toString().trim());
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb list failed", t);
            return fail(src, "orb list failed: " + t);
        }
    }

    // ------------------------------------------------------------- bombsite

    private static int addBombsite(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return withMap(src, map -> {
                map.addBombArea(new AreaData(p1, p2));
                ValoMode.remember(map);
                int vol = (Math.abs(p1.getX() - p2.getX()) + 1)
                        * (Math.abs(p1.getY() - p2.getY()) + 1)
                        * (Math.abs(p1.getZ() - p2.getZ()) + 1);
                succeed(src, "bombsite added " + p1.toShortString() + " -> "
                        + p2.toShortString() + " (" + vol + " blocks); total "
                        + map.bombAreas().size());
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite add failed", t);
            return fail(src, "bombsite add failed: " + t);
        }
    }

    private static int setBombsite(CommandSourceStack src, int index, BlockPos p1, BlockPos p2) {
        try {
            return withMap(src, map -> {
                if (map.setBombArea(index, new AreaData(p1, p2))) {
                    ValoMode.remember(map);
                    succeed(src, "bombsite #" + index + " updated to "
                            + p1.toShortString() + " -> " + p2.toShortString());
                } else {
                    fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite set failed", t);
            return fail(src, "bombsite set failed: " + t);
        }
    }

    private static int removeBombsite(CommandSourceStack src, int index) {
        try {
            return withMap(src, map -> {
                if (map.removeBombArea(index)) {
                    ValoMode.remember(map);
                    succeed(src, "bombsite #" + index + " removed, remaining " + map.bombAreas().size());
                } else {
                    fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite remove failed", t);
            return fail(src, "bombsite remove failed: " + t);
        }
    }

    private static int expandBombsite(CommandSourceStack src, int index, int y1, int y2) {
        try {
            return withMap(src, map -> {
                if (map.expandBombArea(index, y1, y2)) {
                    ValoMode.remember(map);
                    succeed(src, "bombsite #" + index + " height -> y " + Math.min(y1, y2)
                            + ".." + Math.max(y1, y2));
                } else {
                    fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            return fail(src, "bombsite expand failed: " + t);
        }
    }

    /** 用玩家当前脚部高度把包点撑到 4 格高。 */
    private static int hereBombsite(CommandSourceStack src, int index) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            int y1 = p.blockPosition().getY() - 1;
            int y2 = y1 + 4;
            return withMap(src, map -> {
                if (map.expandBombArea(index, y1, y2)) {
                    ValoMode.remember(map);
                    succeed(src, "bombsite #" + index + " height -> y " + y1 + ".." + y2
                            + " (based on your position)");
                } else {
                    fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        } catch (Throwable t) {
            return fail(src, "bombsite here failed: " + t);
        }
    }

    private static int clearBombsite(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                map.clearBombAreas();
                ValoMode.remember(map);
                succeed(src, "all bombsites cleared");
            });
        } catch (Throwable t) {
            return fail(src, "bombsite clear failed: " + t);
        }
    }

    private static int bombsiteInfo(CommandSourceStack src) {
        try {
            return withMap(src, map -> {
                var areas = map.bombAreas();
                if (areas.isEmpty()) {
                    succeed(src, "no bombsite; use /valo bombsite add <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                StringBuilder sb = new StringBuilder("bombsites: ");
                int i = 1;
                for (AreaData a : areas) {
                    sb.append("#").append(i++).append(" ")
                            .append(a.pos1().toShortString()).append("->")
                            .append(a.pos2().toShortString()).append("  ");
                }
                succeed(src, sb.toString().trim());
            });
        } catch (Throwable t) {
            return fail(src, "bombsite info failed: " + t);
        }
    }

    private static int giveSpike(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            p.getInventory().add(new ItemStack(ValoItems.SPIKE.get()));
            return succeed(src, "spike given to " + p.getName().getString());
        } catch (Throwable t) {
            return fail(src, "spike give failed: " + t);
        }
    }

    // ---------------------------------------------------------------- shop

    private static int setAgent(CommandSourceStack src, String name) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            if (!ValoLoadout.isKnownAgent(name)) {
                return fail(src, "unknown agent '" + name + "', available: " + ValoLoadout.agentList());
            }
            return withMap(src, map -> {
                String msg = map.setAgent(p, name);
                if (msg.startsWith("agent set")) {
                    succeed(src, msg);
                } else {
                    fail(src, msg);
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] agent failed", t);
            return fail(src, "agent failed: " + t);
        }
    }

    private static int openShop(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            ValoShopMenu.open(p);
            ValoMode.LOG.info("[Valo] shop opened for {}", p.getName().getString());
            return 1;
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] shop open failed", t);
            return fail(src, "shop open failed: " + t);
        }
    }

    private static int showShop(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            StringBuilder sb = new StringBuilder("shop: ");
            for (ValoShop.Entry e : ValoShop.all()) {
                sb.append(e.key()).append("=").append(e.price()).append("  ");
            }
            return withMap(src, map -> succeed(src, sb.toString().trim()
                    + " | credits=" + map.getCredits(p.getUUID())));
        } catch (Throwable t) {
            return fail(src, "shop failed: " + t);
        }
    }

    private static int doBuy(CommandSourceStack src, String key) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return fail(src, "must be run by a player");
            }
            return withMap(src, map -> {
                String msg = map.buy(p, key);
                if (msg.startsWith("bought")) {
                    succeed(src, msg + " | credits left " + map.getCredits(p.getUUID()));
                } else {
                    fail(src, msg);
                }
            });
        } catch (Throwable t) {
            ValoMode.LOG.error("[Valo] buy failed", t);
            return fail(src, "buy failed: " + t);
        }
    }

    // ---------------------------------------------------------------- utils

    private interface MapAction {
        void run(ValorantMap map);
    }

    private static int withMap(CommandSourceStack src, MapAction action) {
        if (!FPSMCore.initialized()) {
            return fail(src, "FPSMatch not initialized");
        }
        List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
        if (maps.isEmpty()) {
            return fail(src, "no valorant map - use /valo map create first");
        }
        action.run(maps.get(0));
        return 1;
    }

    /** 聊天栏（带颜色）+ 动作栏 + 服务端日志。 */
    /** 带返回值的 map 操作。 */
    private static <T> T withMapResult(CommandSourceStack src, java.util.function.Function<ValorantMap, T> fn) {
        if (!FPSMCore.initialized()) {
            return null;
        }
        List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
        if (maps.isEmpty()) {
            return null;
        }
        return fn.apply(maps.get(0));
    }

    private static int succeed(CommandSourceStack src, String msg) {
        Component c = Component.literal("[Valo] " + msg).withStyle(ChatFormatting.GREEN);
        src.sendSuccess(() -> c, false);
        ServerPlayer p = src.getPlayer();
        if (p != null) {
            p.sendSystemMessage(c);
            p.displayClientMessage(c, true);
        }
        ValoMode.LOG.info("[Valo] {}", msg);
        return 1;
    }

    private static int fail(CommandSourceStack src, String msg) {
        Component c = Component.literal("[Valo] " + msg).withStyle(ChatFormatting.RED);
        src.sendSuccess(() -> c, false);
        ServerPlayer p = src.getPlayer();
        if (p != null) {
            p.sendSystemMessage(c);
            p.displayClientMessage(c, true);
        }
        ValoMode.LOG.warn("[Valo] {}", msg);
        return 0;
    }
}
