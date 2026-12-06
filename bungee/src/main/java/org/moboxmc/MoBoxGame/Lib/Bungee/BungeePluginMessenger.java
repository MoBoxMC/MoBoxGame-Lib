package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessage;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessageHandler;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BungeeCord 插件消息适配。
 */
public class BungeePluginMessenger implements PluginMessenger, Listener {
    private final Plugin plugin;
    private final String serverId;
    private final Map<String,RawMessageHandler> handlers;
    private final Set<String> registeredChannels;
    private volatile boolean listenerRegistered;

    public BungeePluginMessenger(Plugin plugin, String serverId) {
        if (plugin == null) {
            throw new IllegalArgumentException("插件不能为空");
        }
        this.plugin = plugin;
        this.serverId = serverId;
        this.handlers = new ConcurrentHashMap<String,RawMessageHandler>();
        this.registeredChannels = Collections.newSetFromMap(new ConcurrentHashMap<String,Boolean>());
    }

    @Override
    public void registerIncoming(String channel, RawMessageHandler handler) {
        if (channel == null || channel.trim().isEmpty() || handler == null) {
            return;
        }
        handlers.put(channel,handler);
        ensureChannel(channel);
        if (!listenerRegistered) {
            plugin.getProxy().getPluginManager().registerListener(plugin,this);
            listenerRegistered = true;
        }
    }

    @Override
    public void unregisterIncoming(String channel) {
        if (channel == null) {
            return;
        }
        handlers.remove(channel);
        if (registeredChannels.remove(channel)) {
            plugin.getProxy().unregisterChannel(channel);
        }
        if (handlers.isEmpty() && listenerRegistered) {
            plugin.getProxy().getPluginManager().unregisterListener(this);
            listenerRegistered = false;
        }
    }

    @Override
    public void sendToProxy(UUID playerId, String channel, byte[] data) {
        RawMessageHandler handler = handlers.get(channel);
        if (handler == null) {
            return;
        }
        handler.handle(new RawMessage(channel,serverId,data));
    }

    @Override
    public void sendToServer(String serverId, String channel, byte[] data) {
        net.md_5.bungee.api.config.ServerInfo target = plugin.getProxy().getServerInfo(serverId);
        if (target == null) {
            throw new IllegalArgumentException("服务器不存在：" + serverId);
        }
        ensureChannel(channel);
        target.sendData(channel,data);
    }

    @Override
    public void sendToPlayer(UUID playerId, String channel, byte[] data) {
        ProxiedPlayer player = plugin.getProxy().getPlayer(playerId);
        if (player == null) {
            throw new IllegalArgumentException("玩家不在线：" + playerId);
        }
        ensureChannel(channel);
        player.sendData(channel,data);
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        RawMessageHandler handler = handlers.get(event.getTag());
        if (handler == null) {
            return;
        }
        event.setCancelled(true);
        handler.handle(new RawMessage(event.getTag(),resolveSenderId(event.getSender()),event.getData()));
    }

    private String resolveSenderId(Object sender) {
        if (sender instanceof ProxiedPlayer) {
            return ((ProxiedPlayer) sender).getUniqueId().toString();
        }
        if (sender instanceof Server) {
            return ((Server) sender).getInfo().getName();
        }
        return "unknown";
    }

    private void ensureChannel(String channel) {
        if (channel == null || channel.trim().isEmpty()) {
            throw new IllegalArgumentException("消息通道不能为空");
        }
        if (registeredChannels.add(channel)) {
            plugin.getProxy().registerChannel(channel);
        }
    }
}