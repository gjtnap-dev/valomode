package com.yg.valomode;

import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * 商店 GUI：单页三区布局。
 *
 * <pre>
 *   枪械               护甲
 *   [][][]            [][]
 *   [][][]
 *   [][][]
 *
 *   技能
 *   [][][]
 * </pre>
 *
 * 点击物品即购买，右键退款。
 */
public class ValoShopMenu extends AbstractContainerMenu {

    // ---- 布局 ----
    public static final int GUI_W = 200;
    public static final int GUI_H = 226;

    public static final int CELL = 22;
    public static final int STEP = 34;

    /** 枪械区左上角。 */
    public static final int GUN_X = 16;
    public static final int GUN_Y = 32;
    /** 护甲区左上角。 */
    public static final int ARMOR_X = 132;
    public static final int ARMOR_Y = 32;
    /** 技能区左上角。 */
    public static final int ABILITY_Y = 176;

    public static final int GUN_COUNT = 9;
    public static final int ARMOR_COUNT = 2;
    public static final int ABILITY_COUNT = ValoLoadout.ABILITY_COUNT;
    public static final int TOTAL_SLOTS = GUN_COUNT + ARMOR_COUNT + ABILITY_COUNT;

    private final SimpleContainer display = new SimpleContainer(TOTAL_SLOTS);
    private final ContainerData data;
    private final ServerPlayer serverPlayer;
    private String syncedAgent = "jett";

    public ValoShopMenu(int windowId, Inventory playerInventory, FriendlyByteBuf buf) {
        this(windowId, playerInventory, (ServerPlayer) null, true);
        if (buf != null && buf.isReadable()) {
            try {
                this.syncedAgent = buf.readUtf();
                // 服务端带来的当前充能数，供"首件签名技能免费"判断
                for (int i = 0; i < ABILITY_COUNT && buf.isReadable(); i++) {
                    data.set(1 + i, buf.readVarInt());
                }
            } catch (Throwable ignored) {
            }
        }
        rebuild();
    }

    public ValoShopMenu(int windowId, Inventory playerInventory, ServerPlayer serverPlayer,
                        boolean clientPlaceholder) {
        super(ValoMenus.SHOP.get(), windowId);
        this.serverPlayer = serverPlayer;
        // data: 0=credits, 1..3=技能持有数
        this.data = new SimpleContainerData(4);
        addDataSlots(data);

        // 枪械 3x3
        for (int i = 0; i < GUN_COUNT; i++) {
            int col = i % 3;
            int row = i / 3;
            addSlot(new DisplaySlot(display, i,
                    GUN_X + col * STEP, GUN_Y + row * STEP));
        }
        // 护甲 2 格（竖向）
        for (int i = 0; i < ARMOR_COUNT; i++) {
            addSlot(new DisplaySlot(display, GUN_COUNT + i,
                    ARMOR_X, ARMOR_Y + i * STEP));
        }
        // 技能 3 格（横排）
        for (int i = 0; i < ABILITY_COUNT; i++) {
            addSlot(new DisplaySlot(display, GUN_COUNT + ARMOR_COUNT + i,
                    GUN_X + i * STEP, ABILITY_Y));
        }
        rebuild();
    }

    public int credits() {
        return data.get(0);
    }

    public String agent() {
        return syncedAgent;
    }

    public int ownedCharges(int abilityIndex) {
        if (abilityIndex < 0 || abilityIndex >= ABILITY_COUNT) {
            return 0;
        }
        return data.get(1 + abilityIndex);
    }

