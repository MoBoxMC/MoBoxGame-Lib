package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spigot 调度器适配。
 */
public class SpigotScheduler implements LibScheduler {
    private final Plugin plugin;
    private final Set<SpigotTask> tasks;

    public SpigotScheduler(Plugin plugin) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件不能为空");
        }
        this.plugin = plugin;
        this.tasks = Collections.newSetFromMap(new ConcurrentHashMap<SpigotTask,Boolean>());
    }

    @Override
    public void runSync(Runnable task) {
        Bukkit.getScheduler().runTask(plugin,task);
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin,task);
    }

    @Override
    public LibTask runSyncLater(Runnable task, long delayMillis) {
        long delayTicks = millisToTicks(delayMillis);
        BukkitTask scheduled = Bukkit.getScheduler().runTaskLater(plugin,task,delayTicks);
        SpigotTask result = new SpigotTask(scheduled);
        tasks.add(result);
        return result;
    }

    @Override
    public LibTask runSyncTimer(Runnable task, long delayMillis, long periodMillis) {
        long delayTicks = millisToTicks(delayMillis);
        long periodTicks = Math.max(1L,millisToTicks(periodMillis));
        BukkitTask scheduled = Bukkit.getScheduler().runTaskTimer(plugin,task,delayTicks,periodTicks);
        SpigotTask result = new SpigotTask(scheduled);
        tasks.add(result);
        return result;
    }

    private long millisToTicks(long millis) {
        if (millis <= 0L) {
            return 0L;
        }
        return Math.max(1L,(millis + 49L) / 50L);
    }

    @Override
    public void cancelAll() {
        for (SpigotTask task : tasks) {
            task.cancel();
        }
        tasks.clear();
    }
}