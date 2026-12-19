package com.yg.valomode;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 菜单注册。 */
public final class ValoMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ValoMode.MODID);

    public static final RegistryObject<MenuType<ValoShopMenu>> SHOP =
            MENUS.register("shop", () -> IForgeMenuType.create(ValoShopMenu::new));

    private ValoMenus() {
    }
}
