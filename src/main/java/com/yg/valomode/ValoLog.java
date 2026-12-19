package com.yg.valomode;

/**
 * 日志分级。
 *
 * <p>开发期的伤害/发光逐条打点会淹没正常信息（每帧、每次命中一条），
 * 统一走这里：默认只输出关键事件，需要排查时把 {@link #DEBUG} 打开。
 */
public final class ValoLog {

    /** 详细日志开关。排查问题时设为 true。 */
    public static boolean DEBUG = false;

    private ValoLog() {
    }

    /** 仅在调试模式下输出。 */
    public static void dbg(String fmt, Object... args) {
        if (DEBUG) {
            ValoMode.LOG.info(fmt, args);
        }
    }
}
