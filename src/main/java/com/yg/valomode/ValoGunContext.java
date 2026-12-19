package com.yg.valomode;

/**
 * 在「枪械命中事件」与「TACZ 施加伤害」之间传递部位信息。
 *
 * <p>{@code EntityHurtByGunEvent.Pre} 能读到 {@code isHeadShot()}，
 * 但事件之后 TACZ 并不一定采用监听器修改后的倍率（实测 readback 已是 3.0，
 * 最终却按旧值 4 结算）。因此这里把判定结果缓存下来，
 * 由 {@code BulletAttackMixin} 在真正的伤害入口处直接替换成官方数值。
 *
 * <p>只在服务端线程读写，用普通静态字段即可。
 */
public final class ValoGunContext {

    private static boolean pending = false;
    private static boolean headshot = false;
    private static float officialBody = 0f;
    private static float officialHead = 0f;

    private ValoGunContext() {
    }

    /** 事件阶段调用：记录本次射击的部位与官方数值。 */
    public static void arm(boolean head, float body, float headValue) {
        pending = true;
        headshot = head;
        officialBody = body;
        officialHead = headValue;
    }

    /** 伤害阶段调用：取出应当施加的官方伤害，并清除标记。 */
    public static float consume() {
        if (!pending) {
            return -1f;
        }
        float value = headshot ? officialHead : officialBody;
        pending = false;
        return value;
    }

    /** 是否有待处理的射击。 */
    public static boolean isPending() {
        return pending;
    }

    /** 丢弃上一次残留的标记（例如取消射击）。 */
    public static void reset() {
        pending = false;
    }
}
