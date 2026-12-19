package com.yg.valomode;

import com.strangesmell.valorant.sage.barrier.SageBarrierEntity;
import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * 冰墙（贤者玉城）交互。
 *
 * <p>冰墙由一组方块构成（{@code SageBarrierEntity.blocks}），实体的包围盒并不覆盖
 * 这些方块，所以不能用 {@code getBoundingBox()} 判定命中。这里直接反射读取方块列表，
 * 按方块精确匹配。
 */
public final class ValoBarrierBreaker {

    /** SageBarrierEntity.blocks（private final List&lt;BlockPos&gt;）。 */
    private static final Field BLOCKS_FIELD = findBlocksField();

    @SuppressWarnings("unchecked")
    private static Field findBlocksField() {
        try {
            Field f = net.minecraftforge.fml.util.ObfuscationReflectionHelper
                    .findField(SageBarrierEntity.class, "blocks");
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            ValoMode.LOG.warn("[Barrier] cannot read SageBarrierEntity.blocks", t);
            return null;
        }
    }

    private ValoBarrierBreaker() {
    }

    /** 取冰墙覆盖的方块列表。 */
    @SuppressWarnings("unchecked")
    public static List<BlockPos> blocksOf(SageBarrierEntity barrier) {
        if (BLOCKS_FIELD == null) {
            return List.of();
        }
        try {
            Object v = BLOCKS_FIELD.get(barrier);
            if (v instanceof List<?> list) {
                List<BlockPos> out = new ArrayList<>();
                for (Object o : list) {
                    if (o instanceof BlockPos bp) {
                        out.add(bp);
                    }
                }
                return out;
            }
        } catch (Throwable ignored) {
        }
        return List.of();
    }

    /** 地图范围内的所有冰墙。 */
    public static List<SageBarrierEntity> allBarriers(ServerLevel level, AABB area) {
        try {
            return level.getEntitiesOfClass(SageBarrierEntity.class, area.inflate(128.0));
        } catch (Throwable t) {
            return List.of();
        }
    }

    /** 找覆盖指定方块的冰墙。 */
    @Nullable
    public static SageBarrierEntity barrierCovering(ServerLevel level, AABB area, BlockPos pos) {
        for (SageBarrierEntity barrier : allBarriers(level, area)) {
            for (BlockPos bp : blocksOf(barrier)) {
                if (bp.equals(pos)) {
                    return barrier;
                }
            }
        }
        return null;
    }

    /**
     * 子弹打在方块上时调用。
     *
     * @return 是否命中冰墙
     */
    public static boolean onBulletHitBlock(ServerLevel level, AABB mapArea,
                                          EntityKineticBullet bullet, BlockPos hitPos) {
        try {
            SageBarrierEntity barrier = barrierCovering(level, mapArea, hitPos);
            if (barrier == null) {
                // 命中点可能在冰墙相邻格（子弹贴边），再查 26 邻域
                for (var dir : net.minecraft.core.Direction.values()) {
                    barrier = barrierCovering(level, mapArea, hitPos.relative(dir));
                    if (barrier != null) {
                        break;
                    }
                }
            }
            if (barrier == null) {
                return false;
            }
            Vec3 center = Vec3.atCenterOf(hitPos);
            float damage = bullet.getDamage(center);
            if (damage <= 0f) {
                damage = 20f;
            }
            Entity owner = bullet.getOwner();
            var source = owner instanceof ServerPlayer sp
                    ? level.damageSources().playerAttack(sp)
                    : level.damageSources().generic();
            float before = healthOf(barrier);
            barrier.hurt(source, damage);
            ValoLog.dbg("[Barrier] bullet hit at {} for {} dmg (hp {} -> {})",
                    hitPos.toShortString(), damage, before, healthOf(barrier));
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 读取冰墙当前血量（用于日志与调参）。 */
    public static float healthOf(SageBarrierEntity barrier) {
        if (HEALTH_ACCESSOR == null) {
            return -1f;
        }
        try {
            return barrier.getEntityData().get(HEALTH_ACCESSOR);
        } catch (Throwable t) {
            return -1f;
        }
    }

    /** 反射拿 SageBarrierEntity.DATA_HEALTH（private static）。 */
    @SuppressWarnings("unchecked")
    private static net.minecraft.network.syncher.EntityDataAccessor<Float> findHealthAccessor() {
        try {
            Field f = net.minecraftforge.fml.util.ObfuscationReflectionHelper
                    .findField(SageBarrierEntity.class, "DATA_HEALTH");
            f.setAccessible(true);
            return (net.minecraft.network.syncher.EntityDataAccessor<Float>) f.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> HEALTH_ACCESSOR =
            findHealthAccessor();

    /** 近战挥击：判断视线前方几格内是否扫到冰墙方块。 */
    public static boolean onMeleeSwing(ServerPlayer player, AABB mapArea, float damage) {
        try {
            ServerLevel level = player.serverLevel();
            Vec3 eye = player.getEyePosition();
            Vec3 end = eye.add(player.getViewVector(1.0f).scale(3.0));

            for (SageBarrierEntity barrier : allBarriers(level, mapArea)) {
                for (BlockPos bp : blocksOf(barrier)) {
                    AABB blockBox = new AABB(bp).inflate(0.15);
                    if (blockBox.clip(eye, end).isPresent()) {
                        float before = healthOf(barrier);
                        barrier.hurt(level.damageSources().playerAttack(player), damage);
                        ValoLog.dbg("[Barrier] melee hit at {} for {} dmg (hp {} -> {})",
                                bp.toShortString(), damage, before, healthOf(barrier));
                        return true;
                    }
                }
            }
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 清除地图范围内的所有冰墙。 */
    public static int clearAll(ServerLevel level, AABB area) {
        int n = 0;
        for (SageBarrierEntity barrier : allBarriers(level, area)) {
            try {
                barrier.hurt(level.damageSources().genericKill(), 100000f);
                n++;
            } catch (Throwable ignored) {
            }
        }
        return n;
    }
}
