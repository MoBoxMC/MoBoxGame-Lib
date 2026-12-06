package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.scheduler.ScheduledTask;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * BungeeCord 调度器适配。
 */
public class BungeeScheduler implements LibScheduler {
    private final Plugin plugin;
    private final Set<BungeeTask> tasks;

    public BungeeScheduler(Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件不能为空");
        }
        this.plugin = plugin;
        this.tasks = Collections.newSetFromMap(new ConcurrentHashMap<BungeeTask,Boolean>());
    }

    @Override
    public void runSync(Runnable task) {
        schedule(task,0L,0L);
    }

    @Override
    public void runAsync(Runnable task) {
        plugin.getProxy().getScheduler().runAsync(plugin,task);
    }

    @Override
    public LibTask runSyncLater(Runnable task, long delayMillis) {
        return schedule(task,delayMillis,0L);
    }

    @Override
    public LibTask runSyncTimer(Runnable task, long delayMillis, long periodMillis) {
        return schedule(task,delayMillis,periodMillis);
    }

    private LibTask schedule(Runnable task, long delayMillis, long periodMillis) {
        if (task == null) {
            throw new IllegalArgumentException("任务不能为空");
        }
        ScheduledTask scheduled = plugin.getProxy().getScheduler().schedule(plugin,task,delayMillis,periodMillis,TimeUnit.MILLISECONDS);
        BungeeTask result = new BungeeTask(scheduled);
        tasks.add(result);
        return result;
    }

    @Override
    public void cancelAll() {
        for (BungeeTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }
}