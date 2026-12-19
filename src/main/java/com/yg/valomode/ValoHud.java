package com.yg.valomode;
import java.util.UUID;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 自定义 HUD（贴图版）。
 *
 * <ul>
 *   <li>隐藏原版血条、护甲条、饥饿条、经验条、快捷栏、Tab 列表</li>
 *   <li>右侧竖排武器格，未选中淡化，Spike 格常亮</li>
 *   <li>底部横条：护甲 / 血量 / 技能充能</li>
 *   <li>按住 Tab 显示自定义记分板</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = ValoMode.MODID, value = Dist.CLIENT)
public final class ValoHud {

    // ---- 贴图 ----
    private static final ResourceLocation TEX_BAR =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_bar.png");
    private static final ResourceLocation TEX_CELL =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_cell.png");
    private static final ResourceLocation TEX_CELL_ACTIVE =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_cell_active.png");
    private static final ResourceLocation TEX_CELL_SPIKE =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_cell_spike.png");
    private static final ResourceLocation TEX_ARMOR_FRAME =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_armor_frame.png");
    private static final ResourceLocation TEX_ABILITY_BG =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_ability_bg.png");
    private static final ResourceLocation TEX_ABILITY_EMPTY =
            new ResourceLocation(ValoMode.MODID, "textures/gui/hud_ability_empty.png");

    private static final int BAR_TEX_W = 240;
    private static final int BAR_TEX_H = 40;
    private static final int CELL_TEX = 28;
    private static final int ARMOR_TEX = 128;
    private static final int ABILITY_TEX = 20;

    private static volatile boolean inMatch = false;
    private static volatile int clientArmor = 0;
    private static volatile int clientArmorTier = 0;
    /** 大招点数与上限（服务端同步）。 */
    private static volatile int clientUltPoints = 0;
    private static volatile int clientUltMax = 7;
    /** 服务端要求强制下蹲（吸取 / 下包 / 拆包）。 */
    private static volatile boolean forceCrouch = false;

    /** 敌人 UUID 集合（服务端同步）。 */
    private static volatile java.util.Set<UUID> enemies = java.util.Set.of();
    /** 敌人名字集合（双保险：UUID 对不上时用名字判断）。 */
    private static volatile java.util.Set<String> enemyNames = java.util.Set.of();
    /** 是否收到过敌人列表。 */
    private static volatile boolean enemiesSynced = false;

    /** 自己是否为攻方（服务端同步）。 */
    private static volatile boolean clientAttacker = true;

    /** 服务端同步的 Tab 记分板数据。 */
    private static volatile ValoNetwork.ScoreboardPacket scoreboard = null;

    /** Tab 记分板是否显示。由按键层控制，HUD 每帧读取。 */
    private static volatile boolean scoreboardVisible = false;

    public static void setScoreboardVisible(boolean visible) {
        scoreboardVisible = visible;
    }

    public static boolean isScoreboardVisible() {
        return scoreboardVisible;
    }

    private static final int[] RIGHT_SLOTS = {
            ValoLoadout.SLOT_RIFLE,
            ValoLoadout.SLOT_PISTOL,
            ValoLoadout.SLOT_KNIFE,
            ValoLoadout.SLOT_SPIKE
    };

    private static final int CELL = 24;
    private static final int GAP = 6;
    private static final int RIGHT_MARGIN = 12;
    private static final float DIM_ALPHA = 0.35f;

    private static final int BAR_W = 240;
    private static final int BAR_H = 40;
    private static final int ABILITY_CELL = 20;

    private ValoHud() {
    }

    /**
     * 关闭玩家头顶名牌，避免隔墙透视看到敌人名字。
     *
     * <p>Valorant 不显示头顶名字，靠轮廓和声音辨认。
     */
    @SubscribeEvent
    public static void onRenderNameTag(net.minecraftforge.client.event.RenderNameTagEvent event) {
        if (!inMatch) {
            return;
        }
        try {
            // RenderNameTagEvent 在 1.20.1 不可取消，只能把名字置空。
            // 空字符串时原版 EntityRenderer 会直接跳过渲染。
            event.setContent(net.minecraft.network.chat.Component.empty());
        } catch (Throwable t) {
            ValoMode.LOG.debug("[ValoHud] name tag hide failed", t);
        }
    }

    /** 原版脚步声的音量倍数（仅比赛中生效）。 */
    private static final float STEP_BOOST = 12.0f;

