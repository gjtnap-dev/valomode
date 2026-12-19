package com.yg.valomode;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * 比赛结束画面，分两页。
 *
 * <p>第 1 页只给结果：胜方 + 比分，紧凑不占满屏。
 * 第 2 页是本局战绩结算，按击杀排序。
 *
 * <p>切换方式：鼠标点击任意处、或按 空格 / 回车。
 */
public class ValoVictoryScreen extends Screen {

    /** 结果页尺寸。 */
    private static final int RESULT_W = 400;
    private static final int RESULT_H = 208;
    /** 战绩页尺寸。 */
    private static final int STATS_W = 460;
    private static final int STATS_H = 300;

    private final String winner;
    private final int atkScore;
    private final int defScore;

    /** 0 = 结果页，1 = 战绩页。 */
    private int page = 0;

    /** 入场动画计时。 */
    private long openTick = -1L;

    public ValoVictoryScreen(String winner, int atkScore, int defScore) {
        super(Component.literal("Match Result"));
        this.winner = winner == null ? "" : winner.toLowerCase();
        this.atkScore = atkScore;
        this.defScore = defScore;
    }

    private boolean attackerWin() {
        return "attackers".equals(winner) || "atk".equals(winner);
    }

    private boolean isDraw() {
        return "draw".equals(winner);
    }

    private int themeColor() {
        return isDraw() ? 0xFFAAB4C8 : (attackerWin() ? 0xFFFF7A7A : 0xFF56EBD6);
    }

