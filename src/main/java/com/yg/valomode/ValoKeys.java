package com.yg.valomode;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * 技能快捷键：C / Q / E 分别对应第 1~3 个技能。
 *
 * <p>按下后向服务端发送使用请求，由服务端切槽并触发技能使用。
 */
@Mod.EventBusSubscriber(modid = ValoMode.MODID, value = Dist.CLIENT)
public final class ValoKeys {

    public static final KeyMapping ABILITY_1 = new KeyMapping(
            "key.valomode.ability1", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.valomode.category");
    public static final KeyMapping ABILITY_2 = new KeyMapping(
            "key.valomode.ability2", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Q, "key.valomode.category");
    public static final KeyMapping ABILITY_3 = new KeyMapping(
            "key.valomode.ability3", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_E, "key.valomode.category");
    /** 大招（第 4 格，满点可用）。 */
    public static final KeyMapping ABILITY_4 = new KeyMapping(
            "key.valomode.ability4", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.valomode.category");
    /** 点按拿出 Spike · 长按下包/拆包（默认 4）。 */
    public static final KeyMapping SPIKE_KEY = new KeyMapping(
            "key.valomode.spike", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_4, "key.valomode.category");
    /** 按住吸取能量球（默认 F）。 */
    public static final KeyMapping ORB_ABSORB = new KeyMapping(
            "key.valomode.orb", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, "key.valomode.category");
    /** Tab 记分板（按住显示）。 */
    public static final KeyMapping SCOREBOARD = new KeyMapping(
            "key.valomode.scoreboard", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_TAB, "key.valomode.category");
    /** 观战：切到上一个队友（死亡后生效）。 */
    public static final KeyMapping SPECTATE_PREV = new KeyMapping(
            "key.valomode.spectate_prev", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT, "key.valomode.category");
    /** 观战：切到下一个队友（死亡后生效）。 */
    public static final KeyMapping SPECTATE_NEXT = new KeyMapping(
            "key.valomode.spectate_next", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT, "key.valomode.category");
    /** 打开商店（仅购买阶段生效）。 */
    public static final KeyMapping SHOP = new KeyMapping(
            "key.valomode.shop", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.valomode.category");

    private ValoKeys() {
    }

    @Mod.EventBusSubscriber(modid = ValoMode.MODID, value = Dist.CLIENT,
            bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
            event.register(ABILITY_1);
            event.register(ABILITY_2);
            event.register(ABILITY_3);
            event.register(ABILITY_4);
            event.register(SPIKE_KEY);
            event.register(ORB_ABSORB);
            event.register(SCOREBOARD);
            event.register(SPECTATE_PREV);
            event.register(SPECTATE_NEXT);
            event.register(SHOP);
            ValoMode.LOG.info("[ValoMode] ability keys (C/Q/E), ult (X), spike (4), orb (F), shop (B)");
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            lastJumpHeld = false;
            return;
        }
        // 跳跃键状态上报（用于 Jett 缓降），只在变化时发
        boolean held = mc.options.keyJump.isDown();
        if (held != lastJumpHeld) {
            lastJumpHeld = held;
            try {
                ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.DriftPacket(held));
            } catch (Throwable ignored) {
            }
        }

        // Tab 记分板：按住显示，松开关闭。
        // 只改 HUD 的显隐标志，不再 setScreen ——
        // 之前用 Screen 每帧重建会把底层画面推来推去，表现为整块闪烁。
        if (ValoHud.isInMatchPublic()) {
            ValoHud.setScoreboardVisible(SCOREBOARD.isDown());
        } else {
            ValoHud.setScoreboardVisible(false);
        }

        // 观战切换：死亡后（旁观状态）才响应
        if (mc.player.isSpectator()) {
            while (SPECTATE_PREV.consumeClick()) {
                sendSpectate(-1);
            }
            while (SPECTATE_NEXT.consumeClick()) {
                sendSpectate(1);
            }
            return;
        }

        if (mc.screen != null) {
            return;
        }
        while (ABILITY_1.consumeClick()) {
            send(0);
        }
        while (ABILITY_2.consumeClick()) {
            send(1);
        }
        while (ABILITY_3.consumeClick()) {
            send(2);
        }
        while (ABILITY_4.consumeClick()) {
            send(ValoLoadout.ULT_INDEX);
        }
        while (SHOP.consumeClick()) {
            openShop();
        }
        tickSpikeKey(mc);
        tickOrbKey(mc);
    }

    // ---- Spike：点按拿出、长按交互 ----

    /** 长按阈值（毫秒）。 */
    private static final long LONG_PRESS_MS = 220L;

    private static boolean spikeHolding = false;
    private static long spikePressAt = 0L;
    private static boolean spikeLongFired = false;
    private static boolean orbHolding = false;

    private static void tickSpikeKey(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        boolean down = SPIKE_KEY.isDown();
        long now = System.currentTimeMillis();

        if (down) {
            if (spikePressAt == 0L) {
                spikePressAt = now;
                spikeLongFired = false;
            } else if (!spikeLongFired && now - spikePressAt >= LONG_PRESS_MS) {
                spikeLongFired = true;
                setSpikeHolding(true);
            }
        } else {
            if (spikeLongFired) {
                setSpikeHolding(false);
            }
            spikePressAt = 0L;
            spikeLongFired = false;
        }
        // 注意：点按切换快捷栏由原版 hotbar 键负责
        // （已将 hotbar.5~8 改绑到数字 1~4），这里只做长按检测。
    }

    private static void setSpikeHolding(boolean holding) {
        if (spikeHolding == holding) {
            return;
        }
        spikeHolding = holding;
        try {
            ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.SpikeHoldPacket(holding));
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoKeys] spike hold send failed", t);
        }
    }

    private static void tickOrbKey(Minecraft mc) {
        boolean down = mc.player != null && ORB_ABSORB.isDown() && mc.screen == null;
        if (down == orbHolding) {
            return;
        }
        orbHolding = down;
        try {
            ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.OrbHoldPacket(down));
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoKeys] orb hold send failed", t);
        }
    }

    /** 客户端记住当前英雄名，用于界面高亮。 */
    public static volatile String currentAgent = "jett";

    private static boolean lastJumpHeld = false;

    private static void openShop() {
        try {
            ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.OpenShopPacket());
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoKeys] open shop send failed", t);
        }
    }

    private static void sendSpectate(int dir) {
        try {
            ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.SpectateSwitchPacket(dir));
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoKeys] spectate switch send failed", t);
        }
    }

    private static void send(int index) {
        try {
            ValoNetwork.CHANNEL.sendToServer(new ValoNetwork.UseAbilityPacket(index));
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoKeys] send failed", t);
        }
    }
}
