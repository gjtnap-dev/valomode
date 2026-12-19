package com.yg.valomode.mixin;

import com.strangesmell.valorant.phoenix.blaze.PhoenixBlazeWallEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 不死鸟火墙（Phoenix Blaze）伤害同步 Valorant 官方。
 *
 * <p>原 mod（20 血制）：每 tick 0.3 伤害 = 6/秒，友军每 tick 治疗 0.25。
 *
 * <p>Valorant 官方火墙：<b>30 伤害/秒</b>。100 血制下换算为每 tick 1.5。
 * 治疗按同比例放大到每 tick 1.25。
 */
@Mixin(PhoenixBlazeWallEntity.class)
public class PhoenixBlazeWallMixin {

    @ModifyConstant(
            method = "m_8119_",
            constant = @Constant(floatValue = 0.3F),
            remap = false,
            require = 0
    )
    private float valomode$blazeDamage(float original) {
        return 1.5F;    // 30 DPS（100 血制）
    }

    @ModifyConstant(
            method = "m_8119_",
            constant = @Constant(floatValue = 0.25F),
            remap = false,
            require = 0
    )
    private float valomode$blazeHeal(float original) {
        return 1.25F;   // 25 HPS
    }
}
