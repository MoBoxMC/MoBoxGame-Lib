package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.scheduler.ScheduledTask;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;

/**
 * BungeeCord 调度任务适配。
 */
public class BungeeTask implements LibTask {
    private final ScheduledTask task;
    private volatile boolean cancelled;

    public BungeeTask(ScheduledTask task) {
        if (task == null) {
            throw new IllegalArgumentException("调度任务不能为空");
        }
        this.task = task;
    }

    @Override
    public void cancel() {
        if (cancelled) {
            return;
        }
        cancelled = true;
        task.cancel();
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }
}