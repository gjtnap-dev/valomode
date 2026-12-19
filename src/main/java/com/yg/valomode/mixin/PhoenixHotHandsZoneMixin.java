package com.yg.valomode.mixin;

import com.strangesmell.valorant.phoenix.hothands.PhoenixHotHandsZoneEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 不死鸟火球（Phoenix Hot Hands）火焰区域伤害同步 Valorant 官方。
 *
 * <p>原 mod：每 tick 0.6 伤害（20 血制）。
 *
 * <p>Valorant 官方 <b>Q - 火热手感</b>：<b>60 伤害/秒</b>，持续 <b>3.25 秒</b>
 * （来源：<a href="https://cnval.wiki/%E4%B8%8D%E6%AD%BB%E9%B8%9F">无畏契约BWIKI · 不死鸟</a>，
 * CC BY-NC-SA 4.0）。
 *
 * <p>实体 {@code LIFE_TIME = 65} tick 正好是 3.25 秒，因此
 * {@code DAMAGE_PER_TICK} 应为 60 / 20 = <b>3.0</b>。
 */
@Mixin(PhoenixHotHandsZoneEntity.class)
public class PhoenixHotHandsZoneMixin {

    @ModifyConstant(
            method = "m_8119_",
            constant = @Constant(floatValue = 0.6F),
            remap = false,
            require = 0
    )
    private float valomode$hotHandsDamage(float original) {
        return 3.0F;    // 60 DPS（100 血制）
    }
}
