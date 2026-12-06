package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/**
 * Spigot 平台适配入口。
 */
public class SpigotPlatformAdapter implements PlatformAdapter {
    private final Plugin plugin;
    private final String serverId;
    private final LibLogger logger;
    private final LibScheduler scheduler;
    private final PluginMessenger messenger;

    public SpigotPlatformAdapter(Plugin plugin, String serverId) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件不能为空");
        }
        if (serverId == null || serverId.trim().isEmpty()) {
            throw new IllegalArgumentException("服务器 ID 不能为空");
        }
        this.plugin = plugin;
        this.serverId = serverId;
        this.logger = new SpigotLogger(plugin.getLogger());
        this.scheduler = new SpigotScheduler(plugin);
        this.messenger = new SpigotPluginMessenger(plugin,serverId);
    }

    @Override
    public String getServerId() {
        return serverId;
    }

    @Override
    public LibLogger getLogger() {
        return logger;
    }

    @Override
    public LibScheduler getScheduler() {
        return scheduler;
    }

    @Override
    public PluginMessenger getMessenger() {
        return messenger;
    }

    @Override
    public PlatformPlayer getPlayer(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        Player player = Bukkit.getPlayer(uuid);
        return player == null ? null : new SpigotPlayer(player,serverId);
    }

    @Override
    public PlatformPlayer getPlayer(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        Player player = Bukkit.getPlayerExact(name);
        return player == null ? null : new SpigotPlayer(player,serverId);
    }

    @Override
    public Collection<PlatformPlayer> getOnlinePlayers() {
        Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        Collection<PlatformPlayer> result = new ArrayList<PlatformPlayer>(online.size());
        for (Player player : online) {
            result.add(new SpigotPlayer(player,serverId));
        }
        return result;
    }
}