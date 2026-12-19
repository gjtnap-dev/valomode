package com.yg.valomode;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 物品注册。 */
public final class ValoItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ValoMode.MODID);

    public static final RegistryObject<Item> SPIKE =
            ITEMS.register("spike", () -> new SpikeItem(new Item.Properties().stacksTo(1)));

    /** 能量豆：击杀掉落，拾取 +1 大招点。不会进入背包。 */
    public static final RegistryObject<Item> ENERGY_ORB =
            ITEMS.register("energy_orb", () -> new Item(new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.UNCOMMON)
                    .fireResistant()));

    private ValoItems() {
    }
}