    /**
     * 把原版脚步声放大，不引入新音效。
     *
     * <p>只处理玩家声道（{@link SoundSource#PLAYERS}）且路径含 "step" 的音效，
     * 用原坐标重建 {@link SimpleSoundInstance}，保持 3D 定位不变。
     */
    @SubscribeEvent
    public static void onPlaySound(net.minecraftforge.client.event.sound.PlaySoundEvent event) {
        if (!inMatch) {
            return;
        }
        try {
            net.minecraft.client.resources.sounds.SoundInstance sound = event.getSound();
            if (sound == null || sound.getSource() != SoundSource.PLAYERS) {
                return;
            }
            net.minecraft.resources.ResourceLocation loc = sound.getLocation();
            if (loc == null || !loc.getPath().contains("step")) {
                return;
            }
            event.setSound(new net.minecraft.client.resources.sounds.SimpleSoundInstance(
                    loc, sound.getSource(),
                    sound.getVolume() * STEP_BOOST, sound.getPitch(),
                    net.minecraft.util.RandomSource.create(),
                    false, 0,
                    sound.getAttenuation(),
                    sound.getX(), sound.getY(), sound.getZ(),
                    sound.isRelative()));
        } catch (Throwable ignored) {
        }
    }

    /** 保存服务端推送的 Tab 记分板。 */
    public static void setScoreboard(ValoNetwork.ScoreboardPacket packet) {
        scoreboard = packet;
    }

    /** 取当前记分板数据（可能为 null）。 */
    public static ValoNetwork.ScoreboardPacket scoreboard() {
        return scoreboard;
    }

    /** 同步自己的阵营。 */
    public static void setClientAttacker(boolean attacker) {
        clientAttacker = attacker;
    }

    /** 自己是否为攻方。 */
    public static boolean isClientAttacker() {
        return clientAttacker;
    }

    /** 同步敌人列表。 */
    public static void setEnemies(java.util.List<UUID> list, java.util.List<String> names) {
        enemies = list == null ? java.util.Set.of() : java.util.Set.copyOf(list);
        enemyNames = names == null ? java.util.Set.of() : java.util.Set.copyOf(names);
        enemiesSynced = true;
    }

    /** 某个 UUID 是否是敌人。 */
    public static boolean isEnemy(UUID id) {
        return enemies.contains(id);
    }

    /** 按 UUID 或名字判断是否与敌人（任一命中即可）。 */
    public static boolean isEnemy(net.minecraft.world.entity.player.Player p) {
        if (p == null) {
            return false;
        }
        if (enemies.contains(p.getUUID())) {
            return true;
        }
        String name = p.getGameProfile().getName();
        return name != null && enemyNames.contains(name);
    }

    /** 是否已经收到过敌人列表（用于判断是否需要回退策略）。 */
    public static boolean hasEnemyData() {
        return enemiesSynced;
    }

    /** 敌人数量（调试用）。 */
    public static int enemyCount() {
        return enemies.size();
    }

    /** 设置是否强制下蹲。 */
    public static void setForceCrouch(boolean value) {
        forceCrouch = value;
    }