    private ValorantMap currentMap() {
        if (serverPlayer == null || !FPSMCore.initialized()) {
            return null;
        }
        for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
            if (map.checkGameHasPlayer(serverPlayer)) {
                return map;
            }
        }
        return null;
    }

    public List<ValoShop.Entry> guns() {
        return ValoShop.all();
    }

    public List<ValoShop.Entry> armors() {
        return ValoShop.allArmor();
    }

    /** 当前英雄的 3 个技能，包装成商品条目。首件签名技能免费，之后按价格。 */
    public List<ValoShop.Entry> abilities() {
        String agent = syncedAgent;
        ValorantMap map = currentMap();
        if (map != null && serverPlayer != null) {
            agent = map.agentOf(serverPlayer.getUUID());
        }
        List<ValoShop.Entry> out = new ArrayList<>();
        for (int i = 0; i < ABILITY_COUNT; i++) {
            String path = ValoLoadout.abilityPath(agent, i);
            if (path == null) {
                continue;
            }
            int owned = ownedCharges(i);
            int price;
            if (ValoLoadout.isFreeAbility(i) && owned == 0) {
                price = 0;      // 签名技能首件免费
            } else {
                price = ValoLoadout.abilityPrice(agent, i);
            }
            out.add(new ValoShop.Entry("ability_" + i, path, price, -1,
                    "valorant", path, 0));
        }
        return out;
    }

    /** 重建三个区的展示物品。 */
    public void rebuild() {
        // 先刷新余额与充能数据，供 abilities() 判断"首件免费"
        ValorantMap map = currentMap();
        if (serverPlayer != null && map != null) {
            data.set(0, map.getCredits(serverPlayer.getUUID()));
            for (int i = 0; i < ABILITY_COUNT; i++) {
                data.set(1 + i, map.chargeOf(serverPlayer.getUUID(), i));
            }
        }

        List<ValoShop.Entry> guns = guns();
        List<ValoShop.Entry> armors = armors();
        List<ValoShop.Entry> abilities = abilities();

        for (int i = 0; i < GUN_COUNT; i++) {
            display.setItem(i, i < guns.size()
                    ? ValoLoadout.gun(guns.get(i).namespace(), guns.get(i).path())
                    : ItemStack.EMPTY);
        }
        for (int i = 0; i < ARMOR_COUNT; i++) {
            // 护甲格不在容器里放物品，改由 Screen 画自定义图标
            display.setItem(GUN_COUNT + i, ItemStack.EMPTY);
        }
        for (int i = 0; i < ABILITY_COUNT; i++) {
            display.setItem(GUN_COUNT + ARMOR_COUNT + i, i < abilities.size()
                    ? ValoLoadout.ability(abilities.get(i).path())
                    : ItemStack.EMPTY);
        }
    }

    private static ItemStack armorIcon(int armorAmount) {
        var item = armorAmount >= 50
                ? net.minecraft.world.item.Items.DIAMOND_CHESTPLATE
                : net.minecraft.world.item.Items.IRON_CHESTPLATE;
        return new ItemStack(item);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (!(player instanceof ServerPlayer sp)) {
            return;
        }
        if (slotId < 0 || slotId >= TOTAL_SLOTS) {
            return;
        }
        ValorantMap map = currentMap();
        if (map == null) {
            sp.displayClientMessage(Component.literal("[Shop] 你不在 valorant 地图中"), true);
            return;
        }
        boolean right = button == 1;
        String msg;

        if (slotId < GUN_COUNT) {
            List<ValoShop.Entry> guns = guns();
            if (slotId >= guns.size()) {
                return;
            }
            ValoShop.Entry e = guns.get(slotId);
            msg = right ? map.refund(sp, e.key()) : map.buy(sp, e.key());
        } else if (slotId < GUN_COUNT + ARMOR_COUNT) {
            List<ValoShop.Entry> armors = armors();
            int idx = slotId - GUN_COUNT;
            if (idx >= armors.size()) {
                return;
            }
            ValoShop.Entry e = armors.get(idx);
            msg = right ? map.refundArmor(sp, e.key()) : map.buyArmor(sp, e.key());
        } else {
            List<ValoShop.Entry> abilities = abilities();
            int idx = slotId - GUN_COUNT - ARMOR_COUNT;
            if (idx >= abilities.size()) {
                return;
            }
            msg = right ? map.refundAbility(sp, idx) : map.buyAbility(sp, idx);
        }
        sp.displayClientMessage(Component.literal("[Shop] " + msg), true);
        rebuild();
        broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    private static class DisplaySlot extends Slot {
        DisplaySlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    /** 服务端打开界面，把当前英雄与技能充能同步给客户端。 */
    public static void open(ServerPlayer player) {
        String agent = "jett";
        int[] charges = new int[ABILITY_COUNT];
        if (FPSMCore.initialized()) {
            for (ValorantMap map : FPSMCore.getInstance().getMapByClass(ValorantMap.class)) {
                if (map.checkGameHasPlayer(player)) {
                    agent = map.agentOf(player.getUUID());
                    for (int i = 0; i < ABILITY_COUNT; i++) {
                        charges[i] = map.chargeOf(player.getUUID(), i);
                    }
                    break;
                }
            }
        }
        final String agentName = agent;
        NetworkHooks.openScreen(player, new SimpleMenuProvider(
                        (id, inv, p) -> new ValoShopMenu(id, inv, player, false),
                        Component.literal("Valorant 商店")),
                buf -> {
                    buf.writeUtf(agentName);
                    for (int c : charges) {
                        buf.writeVarInt(c);
                    }
                });
    }
}
