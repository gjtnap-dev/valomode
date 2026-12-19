package com.yg.valomode;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 商店界面：单页三区（枪械 / 护甲 / 技能），贴图渲染。 */
public class ValoShopScreen extends AbstractContainerScreen<ValoShopMenu> {

    private static final ResourceLocation TEX_BG =
            new ResourceLocation(ValoMode.MODID, "textures/gui/shop_bg.png");
    private static final ResourceLocation TEX_CELL =
            new ResourceLocation(ValoMode.MODID, "textures/gui/shop_cell.png");
    private static final ResourceLocation TEX_CELL_HOVER =
            new ResourceLocation(ValoMode.MODID, "textures/gui/shop_cell_hover.png");

    private static final int BG_W = 200;
    private static final int BG_H = 226;
    private static final int CELL_TEX = 28;
    private static final int CELL_DRAW = 28;

    private static final ResourceLocation TEX_HEADER =
            new ResourceLocation(ValoMode.MODID, "textures/gui/shop_header.png");

    private static final ResourceLocation TEX_ARMOR_LIGHT =
            new ResourceLocation(ValoMode.MODID, "textures/gui/armor_light.png");
    private static final ResourceLocation TEX_ARMOR_HEAVY =
            new ResourceLocation(ValoMode.MODID, "textures/gui/armor_heavy.png");
    private static final int ARMOR_TEX = 128;

    public ValoShopScreen(ValoShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = ValoShopMenu.GUI_W;
        this.imageHeight = ValoShopMenu.GUI_H;
        this.titleLabelX = -9999;
        this.titleLabelY = -9999;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        // 面板背景（贴图自带圆角、边框、分隔线）
        g.blit(TEX_BG, x, y, BG_W, BG_H, 0f, 0f, BG_W, BG_H, BG_W, BG_H);

        // 悬浮标题牌（骑在面板顶边上，不占内部空间）
        int tagW = 104;
        int tagH = 15;
        int tagX = x + (BG_W - tagW) / 2;
        int tagY = y - 12;
        g.blit(TEX_HEADER, tagX, tagY, tagW, tagH, 0, 0, 90, 14, 90, 14);
        // 顶边青色高光 + 左右暗边
        g.fill(tagX + 2, tagY, tagX + tagW - 2, tagY + 1, 0xFF56EBD6);
        g.fill(tagX, tagY, tagX + 1, tagY + tagH, 0xFF2E3746);
        g.fill(tagX + tagW - 1, tagY, tagX + tagW, tagY + tagH, 0xFF2E3746);

        int hovered = slotIndexAt(mouseX, mouseY);
        for (int i = 0; i < ValoShopMenu.TOTAL_SLOTS; i++) {
            int[] pos = slotPos(i);
            int sx = x + pos[0] - 3;
            int sy = y + pos[1] - 3;
            ResourceLocation tex = i == hovered ? TEX_CELL_HOVER : TEX_CELL;
            g.blit(tex, sx, sy, CELL_DRAW, CELL_DRAW, 0f, 0f, CELL_TEX, CELL_TEX, CELL_TEX, CELL_TEX);
        }
    }

