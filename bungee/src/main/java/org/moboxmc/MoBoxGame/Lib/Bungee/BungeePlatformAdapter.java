package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/**
 * BungeeCord 平台适配入口。
 */
public class BungeePlatformAdapter implements PlatformAdapter {
    private final Plugin plugin;
    private final String serverId;
    private final LibLogger logger;
    private final LibScheduler scheduler;
    private final PluginMessenger messenger;

    public BungeePlatformAdapter(Plugin plugin, String serverId) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件不能为空");
        }
        if (serverId == null || serverId.trim().isEmpty()) {
            throw new IllegalArgumentException("服务器 ID 不能为空");
        }
        this.plugin = plugin;
        this.serverId = serverId;
        this.logger = new BungeeLogger(plugin.getLogger());
        this.scheduler = new BungeeScheduler(plugin);
        this.messenger = new BungeePluginMessenger(plugin,serverId);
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
        ProxiedPlayer player = plugin.getProxy().getPlayer(uuid);
        return player == null ? null : new BungeePlayer(player,serverId);
    }

    @Override
    public PlatformPlayer getPlayer(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        ProxiedPlayer player = plugin.getProxy().getPlayer(name);
        return player == null ? null : new BungeePlayer(player,serverId);
    }

    @Override
    public Collection<PlatformPlayer> getOnlinePlayers() {
        Collection<ProxiedPlayer> online = plugin.getProxy().getPlayers();
        Collection<PlatformPlayer> result = new ArrayList<PlatformPlayer>(online.size());
        for (ProxiedPlayer player : online) {
            result.add(new BungeePlayer(player,serverId));
        }
        return result;
    }
}