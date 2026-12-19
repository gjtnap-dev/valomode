package com.yg.valomode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Valorant 商店商品表与价格。 */
public final class ValoShop {

    /** 一件商品。armorAmount > 0 表示护甲。 */
    public record Entry(String key, String display, int price, int slot,
                        String namespace, String path, int armorAmount) {

        public boolean isArmor() {
            return armorAmount > 0;
        }
    }

    private static final Map<String, Entry> ITEMS = new LinkedHashMap<>();
    /** 护甲单独一张表，商店分页展示。 */
    private static final Map<String, Entry> ARMOR = new LinkedHashMap<>();

    static {
        // 手枪（槽位 6，索引 5）
        add("classic", "Classic", 0, ValoLoadout.SLOT_PISTOL, "valorant", "classic");
        add("ghost", "Ghost", 500, ValoLoadout.SLOT_PISTOL, "valorant", "ghost");
        add("sheriff", "Sheriff", 800, ValoLoadout.SLOT_PISTOL, "valorant", "sheriff");

        // 长枪（槽位 7，索引 6）
        add("judge", "Judge", 1850, ValoLoadout.SLOT_RIFLE, "valorant", "judge");
        add("odin", "Odin", 3200, ValoLoadout.SLOT_RIFLE, "valorant", "odin");
        add("outlaw", "Outlaw", 2900, ValoLoadout.SLOT_RIFLE, "valorant", "outlaw");
        add("phantom", "Phantom", 2900, ValoLoadout.SLOT_RIFLE, "valorant", "phantom");
        add("vandal", "Vandal", 2900, ValoLoadout.SLOT_RIFLE, "valorant", "vandal");
        add("operator", "Operator", 4700, ValoLoadout.SLOT_RIFLE, "valorant", "operator");

        // 护甲
        ARMOR.put("light_shield", new Entry("light_shield", "Light Shield",
                400, -1, "valomode", "light_shield", 25));
        ARMOR.put("heavy_shield", new Entry("heavy_shield", "Heavy Shield",
                1000, -1, "valomode", "heavy_shield", 50));
    }

    private static void add(String key, String display, int price, int slot,
                            String namespace, String path) {
        ITEMS.put(key, new Entry(key, display, price, slot, namespace, path, 0));
    }

    private ValoShop() {
    }

    public static Entry get(String key) {
        if (key == null) {
            return null;
        }
        Entry e = ITEMS.get(key.toLowerCase());
        return e != null ? e : ARMOR.get(key.toLowerCase());
    }

    public static List<Entry> all() {
        return new ArrayList<>(ITEMS.values());
    }

    public static List<Entry> allArmor() {
        return new ArrayList<>(ARMOR.values());
    }

    public static List<Entry> bySlot(int slot) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : ITEMS.values()) {
            if (e.slot() == slot) {
                out.add(e);
            }
        }
        return out;
    }
}
