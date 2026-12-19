package com.yg.valomode.mixin;

import com.strangesmell.valorant.sage.barrier.SageBarrierEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * 贤者冰墙（Sage Barrier）血量同步 Valorant 官方。
 *
 * <p>原 mod 使用 Minecraft 20 血制：初始 80 / 展开后 120。
 * Valorant 官方的冰墙每段 400 HP，因此换算为 400 / 600。
 *
 * <ul>
 *   <li>{@code m_8097_}（defineSynchedData）里的 {@code 80.0f} → {@code 400.0f}</li>
 *   <li>{@code m_8119_}（tick，第 40 tick 展开）里的 {@code 120.0f} → {@code 600.0f}</li>
 * </ul>
 */
@Mixin(SageBarrierEntity.class)
public class SageBarrierMixin {

    @ModifyConstant(
            method = "m_8097_",
            constant = @Constant(floatValue = 80.0F),
            remap = false,
            require = 0
    )
    private float valomode$barrierInitialHealth(float original) {
        return 400.0F;
    }

    @ModifyConstant(
            method = "m_8119_",
            constant = @Constant(floatValue = 120.0F),
            remap = false,
            require = 0
    )
    private float valomode$barrierArmedHealth(float original) {
        return 600.0F;
    }
}