    private int themeDim() {
        return isDraw() ? 0xFF3A4050 : (attackerWin() ? 0xFF5A2222 : 0xFF14443C);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (openTick < 0) {
            openTick = System.currentTimeMillis();
        }
        float t = Math.min(1f, (System.currentTimeMillis() - openTick) / 500f);
        float ease = 1f - (1f - t) * (1f - t);

        g.fill(0, 0, this.width, this.height, 0xE6060910);

        if (page == 0) {
            renderResult(g, ease);
        } else {
            renderStats(g, ease);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    // ------------------------------------------------------------- 结果页

    private void renderResult(GuiGraphics g, float ease) {
        int theme = themeColor();
        int px = (this.width - RESULT_W) / 2;
        int py = (int) (this.height / 2f - RESULT_H / 2f + (1f - ease) * 16f);

        drawPanel(g, px, py, RESULT_W, RESULT_H, theme);

        String sub = "MATCH COMPLETE";
        g.drawString(this.font, sub,
                px + (RESULT_W - this.font.width(sub)) / 2, py + 18, 0x7C8598, false);

        String title = isDraw() ? "DRAW"
                : (attackerWin() ? "ATTACKERS WIN" : "DEFENDERS WIN");
        float scale = 2.0f;
        while (this.font.width(title) * scale > RESULT_W - 40 && scale > 1.0f) {
            scale -= 0.1f;
        }
        drawCenteredScaled(g, title, px + RESULT_W / 2, py + 40, scale, theme);

        int cx = px + RESULT_W / 2;
        int atkColor = attackerWin() ? theme : 0xFF9AA3B4;
        int defColor = (!attackerWin() && !isDraw()) ? theme : 0xFF9AA3B4;
        drawCenteredScaled(g, String.valueOf(atkScore), cx - 46, py + 84, 2.2f, atkColor);
        drawCenteredScaled(g, ":", cx, py + 84, 2.2f, 0xFF565E70);
        drawCenteredScaled(g, String.valueOf(defScore), cx + 46, py + 84, 2.2f, defColor);

        int labelY = py + 118;
        g.drawString(this.font, "ATTACK", px + 40, labelY, 0xFFFF7A7A, false);
        String defLabel = "DEFEND";
        g.drawString(this.font, defLabel,
                px + RESULT_W - 40 - this.font.width(defLabel), labelY, 0xFF56EBD6, false);

        g.fill(px + 32, py + 140, px + RESULT_W - 32, py + 141, 0x40FFFFFF);

        // 点击提示（呼吸）
        long ms = System.currentTimeMillis();
        float pulse = 0.55f + 0.45f * Mth.sin(ms / 380f);
        int alpha = ((int) (pulse * 255) & 0xFF) << 24;
        String hint = "点击或按空格查看战绩";
        g.drawString(this.font, hint,
                px + (RESULT_W - this.font.width(hint)) / 2, py + 158, alpha | 0xC8CEE0, false);

        String esc = "ESC 关闭";
        g.drawString(this.font, esc,
                px + (RESULT_W - this.font.width(esc)) / 2, py + 178, 0x565E70, false);
    }

    // ------------------------------------------------------------- 战绩页

    private void renderStats(GuiGraphics g, float ease) {
        int theme = themeColor();
        int px = (this.width - STATS_W) / 2;
        int py = (int) (this.height / 2f - STATS_H / 2f + (1f - ease) * 16f);

        drawPanel(g, px, py, STATS_W, STATS_H, theme);

        String title = "本局战绩";
        drawCenteredScaled(g, title, px + STATS_W / 2, py + 16, 1.6f, theme);

        String scoreLine = "ATTACK " + atkScore + "  :  " + defScore + " DEFEND";
        g.drawString(this.font, scoreLine,
                px + (STATS_W - this.font.width(scoreLine)) / 2, py + 46, 0x8A93A8, false);

        g.fill(px + 24, py + 62, px + STATS_W - 24, py + 63, 0x40FFFFFF);

        drawStats(g, px, py + 72);

        long ms = System.currentTimeMillis();
        float pulse = 0.55f + 0.45f * Mth.sin(ms / 380f);
        int alpha = ((int) (pulse * 255) & 0xFF) << 24;
        String hint = "点击或按空格返回";
        g.drawString(this.font, hint,
                px + (STATS_W - this.font.width(hint)) / 2, py + STATS_H - 22, alpha | 0xC8CEE0, false);
    }

    private void drawStats(GuiGraphics g, int px, int topY) {
        ValoNetwork.ScoreboardPacket sb = ValoHud.scoreboard();
        List<ValoNetwork.BoardPlayer> all = new ArrayList<>();
        List<String> sides = new ArrayList<>();
        if (sb != null) {
            if (sb.atkPlayers() != null) {
                for (ValoNetwork.BoardPlayer p : sb.atkPlayers()) {
                    all.add(p);
                    sides.add("ATK");
                }
            }
            if (sb.defPlayers() != null) {
                for (ValoNetwork.BoardPlayer p : sb.defPlayers()) {
                    all.add(p);
                    sides.add("DEF");
                }
            }
        }
        if (all.isEmpty()) {
            g.drawString(this.font, "无统计数据", px + 32, topY, 0x565E70, false);
            return;
        }

        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            order.add(i);
        }
        order.sort((a, b) -> {
            ValoNetwork.BoardPlayer pa = all.get(a);
            ValoNetwork.BoardPlayer pb = all.get(b);
            if (pa.kills() != pb.kills()) {
                return pb.kills() - pa.kills();
            }
            return pb.damage() - pa.damage();
        });

        int nameX = px + 34;
        int sideX = px + 34 + 104;
        int kdX = px + 34 + 146;
        int dmgX = px + STATS_W - 34 - 50;

        g.drawString(this.font, "玩家", nameX, topY, 0x6A7288, false);
        g.drawString(this.font, "阵营", sideX, topY, 0x6A7288, false);
        g.drawString(this.font, "K / D", kdX, topY, 0x6A7288, false);
        g.drawString(this.font, "伤害", dmgX, topY, 0x6A7288, false);

        int rowY = topY + 14;
        int limit = Math.min(order.size(), 10);
        for (int i = 0; i < limit; i++) {
            int idx = order.get(i);
            ValoNetwork.BoardPlayer p = all.get(idx);
            boolean atk = "ATK".equals(sides.get(idx));
            int sideColor = atk ? 0xFFFF7A7A : 0xFF56EBD6;

            g.fill(nameX - 6, rowY + 2, nameX - 4, rowY + 9, sideColor);
            g.drawString(this.font, p.name(), nameX, rowY + 1, 0xFFE6EAF2, false);
            g.drawString(this.font, atk ? "ATK" : "DEF", sideX, rowY + 1, sideColor, false);
            g.drawString(this.font, p.kills() + " / " + p.deaths(), kdX, rowY + 1,
                    p.kills() > p.deaths() ? 0xFF9ED8 : 0xB9C2D2, false);
            String dmg = String.valueOf(p.damage());
            g.drawString(this.font, dmg, dmgX + (50 - this.font.width(dmg)) / 2,
                    rowY + 1, 0xFFD8BE6A, false);
            rowY += 13;
        }
    }

    // ------------------------------------------------------------- 公共

    private void drawPanel(GuiGraphics g, int px, int py, int w, int h, int theme) {
        int dim = themeDim();
        g.fill(px - 3, py - 3, px + w + 3, py + h + 3, 0x18FFFFFF);
        g.fill(px - 1, py - 1, px + w + 1, py + h + 1, 0x30FFFFFF);
        g.fill(px, py, px + w, py + h, 0xF210141C);
        g.fill(px, py, px + w, py + 3, theme);
        g.fill(px, py + h - 3, px + w, py + h, dim);
        g.fill(px, py, px + 1, py + h, 0x55FFFFFF);
        g.fill(px + w - 1, py, px + w, py + h, 0x55FFFFFF);
    }

    private void drawCenteredScaled(GuiGraphics g, String text, int centerX, int topY,
                                    float scale, int color) {
        int w = this.font.width(text);
        g.pose().pushPose();
        g.pose().translate(centerX, topY, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(this.font, text, -(int) (w / 2f), 0, color, true);
        g.pose().popPose();
    }

    // ------------------------------------------------------------- 交互

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            page = 1 - page;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_SPACE
                || keyCode == GLFW.GLFW_KEY_ENTER
                || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            page = 1 - page;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }
}
