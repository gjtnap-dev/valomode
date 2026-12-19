package com.yg.valomode.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 禁止和平模式的自动回血。
 *
 * <p>原版 {@code Player.aiStep()} 在和平难度下，只要开启了自然恢复规则，
 * 就会每秒 {@code heal(1.0F)}，与饱食度无关。这段逻辑在
 * {@code Player#aiStep()}（SRG {@code m_8107_}）里，不在 FoodData 中。
 *
 * <p>方法名用 SRG，关闭 remap，避免离线环境缺少 refmap。
 */
@Mixin(Player.class)
public class PlayerMixin {

    @Redirect(
            method = "m_8107_",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;m_5634_(F)V"
            ),
            remap = false
    )
    private void valomode$blockPeacefulRegen(Player player, float amount) {
        // 和平模式自动回血：吞掉
    }
}
