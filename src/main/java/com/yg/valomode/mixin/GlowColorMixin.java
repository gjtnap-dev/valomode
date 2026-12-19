package com.yg.valomode.mixin;

import com.yg.valomode.ValoHud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 敌人描边颜色。
 *
 * <p>Minecraft 的发光描边颜色取自 {@code Entity.getTeamColor()}，
 * 没有计分板队伍时返回白色（0xFFFFFF），所以敌人的描边是白的。
 *
 * <p>这里在客户端把这个颜色改成红色，仅对比赛中的敌人生效，
 * 不改动计分板队伍，避免影响其他系统。
 *
 * <p>{@code getTeamColor()} 的 SRG 名是 {@code m_19876_}。
 */
@Mixin(Entity.class)
public class GlowColorMixin {

    @Inject(
            method = "m_19876_",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void valomode$glowColor(CallbackInfoReturnable<Integer> cir) {
        try {
            Entity self = (Entity) (Object) this;
            if (!self.level().isClientSide()) {
                return;
            }
            if (!ValoHud.isInMatchPublic() || !ValoHud.hasEnemyData()) {
                return;
            }
            if (!(self instanceof Player target)) {
                return;
            }
            if (ValoHud.isEnemy(target)) {
                cir.setReturnValue(0xFF5555);   // 敌人：红色描边
            }
        } catch (Throwable ignored) {
        }
    }
}