    /** 每 tick 强制 pose：本地玩家的 pose 会被输入重算，所以需要反复设。 */
    @SubscribeEvent
    public static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) {
            return;
        }
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (!forceCrouch) {
            return;
        }
        try {
            mc.player.input.shiftKeyDown = true;
            mc.player.setShiftKeyDown(true);
            if (mc.player.getPose() != net.minecraft.world.entity.Pose.CROUCHING) {
                mc.player.setPose(net.minecraft.world.entity.Pose.CROUCHING);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 对外只读：是否处于比赛 HUD 模式。 */
    public static boolean isInMatchPublic() {
        return inMatch;
    }

    public static void setInMatch(boolean value) {
        inMatch = value;
        if (!value) {
            clientArmor = 0;
            clientArmorTier = 0;
            clientUltPoints = 0;
            forceCrouch = false;
            enemies = java.util.Set.of();
            enemyNames = java.util.Set.of();
            enemiesSynced = false;
        }
    }

    /** 同步大招点数。 */
    public static void setClientUlt(int points, int max) {
        clientUltPoints = Math.max(0, points);
        clientUltMax = Math.max(1, max);
    }

    public static void setClientArmor(int armor, int tier, String agent) {
        clientArmor = armor;
        clientArmorTier = tier;
        if (armor <= 0) {
            clientArmorTier = 0;
        }
        if (agent != null && !agent.isEmpty()) {
            ValoKeys.currentAgent = agent;
        }
    }

    @SubscribeEvent
    public static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        if (!inMatch) {
            return;
        }
        ResourceLocation id = event.getOverlay().id();
        // 屏蔽原版 Tab 玩家列表（改用自定义记分板）
        if (id.equals(VanillaGuiOverlay.PLAYER_LIST.id())) {
            event.setCanceled(true);
            return;
        }
        if (id.equals(VanillaGuiOverlay.HOTBAR.id())
                || id.equals(VanillaGuiOverlay.PLAYER_HEALTH.id())
                || id.equals(VanillaGuiOverlay.ARMOR_LEVEL.id())
                || id.equals(VanillaGuiOverlay.FOOD_LEVEL.id())
                || id.equals(VanillaGuiOverlay.EXPERIENCE_BAR.id())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!inMatch) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        // 决定 HUD 的数据来源：
        //   活着          → 自己
        //   已死亡 + 有队友视角 → 队友
        //   已死亡 + 无队友视角 → 不显示任何 HUD
        Player target = resolveHudTarget(mc);
        if (target == null) {
            return;
        }
        boolean watching = target != mc.player;
        if (!watching) {
            enforceSlotLock(mc);
        }

        GuiGraphics g = event.getGuiGraphics();
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        drawWeaponColumn(g, target, width, height);
        drawBottomBar(g, mc, target, width, height);

        // ---- 观战提示 ----
        if (watching) {
            drawSpectateBanner(g, mc, target, width);
        }

        // ---- Tab 记分板（HUD 叠层，避免 Screen 重建导致闪烁） ----
        if (scoreboardVisible) {
            ValoScoreboardScreen.drawOverlay(g, mc);
        }
    }

    /**
     * 观战提示条：顶部居中显示「正在观战：XXX」与切换方式。
     *
     * <p>之前只能用 ←/→ 切换却没有任何提示，
     * 玩家死亡后不知道自己处于什么状态。
     */
    private static void drawSpectateBanner(GuiGraphics g, Minecraft mc, Player target, int width) {
        String name = target.getName().getString();
        String line1 = "正在观战: " + name;
        String line2 = "← / → 切换队友";

        int w1 = mc.font.width(line1);
        int w2 = mc.font.width(line2);
        int boxW = Math.max(w1, w2) + 24;
        int boxH = 32;
        int x = (width - boxW) / 2;
        int y = 14;

        g.fill(x, y, x + boxW, y + boxH, 0xC0080B12);
        g.fill(x, y, x + boxW, y + 1, 0xFF56EBD6);
        g.fill(x, y + boxH - 1, x + boxW, y + boxH, 0x40FFFFFF);

        g.drawString(mc.font, line1, x + (boxW - w1) / 2, y + 6, 0xFFE6EAF2, true);
        g.drawString(mc.font, line2, x + (boxW - w2) / 2, y + 18, 0x8A93A8, false);
    }

    /**
     * 选出 HUD 应该显示谁的数值。
     *
     * @return 目标玩家；返回 {@code null} 表示完全不显示 HUD
     */
    private static Player resolveHudTarget(Minecraft mc) {
        Player self = mc.player;
        if (self == null) {
            return null;
        }
        // 自己活着：显示自己的
        if (self.isAlive() && !self.isSpectator()) {
            return self;
        }
        // 已死亡/旁观：看相机对准的是谁
        net.minecraft.world.entity.Entity cam = mc.getCameraEntity();
        if (cam instanceof Player mate && mate != self && mate.isAlive()
                && !mate.isSpectator()) {
            return mate;
        }
        // 没有队友视角 → 隐藏 HUD
        return null;
    }

    private static boolean isAllowedSlot(Player player, int slot) {
        if (slot == ValoLoadout.SLOT_KNIFE
                || slot == ValoLoadout.SLOT_PISTOL
                || slot == ValoLoadout.SLOT_RIFLE) {
            return true;
        }
        if (slot == ValoLoadout.SLOT_SPIKE) {
            return !player.getInventory().getItem(ValoLoadout.SLOT_SPIKE).isEmpty();
        }
        return false;
    }

    private static void enforceSlotLock(Minecraft mc) {
        Player player = mc.player;
        if (player == null) {
            return;
        }
        if (isAllowedSlot(player, player.getInventory().selected)) {
            return;
        }
        int fallback = -1;
        if (!player.getInventory().getItem(ValoLoadout.SLOT_RIFLE).isEmpty()) {
            fallback = ValoLoadout.SLOT_RIFLE;
        } else if (!player.getInventory().getItem(ValoLoadout.SLOT_PISTOL).isEmpty()) {
            fallback = ValoLoadout.SLOT_PISTOL;
        } else if (!player.getInventory().getItem(ValoLoadout.SLOT_KNIFE).isEmpty()) {
            fallback = ValoLoadout.SLOT_KNIFE;
        }
        if (fallback < 0) {
            return;
        }
        player.getInventory().selected = fallback;
        if (mc.getConnection() != null) {
            mc.getConnection().send(new net.minecraft.network.protocol.game
                    .ServerboundSetCarriedItemPacket(fallback));
        }
    }

    /** 右侧竖排武器格。 */
    private static void drawWeaponColumn(GuiGraphics g, Player player, int width, int height) {
        // 观战队友时拿不到对方的背包，只能显示其手持物品
        if (player != Minecraft.getInstance().player) {
            drawRemoteHeldWeapon(g, player, width, height);
            return;
        }
        java.util.List<Integer> slots = new java.util.ArrayList<>();
        for (int slot : RIGHT_SLOTS) {
            if (slot == ValoLoadout.SLOT_SPIKE
                    && player.getInventory().getItem(slot).isEmpty()) {
                continue;
            }
            slots.add(slot);
        }
        if (slots.isEmpty()) {
            return;
        }

        int totalH = slots.size() * CELL + (slots.size() - 1) * GAP;
        int x = width - RIGHT_MARGIN - CELL;
        int y = (height - totalH) / 2;
        int selected = player.getInventory().selected;

        for (int i = 0; i < slots.size(); i++) {
            int slot = slots.get(i);
            int cy = y + i * (CELL + GAP);
            boolean active = slot == selected;
            boolean alwaysBright = slot == ValoLoadout.SLOT_SPIKE;

            ResourceLocation tex = active ? TEX_CELL_ACTIVE
                    : alwaysBright ? TEX_CELL_SPIKE
                    : TEX_CELL;
            g.blit(tex, x, cy, CELL, CELL, 0f, 0f, CELL_TEX, CELL_TEX, CELL_TEX, CELL_TEX);

            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty()) {
                float alpha = (active || alwaysBright) ? 1.0f : DIM_ALPHA;
                RenderSystem.enableBlend();
                RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
                g.renderItem(stack, x + 4, cy + 4);
                RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
                RenderSystem.disableBlend();
            }
        }
    }

    /** 观战队友时：只能看到对方手持的物品。 */
    private static void drawRemoteHeldWeapon(GuiGraphics g, Player mate, int width, int height) {
        ItemStack held = mate.getMainHandItem();
        int x = width - RIGHT_MARGIN - CELL;
        int y = height / 2 - CELL / 2;
        ResourceLocation tex = held.isEmpty() ? TEX_CELL : TEX_CELL_ACTIVE;
        g.blit(tex, x, y, CELL, CELL, 0f, 0f, CELL_TEX, CELL_TEX, CELL_TEX, CELL_TEX);
        if (!held.isEmpty()) {
            g.renderItem(held, x + 4, y + 4);
        }
    }

    /** 底部横条：护甲 / 血量 / 技能。 */
    private static void drawBottomBar(GuiGraphics g, Minecraft mc, Player player,
                                      int width, int height) {
        if (player == null) {
            return;
        }
        int barX = width / 2 - BAR_W / 2;
        int barY = height - BAR_H - 8;
        g.blit(TEX_BAR, barX, barY, BAR_W, BAR_H, 0f, 0f,
                BAR_TEX_W, BAR_TEX_H, BAR_TEX_W, BAR_TEX_H);

        int hp = Math.round(player.getHealth() / Math.max(1f, player.getMaxHealth()) * 100f);
        int cy = barY + BAR_H / 2 - 4;
        int x = barX + 12;

        // 护甲
        if (clientArmor > 0) {
            int shieldSize = 18;
            g.blit(TEX_ARMOR_FRAME, x, cy - 8, shieldSize, shieldSize,
                    0f, 0f, ARMOR_TEX, ARMOR_TEX, ARMOR_TEX, ARMOR_TEX);

            String armorText = String.valueOf(clientArmor);
            float s = 0.55f;
            int tw = (int) (mc.font.width(armorText) * s);
            int th = (int) (mc.font.lineHeight * s);
            g.pose().pushPose();
            g.pose().scale(s, s, 1f);
            g.drawString(mc.font, armorText,
                    (int) ((x + shieldSize / 2f - tw / 2f) / s),
                    (int) ((cy - th / 2f - 1) / s),
                    0xFFFFFFFF, true);
            g.pose().popPose();
            x += shieldSize + 5;
        }

        // 血量
        String hpText = String.valueOf(hp);
        int hpColor = hp <= 25 ? 0xFFFF5555 : 0xFFFFFFFF;
        float hs = 1.15f;
        int hw = (int) (mc.font.width(hpText) * hs);
        int hh = (int) (mc.font.lineHeight * hs);
        g.pose().pushPose();
        g.pose().scale(hs, hs, 1f);
        g.drawString(mc.font, hpText, (int) (x / hs), (int) ((cy - hh / 2f) / hs), hpColor, true);
        g.pose().popPose();
        x += hw + 8;

        // 分隔线
        g.fill(x, cy - 4, x + 1, cy + 12, 0x80AACCEE);
        x += 10;

        // 技能（1~3）
        for (int i = 0; i < ValoLoadout.ABILITY_COUNT; i++) {
            ItemStack st = player.getInventory().getItem(ValoLoadout.SLOT_ABILITY_1 + i);
            int cx = x + i * (ABILITY_CELL + 8);
            if (st.isEmpty()) {
                g.blit(TEX_ABILITY_EMPTY, cx, cy - 6, ABILITY_CELL, ABILITY_CELL,
                        0f, 0f, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX);
                continue;
            }
            g.blit(TEX_ABILITY_BG, cx, cy - 6, ABILITY_CELL, ABILITY_CELL,
                    0f, 0f, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX);
            g.renderItem(st, cx + 2, cy - 4);
            if (st.getCount() > 1) {
                g.drawString(mc.font, "x" + st.getCount(),
                        cx + 10, cy + 8, 0xFFFFFFFF, true);
            }
        }

        // 大招格（第 4 格）：满点亮青色边框，未满显示点数
        drawUltCell(g, mc, player, x + ValoLoadout.ABILITY_COUNT * (ABILITY_CELL + 8), cy);
    }

    /** 底部条最右侧的大招格。 */
    private static void drawUltCell(GuiGraphics g, net.minecraft.client.Minecraft mc,
                                    net.minecraft.world.entity.player.Player player, int cx, int cy) {
        int pts = clientUltPoints;
        int max = clientUltMax;
        boolean ready = pts >= max;

        ItemStack ultStack = player.getInventory().getItem(ValoLoadout.SLOT_ABILITY_4);
        boolean hasItem = !ultStack.isEmpty();

        int iy = cy - 6;
        if (ready || hasItem) {
            // 就绪：亮青底 + 外框
            g.fill(cx, iy, cx + ABILITY_CELL, iy + ABILITY_CELL, 0xFF1E4A44);
            g.fill(cx, iy, cx + ABILITY_CELL, iy + 1, 0xFF56EBD6);
            g.fill(cx, iy + ABILITY_CELL - 1, cx + ABILITY_CELL, iy + ABILITY_CELL, 0xFF2A6A62);
            g.fill(cx, iy, cx + 1, iy + ABILITY_CELL, 0xFF56EBD6);
            g.fill(cx + ABILITY_CELL - 1, iy, cx + ABILITY_CELL, iy + ABILITY_CELL, 0xFF56EBD6);
            if (hasItem) {
                g.renderItem(ultStack, cx + 2, iy + 2);
            } else {
                String path = ValoLoadout.ultPath(mc.player == null ? "" : ValoKeys.currentAgent);
                ItemStack icon = path == null ? ItemStack.EMPTY : ValoLoadout.ability(path);
                if (!icon.isEmpty()) {
                    g.renderItem(icon, cx + 2, iy + 2);
                }
            }
            // 满点标记
            g.drawString(mc.font, "X", cx + ABILITY_CELL - 6, iy + ABILITY_CELL - 8,
                    0xFF56EBD6, true);
        } else {
            g.blit(TEX_ABILITY_EMPTY, cx, iy, ABILITY_CELL, ABILITY_CELL,
                    0f, 0f, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX, ABILITY_TEX);
            // 点数 n/max
            String t = pts + "/" + max;
            float s = 0.7f;
            int tw = (int) (mc.font.width(t) * s);
            g.pose().pushPose();
            g.pose().scale(s, s, 1f);
            g.drawString(mc.font, t,
                    (int) ((cx + ABILITY_CELL / 2f - tw / 2f) / s),
                    (int) ((iy + ABILITY_CELL / 2f - 4) / s),
                    0xFFB9C2D2, false);
            g.pose().popPose();
        }
    }
}
