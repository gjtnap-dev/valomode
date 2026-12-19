package com.yg.valomode;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 可热重载的规则配置。
 *
 * 文件：config/valomode.json
 * 改完执行 /valo reload 立即生效，不用重启游戏。
 */
public final class ValoConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = Paths.get("config", "valomode.json");

    // ---- 比赛规则 ----
    public static int roundsToWin = 13;
    public static int halfRounds = 12;
    public static int buySeconds = 30;
    public static int liveSeconds = 100;
    public static int roundEndSeconds = 7;

    // ---- 经济 ----
    public static int startCredits = 800;
    public static int killCredits = 200;
    public static int winCredits = 3000;
    public static int loseCredits = 1900;
    public static int lossBonusStep = 500;
    public static int lossBonusMax = 2900;

    // ---- Spike ----
    public static int plantSeconds = 4;
    public static int defuseSeconds = 7;
    public static int spikeSeconds = 45;
    public static double spikeDefuseRange = 3.0;
    public static double plantMoveTolerance = 1.5;
    public static double spikeDropForward = 2.0;

    // ---- 保护 ----
    public static boolean blockProtection = true;

    private ValoConfig() {
    }

    /** 读取配置文件；不存在时生成一份默认的。 */
    public static void load() {
        try {
            if (!Files.exists(PATH)) {
                save();
                ValoMode.LOG.info("[ValoConfig] created default config at {}", PATH.toAbsolutePath());
                return;
            }
            String text = Files.readString(PATH, StandardCharsets.UTF_8);
            JsonObject o = JsonParser.parseString(text).getAsJsonObject();

            roundsToWin = getInt(o, "roundsToWin", roundsToWin);
            halfRounds = getInt(o, "halfRounds", halfRounds);
            buySeconds = getInt(o, "buySeconds", buySeconds);
            liveSeconds = getInt(o, "liveSeconds", liveSeconds);
            roundEndSeconds = getInt(o, "roundEndSeconds", roundEndSeconds);

            startCredits = getInt(o, "startCredits", startCredits);
            killCredits = getInt(o, "killCredits", killCredits);
            winCredits = getInt(o, "winCredits", winCredits);
            loseCredits = getInt(o, "loseCredits", loseCredits);
            lossBonusStep = getInt(o, "lossBonusStep", lossBonusStep);
            lossBonusMax = getInt(o, "lossBonusMax", lossBonusMax);

            plantSeconds = getInt(o, "plantSeconds", plantSeconds);
            defuseSeconds = getInt(o, "defuseSeconds", defuseSeconds);
            spikeSeconds = getInt(o, "spikeSeconds", spikeSeconds);
            spikeDefuseRange = getDouble(o, "spikeDefuseRange", spikeDefuseRange);
            plantMoveTolerance = getDouble(o, "plantMoveTolerance", plantMoveTolerance);
            spikeDropForward = getDouble(o, "spikeDropForward", spikeDropForward);

            blockProtection = getBool(o, "blockProtection", blockProtection);

            ValoMode.LOG.info("[ValoConfig] loaded {} (rounds={}, buy={}s, live={}s, spike={}s)",
                    PATH.getFileName(), roundsToWin, buySeconds, liveSeconds, spikeSeconds);
        } catch (Throwable t) {
            ValoMode.LOG.error("[ValoConfig] load failed, using defaults", t);
        }
    }

    /** 把配置写回文件（含注释都省了，保持简单）。 */
    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            JsonObject o = new JsonObject();
            o.addProperty("roundsToWin", roundsToWin);
            o.addProperty("halfRounds", halfRounds);
            o.addProperty("buySeconds", buySeconds);
            o.addProperty("liveSeconds", liveSeconds);
            o.addProperty("roundEndSeconds", roundEndSeconds);

            o.addProperty("startCredits", startCredits);
            o.addProperty("killCredits", killCredits);
            o.addProperty("winCredits", winCredits);
            o.addProperty("loseCredits", loseCredits);
            o.addProperty("lossBonusStep", lossBonusStep);
            o.addProperty("lossBonusMax", lossBonusMax);

            o.addProperty("plantSeconds", plantSeconds);
            o.addProperty("defuseSeconds", defuseSeconds);
            o.addProperty("spikeSeconds", spikeSeconds);
            o.addProperty("spikeDefuseRange", spikeDefuseRange);
            o.addProperty("plantMoveTolerance", plantMoveTolerance);
            o.addProperty("spikeDropForward", spikeDropForward);

            o.addProperty("blockProtection", blockProtection);

            Files.writeString(PATH, GSON.toJson(o), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            ValoMode.LOG.error("[ValoConfig] save failed", t);
        }
    }

    /** 把配置值同步到 ValorantMap 的静态规则字段。 */
    public static void apply() {
        ValorantMap.roundsToWin = roundsToWin;
        ValorantMap.halfRounds = halfRounds;
        ValorantMap.buySeconds = buySeconds;
        ValorantMap.liveSeconds = liveSeconds;
        ValorantMap.roundEndSeconds = roundEndSeconds;

        ValorantMap.startCredits = startCredits;
        ValorantMap.killCredits = killCredits;
        ValorantMap.winCredits = winCredits;
        ValorantMap.loseCredits = loseCredits;
        ValorantMap.lossBonusStep = lossBonusStep;
        ValorantMap.lossBonusMax = lossBonusMax;

        ValorantMap.plantSeconds = plantSeconds;
        ValorantMap.defuseSeconds = defuseSeconds;
        ValorantMap.spikeSeconds = spikeSeconds;
        ValorantMap.spikeDefuseRange = spikeDefuseRange;
        ValorantMap.plantMoveTolerance = plantMoveTolerance;
        ValorantMap.spikeDropForward = spikeDropForward;
    }

    private static int getInt(JsonObject o, String k, int def) {
        try {
            return o.has(k) ? o.get(k).getAsInt() : def;
        } catch (Throwable t) {
            return def;
        }
    }

    private static double getDouble(JsonObject o, String k, double def) {
        try {
            return o.has(k) ? o.get(k).getAsDouble() : def;
        } catch (Throwable t) {
            return def;
        }
    }

    private static boolean getBool(JsonObject o, String k, boolean def) {
        try {
            return o.has(k) ? o.get(k).getAsBoolean() : def;
        } catch (Throwable t) {
            return def;
        }
    }
}
