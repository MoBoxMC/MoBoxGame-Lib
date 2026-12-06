package org.moboxmc.MoBoxGame.Lib.Platform;

/**
 * 可取消的调度任务。
 */
public interface LibTask {
    void cancel();

    boolean isCancelled();
}