package com.yg.valomode;

import com.tacz.guns.api.item.IGun;
import me.xjqsh.lrtactical.api.item.IMeleeWeapon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 固定快捷栏布局。
 *
 * <pre>
 *  1  2  3 | 4   | 5    | 6      | 7     | 8     | 9
 *  技能×3  | 空  | 刀   | 手枪   | 长枪  | Spike | 空
 * </pre>
 *
 * 槽位索引从 0 开始，对应快捷栏格子 1~9。第 4 格为大招，点数满后自动出现。
 */
public final class ValoLoadout {

    public static final int SLOT_ABILITY_1 = 0;
    public static final int SLOT_ABILITY_2 = 1;
    public static final int SLOT_ABILITY_3 = 2;
    /** 大招槽位（暂不启用，保留位置）。 */
    public static final int SLOT_ABILITY_4 = 3;
    public static final int SLOT_KNIFE = 4;
    public static final int SLOT_PISTOL = 5;
    public static final int SLOT_RIFLE = 6;
    public static final int SLOT_SPIKE = 7;
    public static final int SLOT_COUNT = 8;

    /** 启用的技能数量（大招暂不启用）。 */
    public static final int ABILITY_COUNT = 3;

    /** 刀：紫金爪刀（刀包 wtyj）。 */
    public static final ResourceLocation KNIFE_ID = new ResourceLocation("wtyj", "eternal_karambit");

    /** 技能价格：按英雄区分（C / Q / E），E 为签名技能，免费。 */
    public static final Map<String, int[]> AGENT_PRICES = new LinkedHashMap<>();

    /** 免费技能的索引（签名技能 E，每回合自动获得）。 */
    public static final int FREE_ABILITY_INDEX = 2;

    public static boolean isFreeAbility(int index) {
        return index == FREE_ABILITY_INDEX;
    }

    /** 移动类技能（购买阶段也允许使用，如捷风的顺风腾跃）。 */
    public static boolean isMovementAbility(String abilityPath) {
        if (abilityPath == null) {
            return false;
        }
        String p = abilityPath.toLowerCase();
        return p.contains("updraft")      // 捷风 Q 顺风腾跃
                || p.contains("tailwind")  // 捷风 X 逐风
                || p.contains("spawn_boost");
    }

    /** 查某英雄某技能的价格。 */
    public static int abilityPrice(String agent, int index) {
        int[] prices = AGENT_PRICES.get(agent == null ? "" : agent.toLowerCase());
        if (prices == null || index < 0 || index >= prices.length) {
            return 0;
        }
        return prices[index];
    }

    /** 每个技能的最大持有数量（充能次数），按 Valorant 官方数据。 */
    public static final Map<String, int[]> AGENT_MAX_CHARGES = new LinkedHashMap<>();

    static {
        AGENT_MAX_CHARGES.put("jett", new int[]{2, 1, 1});     // 瞬云2 / 凌空1 / 逐风1
        AGENT_MAX_CHARGES.put("phoenix", new int[]{1, 1, 2});  // 火冒三丈1 / 火热手感1 / 闪光曲球2
        AGENT_MAX_CHARGES.put("sage", new int[]{1, 2, 1});     // 玉城1 / 薄冰2 / 逢春1
        AGENT_MAX_CHARGES.put("raze", new int[]{1, 2, 1});     // 花车巡游1 / 爆破包2 / 彩雷飞溅1
        AGENT_MAX_CHARGES.put("clove", new int[]{1, 1, 2});    // 虹吸1 / 整蛊1 / 霞染2
    }

    /** 某英雄某技能的最大持有数。 */
    public static int maxCharges(String agent, int index) {
        int[] arr = AGENT_MAX_CHARGES.get(agent == null ? "" : agent.toLowerCase());
        if (arr == null || index < 0 || index >= arr.length) {
            return 1;
        }
        return arr[index];
    }

    /** 英雄技能表：key = 英雄 id，value = 技能物品路径（C / Q / E / X，X 暂不启用）。 */
    public static final Map<String, String[]> AGENTS = new LinkedHashMap<>();

