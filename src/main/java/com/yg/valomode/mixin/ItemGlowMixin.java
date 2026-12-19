package com.yg.valomode.mixin;

import com.yg.valomode.ValoHud;
import com.yg.valomode.ValoItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 地上掉落的 Spike 高亮：只有攻方可见。
 *
 * <p>物品实体继承自 {@link Entity}（不是 LivingEntity），所以单独注入。
 * 其他物品（掉落的枪等）维持原逻辑。
 */
@Mixin(Entity.class)
public class ItemGlowMixin {

    @Inject(
            method = "m_142038_",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void valomode$spikeGlow(CallbackInfoReturnable<Boolean> cir) {
        try {
            if (!ValoHud.isInMatchPublic()) {
                return;
            }
            Entity self = (Entity) (Object) this;
            if (!(self instanceof ItemEntity item)) {
                return;
            }
            boolean isSpike = !item.getItem().isEmpty()
                    && item.getItem().is(ValoItems.SPIKE.get());
            if (isSpike && !ValoHud.isClientAttacker()) {
                cir.setReturnValue(false);   // 守方看不到 Spike 高亮
            }
        } catch (Throwable ignored) {
        }
    }
}
