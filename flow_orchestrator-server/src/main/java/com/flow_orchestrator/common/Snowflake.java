package com.flow_orchestrator.common;

/** 兼容 MyBatis-Plus ASSIGN_ID 的雪花 ID；用于非实体路径生成业务键。 */
public final class Snowflake {
    private static final long EPOCH = 1735689600000L; // 2025-01-01
    private static long lastTs = -1L;
    private static long seq = 0L;

    private Snowflake() {}

    public static synchronized long nextId() {
        long ts = System.currentTimeMillis() - EPOCH;
        if (ts == lastTs) {
            seq = (seq + 1) & 4095L;
            if (seq == 0) {
                while (ts <= lastTs) ts = System.currentTimeMillis() - EPOCH;
            }
        } else {
            seq = 0;
        }
        lastTs = ts;
        return (ts << 12) | seq;
    }
}
