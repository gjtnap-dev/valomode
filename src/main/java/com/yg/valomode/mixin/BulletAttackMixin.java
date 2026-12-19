package com.yg.valomode.mixin;

import com.tacz.guns.entity.EntityKineticBullet;
import com.yg.valomode.ValoGunContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 用官方数值替换 TACZ 传入的子弹伤害。
 *
 * <p>这是本模块唯一的枪械伤害 Mixin，原因有反编译依据：
 * {@code EntityKineticBullet} 处理命中的方法在 {@code post(EntityHurtByGunEvent.Pre)}
 * 之后会重新读取事件字段（offset 202-242），实测监听器写入的倍率
 * readback 已是 3.0，但最终仍按 26×4=104 结算，说明控制权不在事件层。
 *
 * <p>改法：在 {@code tacAttackEntity} 入口把 {@code damage} 参数直接换成官方值。
 * 该方法随后按 {@code armorIgnore} 把这一份伤害拆成「非穿透 + 穿透」两笔
 * （offset 18-78），两笔之和等于替换后的值，因此拆分逻辑无需干预。
 */
@Mixin(EntityKineticBullet.class)
public class BulletAttackMixin {

    @ModifyVariable(
            method = "tacAttackEntity",
            at = @At("HEAD"),
            argsOnly = true,
            index = 2,
            remap = false
    )
    private float valomode$overrideDamage(float original) {
        try {
            float official = ValoGunContext.consume();
            if (official >= 0f) {
                return official;
            }
        } catch (Throwable ignored) {
        }
        return original;
    }
}
