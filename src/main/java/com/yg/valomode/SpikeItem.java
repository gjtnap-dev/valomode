package com.yg.valomode;

import com.phasetranscrystal.fpsmatch.core.FPSMCore;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Spike（爆能器）。
 *
 * <p>安装由长按交互键（默认 4）触发，过程由 {@link ValorantMap} 的 tick 驱动，
 * 需要站在安装区内、持续按住、不移动，默认 4 秒完成。
 *
 * <p>右键不再触发安装，只保留一个无副作用的响应。
 */
public class SpikeItem extends Item {

    public SpikeItem(Properties props) {
        super(props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide() || !(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        // 安装改为长按交互键触发（见 ValorantMap#tickSpike 的 NONE 分支）
        return InteractionResultHolder.pass(stack);
    }
}
