package com.yg.valomode.mixin;

import com.yg.valomode.ValoHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 敌人高亮（不穿墙）。
 *
 * <p>发光开关完全在客户端计算，不依赖服务端的 {@code setGlowingTag} 同步
 * （该链路受实体追踪范围与 dirty 判定影响，实测客户端拿不到）。
 *
 * <p>规则：
 * <ul>
 *   <li>不是敌人 → 不发光</li>
 *   <li>敌人且有视线 → 发光</li>
 *   <li>敌人但被遮挡 → 不发光（这就是「不穿墙」）</li>
 * </ul>
 *
 * <p>{@code isCurrentlyGlowing()} 在 {@link LivingEntity} 里被覆写，
 * 注入目标必须是 {@code LivingEntity} 而不是 {@code Entity}。
 */
@Mixin(LivingEntity.class)
public class PlayerGlowMixin {

    @Inject(
            method = "m_142038_",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void valomode$conditionalGlow(CallbackInfoReturnable<Boolean> cir) {
        try {
            LivingEntity self = (LivingEntity) (Object) this;
            if (!self.level().isClientSide()) {
                return;
            }
            if (!ValoHud.isInMatchPublic()) {
                return;
            }
            if (!(self instanceof Player target)) {
                return;
            }
            LocalPlayer me = Minecraft.getInstance().player;
            if (me == null || target == me) {
                return;
            }
            if (!ValoHud.hasEnemyData()) {
                return;
            }
            if (!ValoHud.isEnemy(target)) {
                cir.setReturnValue(false);
                return;
            }
            // 敌人：只有视线可达时才发光
            cir.setReturnValue(me.hasLineOfSight(target));
        } catch (Throwable ignored) {
        }
    }
}
