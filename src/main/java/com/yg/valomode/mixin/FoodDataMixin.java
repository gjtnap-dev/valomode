package com.yg.valomode.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 禁止原版自然回血。
 *
 * <p>原版在 {@link FoodData#tick(Player)} 里根据饱食度/饱和度调用
 * {@code player.heal(...)} 回血。这里把所有这类调用重定向为空操作，
 * 而药水、贤者逢春等直接调用 {@code heal()} 的治疗不受影响。
 *
 * <p>方法名用 SRG（运行时名），并关闭 remap，避免离线环境缺少 refmap。
 */
@Mixin(FoodData.class)
public class FoodDataMixin {

    @Redirect(
            method = "m_38710_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;m_5634_(F)V"
            ),
            remap = false
    )
    private void valomode$blockNaturalRegen(Player player, float amount) {
        // 原版自然回血：直接吞掉，不回血也不加疲劳
    }
}