    /** 第 index 个格子在 GUI 内的左上角坐标。 */
    private static int[] slotPos(int index) {
        if (index < ValoShopMenu.GUN_COUNT) {
            int col = index % 3;
            int row = index / 3;
            return new int[]{ValoShopMenu.GUN_X + col * ValoShopMenu.STEP,
                    ValoShopMenu.GUN_Y + row * ValoShopMenu.STEP};
        }
        if (index < ValoShopMenu.GUN_COUNT + ValoShopMenu.ARMOR_COUNT) {
            int i = index - ValoShopMenu.GUN_COUNT;
            return new int[]{ValoShopMenu.ARMOR_X,
                    ValoShopMenu.ARMOR_Y + i * ValoShopMenu.STEP};
        }
        int i = index - ValoShopMenu.GUN_COUNT - ValoShopMenu.ARMOR_COUNT;
        return new int[]{ValoShopMenu.GUN_X + i * ValoShopMenu.STEP,
                ValoShopMenu.ABILITY_Y};
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // 悬浮标题牌文字
        String title = "商 店";
        g.drawString(this.font, title,
                (imageWidth - this.font.width(title)) / 2, -9, 0xFFFFFFFF, false);

        // 区域标题（色条 + 文字 + 延伸线）
        sectionTitle(g, "枪械", ValoShopMenu.GUN_X - 4, 16, 0xFF6FD3F0,
                ValoShopMenu.ARMOR_X - 10);
        sectionTitle(g, "护甲", ValoShopMenu.ARMOR_X - 4, 16, 0xFFFFC247,
                imageWidth - 12);
        sectionTitle(g, "技能", ValoShopMenu.GUN_X - 4, 160, 0xFFB98CFF,
                imageWidth - 12);

        // 底部右侧：余额胶囊
        int hintY = imageHeight - 19;
        String credits = String.valueOf(menu.credits());
        int cw = this.font.width(credits);
        int pillW = cw + 22;
        int pillH = 14;
        int pillX = imageWidth - 12 - pillW;
        int pillY = hintY - 3;
        g.fill(pillX, pillY, pillX + pillW, pillY + pillH, 0xA010141C);
        g.fill(pillX, pillY, pillX + pillW, pillY + 1, 0xFF56EBD6);
        g.fill(pillX, pillY + pillH - 1, pillX + pillW, pillY + pillH, 0x30FFFFFF);
        g.fill(pillX, pillY, pillX + 1, pillY + pillH, 0xFF2E3746);
        g.fill(pillX + pillW - 1, pillY, pillX + pillW, pillY + pillH, 0xFF2E3746);
        // 金币图标
        int coinX = pillX + 5;
        int coinY = pillY + 4;
        g.fill(coinX + 1, coinY, coinX + 5, coinY + 6, 0xFFFFC247);
        g.fill(coinX, coinY + 1, coinX + 6, coinY + 5, 0xFFFFC247);
        g.fill(coinX + 2, coinY + 2, coinX + 4, coinY + 4, 0xFFB8860B);
        g.drawString(this.font, credits, coinX + 10, pillY + 3, 0xFFFFD966, false);
    }

    /** 区域标题：左侧竖色条 + 文字 + 右侧渐隐延伸线。 */
    private void sectionTitle(GuiGraphics g, String text, int x, int y,
                              int accent, int lineEndX) {
        int color = (accent & 0x00FFFFFF) | 0xFF000000;
        // 竖色条
        g.fill(x, y, x + 2, y + 9, color);
        // 文字
        g.drawString(this.font, text, x + 5, y + 1, 0xFFE6EAF2, false);
        // 延伸线
        int startX = x + 7 + this.font.width(text);
        if (startX < lineEndX) {
            g.fill(startX, y + 4, lineEndX, y + 5, 0x30FFFFFF);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);

        // 价格
        List<ValoShop.Entry> guns = menu.guns();
        List<ValoShop.Entry> armors = menu.armors();
        List<ValoShop.Entry> abilities = menu.abilities();

        for (int i = 0; i < guns.size() && i < ValoShopMenu.GUN_COUNT; i++) {
            drawPrice(g, i, guns.get(i).price());
        }
        for (int i = 0; i < armors.size() && i < ValoShopMenu.ARMOR_COUNT; i++) {
            // 护甲是竖排，价格画在格子右侧
            int[] pos = slotPos(ValoShopMenu.GUN_COUNT + i);
            g.drawString(this.font, String.valueOf(armors.get(i).price()),
                    leftPos + pos[0] + ValoShopMenu.CELL + 8, topPos + pos[1] + 7,
                    0xFFD966, false);
        }
        for (int i = 0; i < abilities.size() && i < ValoShopMenu.ABILITY_COUNT; i++) {
            int idx = ValoShopMenu.GUN_COUNT + ValoShopMenu.ARMOR_COUNT + i;
            drawPrice(g, idx, abilities.get(i).price());
        }

        // 护甲图标（容器里是空的，这里贴图绘制）
        for (int i = 0; i < armors.size() && i < ValoShopMenu.ARMOR_COUNT; i++) {
            int[] pos = slotPos(ValoShopMenu.GUN_COUNT + i);
            boolean heavy = armors.get(i).armorAmount() >= 50;
            ResourceLocation tex = heavy ? TEX_ARMOR_HEAVY : TEX_ARMOR_LIGHT;
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 0.88f);
            // 10 参数版：显示 20x20，采样整张 128x128
            g.blit(tex, leftPos + pos[0] + 1, topPos + pos[1] + 1, 20, 20,
                    0f, 0f, ARMOR_TEX, ARMOR_TEX, ARMOR_TEX, ARMOR_TEX);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        }

