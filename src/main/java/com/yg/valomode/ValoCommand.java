/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  com.mojang.brigadier.arguments.IntegerArgumentType
 *  com.mojang.brigadier.arguments.StringArgumentType
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  com.mojang.brigadier.context.CommandContext
 *  com.phasetranscrystal.fpsmatch.core.FPSMCore
 *  com.phasetranscrystal.fpsmatch.core.data.AreaData
 *  com.phasetranscrystal.fpsmatch.core.data.SpawnPointData
 *  com.phasetranscrystal.fpsmatch.core.map.BaseMap
 */
package com.yg.valomode;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import com.phasetranscrystal.fpsmatch.core.map.BaseMap;
import com.yg.valomode.ValoConfig;
import com.yg.valomode.ValoItems;
import com.yg.valomode.ValoLoadout;
import com.yg.valomode.ValoMode;
import com.yg.valomode.ValoShop;
import com.yg.valomode.ValoShopMenu;
import com.yg.valomode.ValorantMap;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public final class ValoCommand {
    private ValoCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder root = (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("valo").requires(src -> src.hasPermission(2))).then(((LiteralArgumentBuilder)Commands.literal("map").then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word()).then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.createMap((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"name"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2")))))))).then(Commands.literal("list").executes(ctx -> ValoCommand.listMaps((CommandSourceStack)ctx.getSource()))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spawn").then(Commands.literal("set").then(Commands.argument("team", StringArgumentType.word()).executes(ctx -> ValoCommand.setSpawn((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"team"), true))))).then(Commands.literal("add").then(Commands.argument("team", StringArgumentType.word()).executes(ctx -> ValoCommand.setSpawn((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"team"), false))))).then(Commands.literal("clear").then(Commands.argument("team", StringArgumentType.word()).executes(ctx -> ValoCommand.clearSpawn((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"team")))))).then(Commands.literal("info").executes(ctx -> ValoCommand.spawnInfo((CommandSourceStack)ctx.getSource()))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bombsite").then(Commands.literal("add").then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.addBombsite((CommandSourceStack)ctx.getSource(), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2"))))))).then(Commands.literal("set").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.setBombsite((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2")))))))).then(Commands.literal("remove").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).executes(ctx -> ValoCommand.removeBombsite((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index")))))).then(Commands.literal("expand").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).then(Commands.argument("y1", IntegerArgumentType.integer()).then(Commands.argument("y2", IntegerArgumentType.integer()).executes(ctx -> ValoCommand.expandBombsite((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index"), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"y1"), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"y2")))))))).then(Commands.literal("here").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).executes(ctx -> ValoCommand.hereBombsite((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index")))))).then(Commands.literal("clear").executes(ctx -> ValoCommand.clearBombsite((CommandSourceStack)ctx.getSource())))).then(Commands.literal("info").executes(ctx -> ValoCommand.bombsiteInfo((CommandSourceStack)ctx.getSource()))))).then(((LiteralArgumentBuilder)Commands.literal("spike").then(Commands.literal("give").executes(ctx -> ValoCommand.giveSpike((CommandSourceStack)ctx.getSource())))).then(Commands.literal("info").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), map -> ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "spike=" + map.spikeState() + " pos=" + (map.spikePos() == null ? "-" : map.spikePos().toShortString()))))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("barrier").then(Commands.literal("add").then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.addBarrier((CommandSourceStack)ctx.getSource(), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2"))))))).then(Commands.literal("set").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.setBarrier((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2")))))))).then(Commands.literal("remove").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).executes(ctx -> ValoCommand.removeBarrier((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index")))))).then(Commands.literal("clear").executes(ctx -> ValoCommand.clearBarrier((CommandSourceStack)ctx.getSource())))).then(Commands.literal("purge").executes(ctx -> ValoCommand.purgeBarrier((CommandSourceStack)ctx.getSource())))).then(Commands.literal("purgeglass").executes(ctx -> ValoCommand.purgeGlass((CommandSourceStack)ctx.getSource())))).then(Commands.literal("force").then(Commands.argument("value", StringArgumentType.word()).executes(ctx -> ValoCommand.setBarrierForce((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"value")))))).then(Commands.literal("purgeat").then(Commands.argument("p1", BlockPosArgument.blockPos()).then(Commands.argument("p2", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.purgeBarrierAt((CommandSourceStack)ctx.getSource(), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p1"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "p2"))))))).then(Commands.literal("info").executes(ctx -> ValoCommand.barrierInfo((CommandSourceStack)ctx.getSource()))))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("orb").then(Commands.literal("add").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.addOrbSpawn((CommandSourceStack)ctx.getSource(), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "pos")))))).then(Commands.literal("set").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> ValoCommand.setOrbSpawn((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index"), BlockPosArgument.getLoadedBlockPos((CommandContext<CommandSourceStack>)ctx, "pos"))))))).then(Commands.literal("remove").then(Commands.argument("index", IntegerArgumentType.integer((int)1)).executes(ctx -> ValoCommand.removeOrbSpawn((CommandSourceStack)ctx.getSource(), IntegerArgumentType.getInteger((CommandContext)ctx, (String)"index")))))).then(Commands.literal("clear").executes(ctx -> ValoCommand.clearOrbSpawn((CommandSourceStack)ctx.getSource())))).then(Commands.literal("list").executes(ctx -> ValoCommand.listOrbSpawn((CommandSourceStack)ctx.getSource())))).then(Commands.literal("spawn").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), map -> ValoCommand.succeed((CommandSourceStack)ctx.getSource(), map.debugRespawnOrbs())))))).then(((LiteralArgumentBuilder)Commands.literal("agent").then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> ValoCommand.setAgent((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"name"))))).then(Commands.literal("list").executes(ctx -> ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "agents: " + ValoLoadout.agentList()))))).then(((LiteralArgumentBuilder)Commands.literal("shop").executes(ctx -> ValoCommand.openShop((CommandSourceStack)ctx.getSource()))).then(Commands.literal("list").executes(ctx -> ValoCommand.showShop((CommandSourceStack)ctx.getSource()))))).then(Commands.literal("buy").then(Commands.argument("item", StringArgumentType.word()).executes(ctx -> ValoCommand.doBuy((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"item")))))).then(Commands.literal("start").executes(ctx -> {
            try {
                return ValoCommand.withMap((CommandSourceStack)ctx.getSource(), ValorantMap::startGame);
            }
            catch (Throwable t) {
                ValoMode.LOG.error("[Valo] start failed", t);
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "start failed: " + t);
            }
        }))).then(Commands.literal("reload").executes(ctx -> {
            try {
                ValoConfig.load();
                ValoConfig.apply();
                return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "config reloaded: rounds=" + ValoConfig.roundsToWin + " buy=" + ValoConfig.buySeconds + "s live=" + ValoConfig.liveSeconds + "s spike=" + ValoConfig.spikeSeconds + "s");
            }
            catch (Throwable t) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "reload failed: " + t);
            }
        }))).then(Commands.literal("stop").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), ValorantMap::resetGame)))).then(Commands.literal("round").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), ValorantMap::beginRound)))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("range").then(Commands.literal("add").executes(ctx -> {
            ServerPlayer sp = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.addRangeSpawn(sp));
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("spawn").executes(ctx -> {
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), ValorantMap::spawnRangeTargets);
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("clear").executes(ctx -> {
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), ValorantMap::clearRange);
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("origin").executes(ctx -> {
            ServerPlayer sp = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
            BlockPos pos = sp.blockPosition().immutable();
            ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> {
                m.setRangeOrigin(pos);
                return 0;
            });
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "\u9776\u573a\u539f\u70b9\u5df2\u8bbe\u4e3a " + pos.toShortString());
        }))).then(Commands.literal("tp").executes(ctx -> {
            ServerPlayer sp = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
            boolean ok = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.teleportToRange(sp) ? 1 : 0) > 0;
            return ok ? ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "\u5df2\u4f20\u9001\u5230\u9776\u573a") : ValoCommand.fail((CommandSourceStack)ctx.getSource(), "\u5c1a\u672a\u8bbe\u7f6e\u9776\u573a\u539f\u70b9\uff0c\u5148\u7528 /valo range origin");
        }))).then(Commands.literal("armor").then(Commands.argument("level", IntegerArgumentType.integer((int)0, (int)2)).executes(ctx -> {
            int lv = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"level");
            ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> {
                m.setRangeArmor(lv);
                return 0;
            });
            String label = lv == 0 ? "\u65e0\u62a4\u7532" : (lv == 1 ? "\u8f7b\u7532\uff0825\uff09" : "\u91cd\u7532\uff0850\uff09");
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "\u9776\u5b50\u62a4\u7532: " + label + "\uff08\u91cd\u65b0 spawn \u751f\u6548\uff09");
        }))))).then(Commands.literal("practice").executes(ctx -> {
            ServerPlayer sp = ((CommandSourceStack)ctx.getSource()).getPlayerOrException();
            int n = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.refillPracticeAmmo(sp));
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "\u8bad\u7ec3\u573a\uff1a\u5df2\u4e3a " + n + " \u628a\u67aa\u8865\u6ee1\u5907\u5f39\uff089999\uff09");
        }))).then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("debug").requires(src -> src.hasPermission(2))).then(Commands.literal("live").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), map -> {
            if (map.debugSkipBuy()) {
                ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "skip buy -> LIVE");
            } else {
                ValoCommand.fail((CommandSourceStack)ctx.getSource(), "not in BUY phase");
            }
        })))).then(Commands.literal("kill").then(Commands.argument("side", StringArgumentType.word()).executes(ctx -> {
            String side = StringArgumentType.getString((CommandContext)ctx, (String)"side");
            int n = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugKillTeam(side));
            if (n < 0) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "bad side: " + side);
            }
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "killed " + n + " player(s) of " + side);
        })))).then(Commands.literal("win").then(Commands.argument("side", StringArgumentType.word()).executes(ctx -> {
            String side = StringArgumentType.getString((CommandContext)ctx, (String)"side");
            boolean ok = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugWinRound(side));
            return ok ? ValoCommand.succeed((CommandSourceStack)ctx.getSource(), side + " win round") : ValoCommand.fail((CommandSourceStack)ctx.getSource(), "bad side: " + side);
        })))).then(Commands.literal("score").then(Commands.argument("atk", IntegerArgumentType.integer((int)0, (int)30)).then(Commands.argument("def", IntegerArgumentType.integer((int)0, (int)30)).executes(ctx -> {
            int a = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"atk");
            int d = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"def");
            ValoCommand.withMap((CommandSourceStack)ctx.getSource(), m -> m.debugSetScore(a, d));
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "score set " + a + ":" + d);
        }))))).then(Commands.literal("plant").executes(ctx -> {
            ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayer();
            if (p == null) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "player only");
            }
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugPlantNow(p));
            return r.startsWith("planted") ? ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r) : ValoCommand.fail((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("defuse").executes(ctx -> {
            ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayer();
            if (p == null) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "player only");
            }
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugDefuseNow(p));
            return r.equals("defused") ? ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r) : ValoCommand.fail((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("revive").executes(ctx -> {
            int n = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), ValorantMap::debugReviveAll);
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "revived " + n);
        }))).then(Commands.literal("orb").executes(ctx -> {
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), ValorantMap::debugRespawnOrbs);
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("guns").executes(ctx -> {
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), ValorantMap::debugGunTable);
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        }))).then(Commands.literal("ult").then(Commands.argument("points", IntegerArgumentType.integer((int)0, (int)20)).executes(ctx -> {
            ServerPlayer p = ((CommandSourceStack)ctx.getSource()).getPlayer();
            if (p == null) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "player only");
            }
            int pts = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"points");
            String r = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugSetUlt(p, pts));
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), r);
        })))).then(Commands.literal("credits").then(Commands.argument("side", StringArgumentType.word()).then(Commands.argument("amount", IntegerArgumentType.integer((int)0, (int)90000)).executes(ctx -> {
            String side = StringArgumentType.getString((CommandContext)ctx, (String)"side");
            int amt = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"amount");
            int n = ValoCommand.withMapResult((CommandSourceStack)ctx.getSource(), m -> m.debugGiveCredits(side, amt));
            if (n < 0) {
                return ValoCommand.fail((CommandSourceStack)ctx.getSource(), "bad side: " + side);
            }
            return ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "gave " + amt + " to " + n + " player(s)");
        })))))).then(Commands.literal("info").executes(ctx -> ValoCommand.withMap((CommandSourceStack)ctx.getSource(), map -> ValoCommand.succeed((CommandSourceStack)ctx.getSource(), "map=" + map.getMapName() + " round=" + map.roundNumber() + " phase=" + map.phase() + " score " + map.attackers().map(t -> t.getScores()).orElse(0) + ":" + map.defenders().map(t -> t.getScores()).orElse(0)))))).then(Commands.literal("credits").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("amount", IntegerArgumentType.integer((int)0, (int)90000)).executes(ctx -> {
            ServerPlayer target = EntityArgument.getPlayer((CommandContext<CommandSourceStack>)ctx, "player");
            int amount = IntegerArgumentType.getInteger((CommandContext)ctx, (String)"amount");
            return ValoCommand.withMap((CommandSourceStack)ctx.getSource(), map -> map.setCredits(target.getUUID(), amount));
        }))))).then(Commands.literal("team").then(Commands.literal("join").then(Commands.argument("team", StringArgumentType.word()).executes(ctx -> ValoCommand.joinTeam((CommandSourceStack)ctx.getSource(), StringArgumentType.getString((CommandContext)ctx, (String)"team"))))));
        // 大厅：比赛场地之外的等待区。
        // 这里用追加的方式注册，避开上面那串被反编译器压成一行的链式调用。
        root.then(Commands.literal("lobby")
                .executes(ctx -> {
                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                    boolean ok = ValoCommand.withMapResult(ctx.getSource(),
                            m -> m.teleportToRange(sp) ? 1 : 0) > 0;
                    return ok ? ValoCommand.succeed(ctx.getSource(), "已传送到大厅")
                            : ValoCommand.fail(ctx.getSource(),
                                    "尚未设置大厅，先用 /valo lobby set");
                })
                .then(Commands.literal("set").executes(ctx -> {
                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                    BlockPos pos = sp.blockPosition().immutable();
                    ValoCommand.withMap(ctx.getSource(), m -> {
                        m.setRangeOrigin(pos);
                        // 关键：写入存档。不调用就只在内存里，世界一关就丢。
                        ValoMode.remember(m);
                    });
                    return ValoCommand.succeed(ctx.getSource(),
                            "大厅原点已设为 " + pos.toShortString()
                                    + "（已写入存档）");
                })));
        dispatcher.register(root);
    }

    private static int createMap(CommandSourceStack src, String name, BlockPos p1, BlockPos p2) {
        try {
            ServerLevel level = src.getLevel();
            if (!FPSMCore.initialized()) {
                return ValoCommand.fail(src, "FPSMatch not initialized");
            }
            if (FPSMCore.getInstance().getMapByName(name).isPresent()) {
                return ValoCommand.fail(src, "map '" + name + "' already exists");
            }
            ValorantMap map = new ValorantMap(level, name, new AreaData(p1, p2));
            FPSMCore.getInstance().registerMap("valorant", (BaseMap)map);
            ValoMode.remember(map);
            return ValoCommand.succeed(src, "created map '" + name + "' " + p1.toShortString() + " -> " + p2.toShortString());
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] map create failed", t);
            return ValoCommand.fail(src, "map create failed: " + t);
        }
    }

    private static int listMaps(CommandSourceStack src) {
        try {
            if (!FPSMCore.initialized()) {
                return ValoCommand.fail(src, "FPSMatch not initialized");
            }
            List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
            if (maps.isEmpty()) {
                return ValoCommand.fail(src, "no map yet: /valo map create <name> <x1> <y1> <z1> <x2> <y2> <z2>");
            }
            StringBuilder sb = new StringBuilder("maps: ");
            for (ValorantMap m : maps) {
                sb.append(m.getMapName()).append(" ");
            }
            return ValoCommand.succeed(src, sb.toString().trim());
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] map list failed", t);
            return ValoCommand.fail(src, "map list failed: " + t);
        }
    }

    private static int setSpawn(CommandSourceStack src, String team, boolean replace) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            return ValoCommand.withMap(src, map -> {
                if (!map.getMapTeams().checkTeam(team)) {
                    ValoCommand.fail(src, "no team '" + team + "', available: " + map.getMapTeams().getTeamsName());
                    return;
                }
                if (replace) {
                    map.getMapTeams().resetSpawnPoints(team);
                }
                map.getMapTeams().defineSpawnPoint(team, new SpawnPointData(p.serverLevel().dimension(), p.blockPosition(), p.getYRot(), p.getXRot()));
                ValoMode.remember(map);
                ValoCommand.succeed(src, (replace ? "set " : "added ") + team + " spawn at " + p.blockPosition().toShortString());
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] spawn set failed", t);
            return ValoCommand.fail(src, "spawn set failed: " + t);
        }
    }

    private static int clearSpawn(CommandSourceStack src, String team) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.getMapTeams().resetSpawnPoints(team);
                ValoMode.remember(map);
                ValoCommand.succeed(src, "cleared spawns for " + team);
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "spawn clear failed: " + t);
        }
    }

    private static int spawnInfo(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                StringBuilder sb = new StringBuilder("spawns: ");
                map.getMapTeams().getAllSpawnPoints().forEach((team, list) -> sb.append((String)team).append("=").append(list.size()).append(" "));
                ValoCommand.succeed(src, sb.toString().trim());
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "spawn info failed: " + t);
        }
    }

    private static int joinTeam(CommandSourceStack src, String team) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            return ValoCommand.withMap(src, map -> {
                if (!map.getMapTeams().checkTeam(team)) {
                    ValoCommand.fail(src, "no team '" + team + "', available: " + map.getMapTeams().getTeamsName());
                    return;
                }
                map.getMapTeams().joinTeam(team, p);
                ValoCommand.succeed(src, p.getName().getString() + " joined " + team);
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] team join failed", t);
            return ValoCommand.fail(src, "team join failed: " + t);
        }
    }

    private static int addBarrier(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.addBarrierArea(new AreaData(p1, p2));
                ValoMode.remember(map);
                int vol = (Math.abs(p1.getX() - p2.getX()) + 1) * (Math.abs(p1.getY() - p2.getY()) + 1) * (Math.abs(p1.getZ() - p2.getZ()) + 1);
                ValoCommand.succeed(src, "barrier area added " + p1.toShortString() + " -> " + p2.toShortString() + " (" + vol + " blocks)");
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier add failed", t);
            return ValoCommand.fail(src, "barrier add failed: " + t);
        }
    }

    private static int setBarrier(CommandSourceStack src, int index, BlockPos p1, BlockPos p2) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.setBarrierArea(index, new AreaData(p1, p2))) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "barrier #" + index + " updated to " + p1.toShortString() + " -> " + p2.toShortString());
                } else {
                    ValoCommand.fail(src, "no barrier #" + index + " (total " + map.barrierAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "barrier set failed: " + t);
        }
    }

    private static int removeBarrier(CommandSourceStack src, int index) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.removeBarrierArea(index)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "barrier #" + index + " removed, remaining " + map.barrierAreas().size());
                } else {
                    ValoCommand.fail(src, "no barrier #" + index + " (total " + map.barrierAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "barrier remove failed: " + t);
        }
    }

    private static int purgeBarrier(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                int n = map.purgeAllBarrierBlocks();
                ValoMode.remember(map);
                ValoCommand.succeed(src, "purged " + n + " barrier block(s) in " + map.barrierAreas().size() + " area(s)");
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purge failed", t);
            return ValoCommand.fail(src, "barrier purge failed: " + t);
        }
    }

    private static int setBarrierForce(CommandSourceStack src, String value) {
        try {
            boolean on = value.equalsIgnoreCase("on") || value.equalsIgnoreCase("true") || value.equals("1");
            return ValoCommand.withMap(src, map -> {
                map.setBarrierForceReplace(on);
                ValoCommand.succeed(src, "barrier force replace = " + on + (on ? " (\u8b66\u544a\uff1a\u4f1a\u66ff\u6362\u533a\u57df\u5185\u7684\u95e8/\u6d3b\u677f\u95e8\u7b49\u65b9\u5757)" : " (\u53ea\u66ff\u6362\u7a7a\u6c14\uff0c\u5b89\u5168)"));
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "barrier force failed: " + t);
        }
    }

    private static int purgeGlass(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                int n = map.purgeAllGlassBlocks();
                ValoMode.remember(map);
                ValoCommand.succeed(src, "purged " + n + " glass block(s) in " + map.barrierAreas().size() + " area(s)");
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purgeglass failed", t);
            return ValoCommand.fail(src, "barrier purgeglass failed: " + t);
        }
    }

    private static int purgeBarrierAt(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return ValoCommand.withMap(src, map -> {
                int n = map.purgeBarrierBlocks(new AreaData(p1, p2));
                ValoMode.remember(map);
                ValoCommand.succeed(src, "purged " + n + " barrier block(s) in " + p1.toShortString() + " -> " + p2.toShortString());
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] barrier purgeat failed", t);
            return ValoCommand.fail(src, "barrier purgeat failed: " + t);
        }
    }

    private static int clearBarrier(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.clearBarrierAreas();
                ValoMode.remember(map);
                ValoCommand.succeed(src, "all barrier areas cleared");
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "barrier clear failed: " + t);
        }
    }

    private static int barrierInfo(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                List<AreaData> areas = map.barrierAreas();
                if (areas.isEmpty()) {
                    ValoCommand.succeed(src, "no barrier area; use /valo barrier add <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                StringBuilder sb = new StringBuilder("barrier areas: ");
                int i = 1;
                for (AreaData a : areas) {
                    sb.append("#").append(i++).append(" ").append(a.pos1().toShortString()).append("->").append(a.pos2().toShortString()).append("  ");
                }
                ValoCommand.succeed(src, sb.toString().trim());
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "barrier info failed: " + t);
        }
    }

    private static int addOrbSpawn(CommandSourceStack src, BlockPos pos) {
        try {
            return ValoCommand.withMap(src, map -> {
                int n = map.addOrbSpawn(pos);
                ValoMode.remember(map);
                ValoCommand.succeed(src, "orb spawn #" + n + " at " + pos.toShortString() + "; total " + map.orbSpawns().size());
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb add failed", t);
            return ValoCommand.fail(src, "orb add failed: " + t);
        }
    }

    private static int setOrbSpawn(CommandSourceStack src, int index, BlockPos pos) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.setOrbSpawn(index, pos)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "orb spawn #" + index + " moved to " + pos.toShortString());
                } else {
                    ValoCommand.fail(src, "no orb spawn #" + index + " (total " + map.orbSpawns().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb set failed", t);
            return ValoCommand.fail(src, "orb set failed: " + t);
        }
    }

    private static int removeOrbSpawn(CommandSourceStack src, int index) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.removeOrbSpawn(index)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "orb spawn #" + index + " removed; remaining " + map.orbSpawns().size());
                } else {
                    ValoCommand.fail(src, "no orb spawn #" + index + " (total " + map.orbSpawns().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb remove failed", t);
            return ValoCommand.fail(src, "orb remove failed: " + t);
        }
    }

    private static int clearOrbSpawn(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.clearOrbSpawns();
                ValoMode.remember(map);
                ValoCommand.succeed(src, "all orb spawn points cleared");
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb clear failed", t);
            return ValoCommand.fail(src, "orb clear failed: " + t);
        }
    }

    private static int listOrbSpawn(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                List<BlockPos> list = map.orbSpawns();
                if (list.isEmpty()) {
                    ValoCommand.succeed(src, "no orb spawn point; use /valo orb add <x> <y> <z>");
                } else {
                    StringBuilder sb = new StringBuilder("orb spawn points: ");
                    for (int i = 0; i < list.size(); ++i) {
                        sb.append("#").append(i + 1).append(" ").append(list.get(i).toShortString()).append("  ");
                    }
                    ValoCommand.succeed(src, sb.toString().trim());
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] orb list failed", t);
            return ValoCommand.fail(src, "orb list failed: " + t);
        }
    }

    private static int addBombsite(CommandSourceStack src, BlockPos p1, BlockPos p2) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.addBombArea(new AreaData(p1, p2));
                ValoMode.remember(map);
                int vol = (Math.abs(p1.getX() - p2.getX()) + 1) * (Math.abs(p1.getY() - p2.getY()) + 1) * (Math.abs(p1.getZ() - p2.getZ()) + 1);
                ValoCommand.succeed(src, "bombsite added " + p1.toShortString() + " -> " + p2.toShortString() + " (" + vol + " blocks); total " + map.bombAreas().size());
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite add failed", t);
            return ValoCommand.fail(src, "bombsite add failed: " + t);
        }
    }

    private static int setBombsite(CommandSourceStack src, int index, BlockPos p1, BlockPos p2) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.setBombArea(index, new AreaData(p1, p2))) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "bombsite #" + index + " updated to " + p1.toShortString() + " -> " + p2.toShortString());
                } else {
                    ValoCommand.fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite set failed", t);
            return ValoCommand.fail(src, "bombsite set failed: " + t);
        }
    }

    private static int removeBombsite(CommandSourceStack src, int index) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.removeBombArea(index)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "bombsite #" + index + " removed, remaining " + map.bombAreas().size());
                } else {
                    ValoCommand.fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] bombsite remove failed", t);
            return ValoCommand.fail(src, "bombsite remove failed: " + t);
        }
    }

    private static int expandBombsite(CommandSourceStack src, int index, int y1, int y2) {
        try {
            return ValoCommand.withMap(src, map -> {
                if (map.expandBombArea(index, y1, y2)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "bombsite #" + index + " height -> y " + Math.min(y1, y2) + ".." + Math.max(y1, y2));
                } else {
                    ValoCommand.fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "bombsite expand failed: " + t);
        }
    }

    private static int hereBombsite(CommandSourceStack src, int index) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            int y1 = p.blockPosition().getY() - 1;
            int y2 = y1 + 4;
            return ValoCommand.withMap(src, map -> {
                if (map.expandBombArea(index, y1, y2)) {
                    ValoMode.remember(map);
                    ValoCommand.succeed(src, "bombsite #" + index + " height -> y " + y1 + ".." + y2 + " (based on your position)");
                } else {
                    ValoCommand.fail(src, "no bombsite #" + index + " (total " + map.bombAreas().size() + ")");
                }
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "bombsite here failed: " + t);
        }
    }

    private static int clearBombsite(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                map.clearBombAreas();
                ValoMode.remember(map);
                ValoCommand.succeed(src, "all bombsites cleared");
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "bombsite clear failed: " + t);
        }
    }

    private static int bombsiteInfo(CommandSourceStack src) {
        try {
            return ValoCommand.withMap(src, map -> {
                List<AreaData> areas = map.bombAreas();
                if (areas.isEmpty()) {
                    ValoCommand.succeed(src, "no bombsite; use /valo bombsite add <x1> <y1> <z1> <x2> <y2> <z2>");
                    return;
                }
                StringBuilder sb = new StringBuilder("bombsites: ");
                int i = 1;
                for (AreaData a : areas) {
                    sb.append("#").append(i++).append(" ").append(a.pos1().toShortString()).append("->").append(a.pos2().toShortString()).append("  ");
                }
                ValoCommand.succeed(src, sb.toString().trim());
            });
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "bombsite info failed: " + t);
        }
    }

    private static int giveSpike(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            p.getInventory().add(new ItemStack((ItemLike)ValoItems.SPIKE.get()));
            return ValoCommand.succeed(src, "spike given to " + p.getName().getString());
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "spike give failed: " + t);
        }
    }

    private static int setAgent(CommandSourceStack src, String name) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            if (!ValoLoadout.isKnownAgent(name)) {
                return ValoCommand.fail(src, "unknown agent '" + name + "', available: " + ValoLoadout.agentList());
            }
            return ValoCommand.withMap(src, map -> {
                String msg = map.setAgent(p, name);
                if (msg.startsWith("agent set")) {
                    ValoCommand.succeed(src, msg);
                } else {
                    ValoCommand.fail(src, msg);
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] agent failed", t);
            return ValoCommand.fail(src, "agent failed: " + t);
        }
    }

    private static int openShop(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            ValoShopMenu.open(p);
            ValoMode.LOG.info("[Valo] shop opened for {}", (Object)p.getName().getString());
            return 1;
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] shop open failed", t);
            return ValoCommand.fail(src, "shop open failed: " + t);
        }
    }

    private static int showShop(CommandSourceStack src) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            StringBuilder sb = new StringBuilder("shop: ");
            for (ValoShop.Entry e : ValoShop.all()) {
                sb.append(e.key()).append("=").append(e.price()).append("  ");
            }
            return ValoCommand.withMap(src, map -> ValoCommand.succeed(src, sb.toString().trim() + " | credits=" + map.getCredits(p.getUUID())));
        }
        catch (Throwable t) {
            return ValoCommand.fail(src, "shop failed: " + t);
        }
    }

    private static int doBuy(CommandSourceStack src, String key) {
        try {
            ServerPlayer p = src.getPlayer();
            if (p == null) {
                return ValoCommand.fail(src, "must be run by a player");
            }
            return ValoCommand.withMap(src, map -> {
                String msg = map.buy(p, key);
                if (msg.startsWith("bought")) {
                    ValoCommand.succeed(src, msg + " | credits left " + map.getCredits(p.getUUID()));
                } else {
                    ValoCommand.fail(src, msg);
                }
            });
        }
        catch (Throwable t) {
            ValoMode.LOG.error("[Valo] buy failed", t);
            return ValoCommand.fail(src, "buy failed: " + t);
        }
    }

    private static int withMap(CommandSourceStack src, MapAction action) {
        if (!FPSMCore.initialized()) {
            return ValoCommand.fail(src, "FPSMatch not initialized");
        }
        List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
        if (maps.isEmpty()) {
            return ValoCommand.fail(src, "no valorant map - use /valo map create first");
        }
        action.run((ValorantMap)((Object)maps.get(0)));
        return 1;
    }

    private static <T> T withMapResult(CommandSourceStack src, Function<ValorantMap, T> fn) {
        if (!FPSMCore.initialized()) {
            return null;
        }
        List<ValorantMap> maps = FPSMCore.getInstance().getMapByClass(ValorantMap.class);
        if (maps.isEmpty()) {
            return null;
        }
        return fn.apply((ValorantMap)((Object)maps.get(0)));
    }

    private static int succeed(CommandSourceStack src, String msg) {
        MutableComponent c = Component.literal("[Valo] " + msg).withStyle(ChatFormatting.GREEN);
        src.sendSuccess(() -> c, false);
        ServerPlayer p = src.getPlayer();
        if (p != null) {
            p.sendSystemMessage(c);
            p.displayClientMessage(c, true);
        }
        ValoMode.LOG.info("[Valo] {}", (Object)msg);
        return 1;
    }

    private static int fail(CommandSourceStack src, String msg) {
        MutableComponent c = Component.literal("[Valo] " + msg).withStyle(ChatFormatting.RED);
        src.sendSuccess(() -> c, false);
        ServerPlayer p = src.getPlayer();
        if (p != null) {
            p.sendSystemMessage(c);
            p.displayClientMessage(c, true);
        }
        ValoMode.LOG.warn("[Valo] {}", (Object)msg);
        return 0;
    }

    private static interface MapAction {
        public void run(ValorantMap var1);
    }
}
