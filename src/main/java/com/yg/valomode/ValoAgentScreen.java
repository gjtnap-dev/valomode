package com.yg.valomode;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 英雄选择界面。
 *
 * <p>5 张 84x120 卡片横排，每张显示英雄名、主题色条与 3 个技能图标，点击即选。
 */
public class ValoAgentScreen extends Screen {

    private static final ResourceLocation TEX_CARD =
            new ResourceLocation(ValoMode.MODID, "textures/gui/agent_card.png");
    private static final ResourceLocation TEX_CARD_HOVER =
            new ResourceLocation(ValoMode.MODID, "textures/gui/agent_card_hover.png");
    private static final ResourceLocation TEX_CARD_SEL =
            new ResourceLocation(ValoMode.MODID, "textures/gui/agent_card_selected.png");

    private static final int CARD_W = 84;
    private static final int CARD_H = 120;
    private static final int GAP = 10;

    /** 每张卡片顶部主题色条（按英雄区分）。 */
    private static final Map<String, Integer> AGENT_COLOR = Map.of(
            "jett", 0xFF6FD3F0,
            "phoenix", 0xFFFF9A3C,
            "sage", 0xFF56EBD6,
            "raze", 0xFFFFC247,
            "clove", 0xFFB98CFF);

    private final List<String> agents = new ArrayList<>(ValoLoadout.AGENTS.keySet());
    private String currentAgent = "jett";
    private int hovered = -1;

    /** 入场动画起点。 */
    private long openTick = -1L;

    public ValoAgentScreen(String currentAgent) {
        super(Component.literal("选择英雄"));
        if (currentAgent != null) {
            this.currentAgent = currentAgent;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (openTick < 0) {
            openTick = System.currentTimeMillis();
        }
        float t = Math.min(1f, (System.currentTimeMillis() - openTick) / 320f);
        float ease = 1f - (1f - t) * (1f - t);

        this.renderBackground(g);

        int totalW = agents.size() * CARD_W + (agents.size() - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int baseY = this.height / 2 - CARD_H / 2;

        // 标题区
        Component title = Component.literal("选择英雄");
        int tw = this.font.width(title);
        g.drawString(this.font, title,
                (this.width - tw) / 2, baseY - 34, 0xFFFFFF, true);
        // 标题下装饰线
        g.fill(this.width / 2 - 46, baseY - 22, this.width / 2 + 46, baseY - 21, 0x8056EBD6);

        Component hint = Component.literal("点击卡片选择");
        g.drawString(this.font, hint,
                (this.width - this.font.width(hint)) / 2, baseY - 16, 0x8A93A8, false);

        hovered = -1;
        for (int i = 0; i < agents.size(); i++) {
            String agent = agents.get(i);
            int cx = startX + i * (CARD_W + GAP);
            // 逐张卡片错开入场
            float stagger = Math.max(0f, Math.min(1f, ease - i * 0.06f)) / Math.max(0.01f, 1f - i * 0.06f);
            int cy = (int) (baseY + (1f - stagger) * 14f);
            boolean isHover = mouseX >= cx && mouseX < cx + CARD_W
                    && mouseY >= cy && mouseY < cy + CARD_H;
            if (isHover) {
                hovered = i;
            }
            boolean selected = agent.equals(currentAgent);

            drawCard(g, cx, cy, isHover, selected, agent);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawCard(GuiGraphics g, int x, int y, boolean hover, boolean selected, String agent) {
        int accent = AGENT_COLOR.getOrDefault(agent, 0xFF56EBD6);

        // 悬停时给一层淡光晕
        if (hover && !selected) {
            g.fill(x - 2, y - 2, x + CARD_W + 2, y + CARD_H + 2, 0x28FFFFFF);
        }

        // 卡片底（原尺寸贴图，不拉伸）
        ResourceLocation tex = selected ? TEX_CARD_SEL : (hover ? TEX_CARD_HOVER : TEX_CARD);
        g.blit(tex, x, y, CARD_W, CARD_H, 0, 0, CARD_W, CARD_H, CARD_W, CARD_H);

        // 顶部主题色条
        g.fill(x + 1, y, x + CARD_W - 1, y + 3, accent);

        // 英雄名
        String name = agent.toUpperCase();
        int nw = this.font.width(name);
        g.drawString(this.font, name,
                x + (CARD_W - nw) / 2, y + 12,
                selected ? accent : 0xFFFFFFFF, false);

        // 名字下的短装饰线
        g.fill(x + CARD_W / 2 - 10, y + 22, x + CARD_W / 2 + 10, y + 23, (accent & 0x00FFFFFF) | 0x60000000);

        // 3 个技能格子（18x18，居中竖排）
        int cell = 18;
        int cellX = x + (CARD_W - cell) / 2;
        for (int k = 0; k < ValoLoadout.ABILITY_COUNT; k++) {
            int cellY = y + 26 + k * 21;
            // 格子底
            g.fill(cellX, cellY, cellX + cell, cellY + cell, 0x50000000);
            g.fill(cellX, cellY, cellX + cell, cellY + 1, 0x30FFFFFF);
            g.fill(cellX, cellY + cell - 1, cellX + cell, cellY + cell, 0x20000000);

            String path = ValoLoadout.abilityPath(agent, k);
            if (path == null) {
                continue;
            }
            ItemStack stack = ValoLoadout.ability(path);
            if (stack.isEmpty()) {
                continue;
            }
            g.renderItem(stack, cellX + 1, cellY + 1);
        }

        // 底部状态文字
        String status = selected ? "已选择" : "点击选择";
        int sw = this.font.width(status);
        g.drawString(this.font, status,
                x + (CARD_W - sw) / 2, y + CARD_H - 22,
                selected ? accent : (hover ? 0xC8CDD8 : 0x7A8296), false);

        // 选中标记：右下角小圆点
        if (selected) {
            g.fill(x + CARD_W - 10, y + CARD_H - 12, x + CARD_W - 6, y + CARD_H - 8, accent);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (hovered >= 0 && hovered < agents.size()) {
            String agent = agents.get(hovered);
            try {
                ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.SetAgentPacket(agent));
            } catch (Throwable t) {
                ValoMode.LOG.debug("[ValoAgentScreen] send failed", t);
            }
            this.onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