    static {
        // 顺序严格按 Valorant：C / Q / E / X（X 暂不启用）
        AGENTS.put("jett", new String[]{
                "jett_cloudburst_item",      // C 瞬云
                "jett_updraft_item",         // Q 凌空
                "jett_tailwind_item",        // E 逐风
                "jett_blade_storm_item"});   // X 飓刃
        AGENTS.put("phoenix", new String[]{
                "phoenix_blaze_item",        // C 火冒三丈   150
                "phoenix_hot_hands_item",    // Q 火热手感   200
                "phoenix_curveball_item",    // E 闪光曲球   免费
                "phoenix_run_it_back_item"});// X 再火一回
        AGENTS.put("sage", new String[]{
                "sage_barrier_item",         // C 玉城
                "sage_slow_item",            // Q 薄冰
                "sage_heal_item",            // E 逢春
                "sage_resurrection_item"});  // X 再起
        AGENTS.put("raze", new String[]{
                "boombot_item",              // C 花车巡游
                "blastpack_item",            // Q 爆破包
                "leizhibomb_item",           // E 彩雷飞溅
                "bigbomb_item"});            // X 晚安焰火
        AGENTS.put("clove", new String[]{
                "clove_pick_me_up_item",     // C 虹吸
                "clove_meddle_item",         // Q 整蛊
                "clove_ruse_item",           // E 霞染
                "clove_not_dead_yet_item"}); // X 化蝶

        // 官方技能价格：C / Q / E（E 的额外充能价格，首件每回合免费赠送）
        AGENT_PRICES.put("jett", new int[]{200, 150, 0});
        AGENT_PRICES.put("phoenix", new int[]{150, 200, 150});
        AGENT_PRICES.put("sage", new int[]{300, 200, 0});
        AGENT_PRICES.put("raze", new int[]{300, 200, 0});
        AGENT_PRICES.put("clove", new int[]{200, 250, 150});
    }

    private ValoLoadout() {
    }

    /** 造一把 TACZ 枪，并装满弹药（弹匣 + 虚拟备弹，无需背包弹药）。 */
    public static ItemStack gun(String namespace, String path) {
        ItemStack stack = new ItemStack(com.tacz.guns.init.ModItems.MODERN_KINETIC_GUN.get());
        IGun gun = IGun.getIGunOrNull(stack);
        if (gun == null) {
            return stack;
        }
        ResourceLocation id = new ResourceLocation(namespace, path);
        gun.setGunId(stack, id);
        fillAmmo(gun, stack, id);
        return stack;
    }

    /** 需要单发的武器关键字（手枪、狙击枪、霹弹筒）。 */
    private static boolean isSemiAuto(String path) {
        String p = path.toLowerCase();
        return p.contains("sheriff") || p.contains("ghost") || p.contains("classic")
                || p.contains("shorty") || p.contains("judge") || p.contains("bucky")
                || p.contains("marshal") || p.contains("outlaw") || p.contains("operator")
                || p.contains("guardian") || p.contains("awp") || p.contains("sniper");
    }

    /** 给枪装满子弹。 */
    public static void fillAmmo(IGun gun, ItemStack stack, ResourceLocation gunId) {
        try {
            int magSize = 30;
            try {
                var index = com.tacz.guns.resource.CommonAssetsManager.getInstance()
                        .getGunIndex(gunId);
                if (index != null && index.getGunData() != null) {
                    magSize = index.getGunData().getAmmoAmount();
                }
            } catch (Throwable t) {
                ValoMode.LOG.warn("[ValoLoadout] read gun data failed for {}", gunId, t);
            }
            if (magSize <= 0) {
                magSize = 30;
            }
            int reserve = magSize * 2;
            // 开火模式：默认全自动（手枪仍为单发）
            try {
                var fireMode = isSemiAuto(gunId.getPath())
                        ? com.tacz.guns.api.item.gun.FireMode.SEMI
                        : com.tacz.guns.api.item.gun.FireMode.AUTO;
                gun.setFireMode(stack, fireMode);
            } catch (Throwable ignored) {
            }
            gun.setCurrentAmmoCount(stack, magSize);
            gun.setBulletInBarrel(stack, true);
            gun.setMaxDummyAmmoAmount(stack, reserve);
            gun.setDummyAmmoAmount(stack, reserve);
            ValoLog.dbg("[ValoLoadout] {} ammo_amount={} -> mag={} reserve={} "
                            + "actualMag={} actualReserve={}",
                    gunId, magSize, magSize, reserve,
                    gun.getCurrentAmmoCount(stack), gun.getDummyAmmoAmount(stack));
        } catch (Throwable t) {
            ValoMode.LOG.warn("[ValoLoadout] fill ammo failed for {}", gunId, t);
        }
    }