        // 悬停提示
        int idx = slotIndexAt(mouseX, mouseY);
        if (idx >= 0) {
            List<Component> lines = new ArrayList<>();
            if (idx < ValoShopMenu.GUN_COUNT && idx < guns.size()) {
                ValoShop.Entry e = guns.get(idx);
                lines.add(Component.literal(e.display()));
                lines.add(Component.literal(e.price() + " Credits"));
                lines.add(Component.literal("左键购买 · 右键退款"));
            } else if (idx < ValoShopMenu.GUN_COUNT + ValoShopMenu.ARMOR_COUNT) {
                int i = idx - ValoShopMenu.GUN_COUNT;
                if (i < armors.size()) {
                    ValoShop.Entry e = armors.get(i);
                    lines.add(Component.literal(e.display()));
                    lines.add(Component.literal("+" + e.armorAmount() + " 护甲"));
                    lines.add(Component.literal(e.price() + " Credits"));
                    lines.add(Component.literal("左键购买 · 右键退款（护甲满值时）"));
                }
            } else {
                int i = idx - ValoShopMenu.GUN_COUNT - ValoShopMenu.ARMOR_COUNT;
                if (i < abilities.size()) {
                    ValoShop.Entry e = abilities.get(i);
                    int owned = menu.ownedCharges(i);
                    int max = ValoLoadout.maxCharges(menu.agent(), i);
                    lines.add(Component.literal(
                            e.path().replace("_item", "").replace('_', ' ')));
                    lines.add(Component.literal("持有 " + owned + "/" + max));
                    lines.add(Component.literal(e.price() == 0 ? "免费" : e.price() + " Credits"));
                    lines.add(Component.literal("左键购买 · 右键退款"));
                }
            }
            if (!lines.isEmpty()) {
                g.renderTooltip(this.font, lines, Optional.empty(), mouseX, mouseY);
            }
        }
        this.renderTooltip(g, mouseX, mouseY);
    }

    private void drawPrice(GuiGraphics g, int slotIndex, int price) {
        int[] pos = slotPos(slotIndex);
        String text = price == 0 ? "免费" : String.valueOf(price);
        int color = price == 0 ? 0x7CE38B : 0xFFD966;
        int w = this.font.width(text);
        g.drawString(this.font, text,
                leftPos + pos[0] + 8 - w / 2,
                topPos + pos[1] + ValoShopMenu.CELL + 3,
                color, false);
    }

    private int slotIndexAt(int mouseX, int mouseY) {
        for (int i = 0; i < ValoShopMenu.TOTAL_SLOTS; i++) {
            int[] pos = slotPos(i);
            int sx = leftPos + pos[0];
            int sy = topPos + pos[1];
            if (mouseX >= sx && mouseX < sx + ValoShopMenu.CELL
                    && mouseY >= sy && mouseY < sy + ValoShopMenu.CELL) {
                return i;
            }
        }
        return -1;
    }
}
