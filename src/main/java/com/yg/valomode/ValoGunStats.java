package com.yg.valomode;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 枪械官方伤害表（Valorant 100 血制）。
 *
 * <p>TACZ 自身的伤害链路存在无法关闭的 1.6 倍加成（实测 26 → 41.6），
 * 且爆头倍率固定为 1.5，不读 json 的 head_shot_multiplier。
 * 因此这里直接给出官方的「单颗弹丸」伤害与爆头倍率，
 * 由 {@code BulletDamageMixin} 在 {@code EntityKineticBullet.getDamage()} 出口处接管。
 */
public final class ValoGunStats {

    /** 单颗弹丸的身体伤害 + 爆头倍率。 */
    public static final class Stats {
        public final float body;
        public final float headMultiplier;

        Stats(float body, float headMultiplier) {
            this.body = body;
            this.headMultiplier = headMultiplier;
        }
    }

    private static final Map<String, Stats> TABLE = new LinkedHashMap<>();

    static {
        // key（枪包内 gunId 的 path）-> 单颗身体伤害, 爆头倍率
        TABLE.put("classic", new Stats(26f, 3.0f));
        TABLE.put("ghost", new Stats(30f, 3.5f));
        TABLE.put("judge", new Stats(12f, 3.0f));      // 12 颗 × 12
        TABLE.put("odin", new Stats(38f, 2.5f));
        TABLE.put("operator", new Stats(150f, 1.7f));
        TABLE.put("outlaw", new Stats(140f, 1.7f));
        TABLE.put("phantom", new Stats(39f, 3.59f));
        TABLE.put("sheriff", new Stats(55f, 2.89f));
        TABLE.put("vandal", new Stats(40f, 4.0f));
    }

    private ValoGunStats() {
    }

    /** 查单颗身体伤害；未收录的枪返回 null（保留 TACZ 原值）。 */
    public static Float bodyDamage(String gunPath) {
        Stats s = TABLE.get(gunPath == null ? "" : gunPath.toLowerCase());
        return s == null ? null : s.body;
    }

    /** 查爆头倍率；未收录返回 null。 */
    public static Float headMultiplier(String gunPath) {
        Stats s = TABLE.get(gunPath == null ? "" : gunPath.toLowerCase());
        return s == null ? null : s.headMultiplier;
    }

    /** 所有已收录的枪名（按注册顺序）。 */
    public static java.util.Set<String> keys() {
        return TABLE.keySet();
    }

    /** 是否收录该枪。 */
    public static boolean contains(String gunPath) {
        return TABLE.containsKey(gunPath == null ? "" : gunPath.toLowerCase());
    }
}