    /** 造一把近战武器（刀）。 */
    public static ItemStack melee(ResourceLocation id) {
        ItemStack stack = new ItemStack(me.xjqsh.lrtactical.init.ModItems.MELEE.get());
        IMeleeWeapon.of(stack).setId(stack, id);
        return stack;
    }

    /** 紫金爪刀。 */
    public static ItemStack defaultKnife() {
        return melee(KNIFE_ID);
    }

    /** 造一个技能物品。 */
    public static ItemStack ability(String itemPath) {
        var item = net.minecraftforge.registries.ForgeRegistries.ITEMS
                .getValue(new ResourceLocation("valorant", itemPath));
        if (item == null) {
            ValoMode.LOG.warn("[ValoLoadout] missing ability item valorant:{}", itemPath);
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }

    /** 取英雄启用的技能物品（3 个，不含大招）。 */
    public static List<ItemStack> agentAbilities(String agent) {
        String[] paths = AGENTS.get(agent == null ? "" : agent.toLowerCase());
        if (paths == null) {
            return List.of();
        }
        ItemStack[] out = new ItemStack[ABILITY_COUNT];
        for (int i = 0; i < ABILITY_COUNT; i++) {
            out[i] = ability(paths[i]);
        }
        return List.of(out);
    }

    /** 取英雄某个技能的物品路径（index 3 为大招）。 */
    public static String abilityPath(String agent, int index) {
        String[] paths = AGENTS.get(agent == null ? "" : agent.toLowerCase());
        if (paths == null || index < 0 || index >= paths.length) {
            return null;
        }
        return paths[index];
    }

    // ------------------------------------------------------------ 大招

    /** 大招技能索引（对应第 4 个技能，快捷栏 4 号槽）。 */
    public static final int ULT_INDEX = 3;

    /** 官方大招点数（满点才能使用）。 */
    public static final Map<String, Integer> ULT_MAX = new LinkedHashMap<>();

    static {
        ULT_MAX.put("jett", 7);      // 飓刃 Blade Storm
        ULT_MAX.put("phoenix", 7);   // 再火一回 Run It Back（2026 季从 6 改为 7）
        ULT_MAX.put("sage", 8);      // 再起 Resurrection
        ULT_MAX.put("raze", 8);      // 晚安焰火 Showstopper
        ULT_MAX.put("clove", 8);     // 化蝶 Not Dead Yet
    }

    /** 某英雄大招所需点数，未知英雄默认 7。 */
    public static int ultMax(String agent) {
        Integer v = ULT_MAX.get(agent == null ? "" : agent.toLowerCase());
        return v == null ? 7 : v;
    }

    /** 某英雄大招物品的路径。 */
    public static String ultPath(String agent) {
        return abilityPath(agent, ULT_INDEX);
    }

    /** 造一个英雄大招物品；没配置返回空栈。 */
    public static ItemStack ult(String agent) {
        String path = ultPath(agent);
        return path == null ? ItemStack.EMPTY : ability(path);
    }

    public static boolean isKnownAgent(String agent) {
        return agent != null && AGENTS.containsKey(agent.toLowerCase());
    }

    public static String agentList() {
        return String.join(", ", AGENTS.keySet());
    }
}
