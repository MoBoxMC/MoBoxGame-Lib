package org.moboxmc.MoBoxGame.Lib.Platform;

/**
 * 平台无关调度接口。
 *
 * 第一阶段只提供同步延迟与同步周期任务；异步定时任务由后续版本按需增加。
 */
public interface LibScheduler {
    void runSync(Runnable task);

    void runAsync(Runnable task);

    LibTask runSyncLater(Runnable task, long delayMillis);

    LibTask runSyncTimer(Runnable task, long delayMillis, long periodMillis);

    void cancelAll();
}