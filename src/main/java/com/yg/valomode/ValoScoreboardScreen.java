package com.yg.valomode;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

/**
 * Tab 记分板。
 *
 * <p>显示：比分、回合、阶段、双方存活人数，以及两队每名玩家的
 * 击杀 / 死亡 / 大招点数 / 经济 / 存活状态。
 *
 * <p>绘制入口是静态的 {@link #drawOverlay}，由 HUD 每帧直接调用。
 * 之所以不用 {@code Screen}：
 * 原先靠 {@code setScreen} 开关，Screen 每帧重建会把底层画面推来推去，
 * 表现为整块记分板不停闪烁。改成 HUD 叠层后画面完全稳定，
 * 也不影响游戏输入。
 *
 * <p>面板完全用代码绘制，不依赖贴图，任意 GUI 缩放下都不会变形。
 */
public class ValoScoreboardScreen extends Screen {

    private static final int PANEL_W = 480;
    private static final int HEADER_H = 44;
    private static final int ROW_H = 18;
    private static final int MIN_PANEL_H = 200;

    /** 英雄主题色，用于名字前的色块。 */
    private static final Map<String, Integer> AGENT_COLOR = Map.of(
            "jett", 0xFF6FD3F0,
            "phoenix", 0xFFFF9A3C,
            "sage", 0xFF56EBD6,
            "raze", 0xFFFFC247,
            "clove", 0xFFB98CFF);

    /** 计分板文字颜色：两队都用蓝系，靠亮度区分。 */
    private static final int ATK_TEXT = 0xFF7FC4FF;
    private static final int DEF_TEXT = 0xFF4A9FE0;

    public ValoScoreboardScreen() {
        super(Component.literal("Scoreboard"));
    }

    /** 兼容旧入口：Screen 形式也画同一套内容。 */
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        drawOverlay(g, Minecraft.getInstance());
        super.render(g, mouseX, mouseY, partialTick);
    }

    /**
     * HUD 叠层绘制。Tab 按住时由 {@code ValoHud} 每帧调用。
     *
     * @param g  绘制上下文
     * @param mc 客户端实例，用于取字体与 GUI 缩放后的宽高
     */
    /**
     * HUD 叠层绘制。Tab 按住时由 {@code ValoHud} 每帧调用。
     *
     * <p>设计取舍：只留玩家名与 K/D，背景完全透明，
     * 文字用蓝色。比分、回合、阶段、大招、经济都不再出现 ——
     * 那些信息在 HUD 其他位置已经有，叠在一起只会嗨杂。
     */
    public static void drawOverlay(GuiGraphics g, Minecraft mc) {
        Font font = mc.font;
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        ValoNetwork.ScoreboardPacket data = ValoHud.scoreboard();
        if (data == null) {
            return;
        }

        List<ValoNetwork.BoardPlayer> atk = data.atkPlayers() == null
                ? List.of() : data.atkPlayers();
        List<ValoNetwork.BoardPlayer> def = data.defPlayers() == null
                ? List.of() : data.defPlayers();

        int rows = Math.max(1, Math.max(atk.size(), def.size()));
        int colW = 132;
        int gap = 26;
        int totalW = colW * 2 + gap + 24;
        int panelH = 18 + rows * 14 + 12;

        int px = (width - totalW) / 2;
        int py = (height - panelH) / 2;

        // ---- 线框背景：只画边，不填色 ----
        int border = 0x707FC4FF;
        int borderDim = 0x307FC4FF;
        // 外框（双线，提升立体感）
        g.fill(px, py, px + totalW, py + 1, border);
        g.fill(px, py + panelH - 1, px + totalW, py + panelH, border);
        g.fill(px, py, px + 1, py + panelH, border);
        g.fill(px + totalW - 1, py, px + totalW, py + panelH, border);
        // 内衬线
        g.fill(px + 2, py + 2, px + totalW - 2, py + 3, borderDim);
        g.fill(px + 2, py + panelH - 3, px + totalW - 2, py + panelH - 2, borderDim);
        g.fill(px + 2, py + 2, px + 3, py + panelH - 2, borderDim);
        g.fill(px + totalW - 3, py + 2, px + totalW - 2, py + panelH - 2, borderDim);

        // 四角短饰线
        int accent = 0xC0A8DAFF;
        int armLen = 12;
        g.fill(px, py, px + armLen, py + 2, accent);
        g.fill(px, py, px + 2, py + armLen, accent);
        g.fill(px + totalW - armLen, py, px + totalW, py + 2, accent);
        g.fill(px + totalW - 2, py, px + totalW, py + armLen, accent);
        g.fill(px, py + panelH - 2, px + armLen, py + panelH, accent);
        g.fill(px, py + panelH - armLen, px + 2, py + panelH, accent);
        g.fill(px + totalW - armLen, py + panelH - 2, px + totalW, py + panelH, accent);
        g.fill(px + totalW - 2, py + panelH - armLen, px + totalW, py + panelH, accent);

        int headerY = py + 8;
        int innerX = px + 12;
        drawTeam(g, font, atk, innerX, headerY, colW, rows, ATK_TEXT);
        drawTeam(g, font, def, innerX + colW + gap, headerY, colW, rows, DEF_TEXT);

        // 中间竖分隔线
        int midX = innerX + colW + gap / 2;
        g.fill(midX, py + 6, midX + 1, py + panelH - 6, 0x307FC4FF);
    }

    /** 一个队列：只有名字与 K/D，无背景。 */
    private static void drawTeam(GuiGraphics g, Font font, List<ValoNetwork.BoardPlayer> players,
                                 int x, int y, int colW, int rows, int color) {
        int ry = y;
        if (players.isEmpty()) {
            g.drawString(font, "—", x, ry, 0x60A8C8, false);
            return;
        }
        for (ValoNetwork.BoardPlayer p : players) {
            boolean dead = !p.alive();
            int textColor = dead ? 0x70486070 : color;

            String name = p.name();
            g.drawString(font, name, x, ry, textColor, true);

            String kd = p.kills() + " / " + p.deaths();
            g.drawString(font, kd, x + colW - 8 - font.width(kd), ry, textColor, true);

            ry += 14;
        }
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
