package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.scheduler.BukkitTask;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;

/**
 * Spigot 调度任务适配。
 */
public class SpigotTask implements LibTask {
    private final BukkitTask task;
    private volatile boolean cancelled;

    public SpigotTask(BukkitTask task) {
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