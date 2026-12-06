package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessage;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessageHandler;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spigot 插件消息适配。
 *
 * 后端服务器通过玩家连接把消息发给代理；发送到其他后端服务器不属于 Spigot 职责。
 */
public class SpigotPluginMessenger implements PluginMessenger, PluginMessageListener {
    private final Plugin plugin;
    private final String serverId;
    private final Map<String,RawMessageHandler> handlers;
    private final Set<String> registeredChannels;

    public SpigotPluginMessenger(Plugin plugin, String serverId) {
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
    }

    @Override
    public void unregisterIncoming(String channel) {
        if (channel == null) {
            return;
        }
        handlers.remove(channel);
        if (registeredChannels.remove(channel)) {
            Bukkit.getMessenger().unregisterIncomingPluginChannel(plugin,channel,this);
            Bukkit.getMessenger().unregisterOutgoingPluginChannel(plugin,channel);
        }
    }

    @Override
    public void sendToProxy(UUID playerId, String channel, byte[] data) {
        Player player = Bukkit.getPlayer(playerId);
        if (player == null || !player.isOnline()) {
            throw new IllegalArgumentException("玩家不在线：" + playerId);
        }
        ensureChannel(channel);
        player.sendPluginMessage(plugin,channel,data);
    }

    @Override
    public void sendToServer(String serverId, String channel, byte[] data) {
        throw new UnsupportedOperationException("Spigot 后端不能直接向其他后端发送插件消息，请通过代理转发");
    }

    @Override
    public void sendToPlayer(UUID playerId, String channel, byte[] data) {
        sendToProxy(playerId,channel,data);
    }

    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] data) {
        RawMessageHandler handler = handlers.get(channel);
        if (handler == null) {
            return;
        }
        handler.handle(new RawMessage(channel,"proxy",data));
    }

    private void ensureChannel(String channel) {
        if (channel == null || channel.trim().isEmpty()) {
            throw new IllegalArgumentException("消息通道不能为空");
        }
        if (registeredChannels.add(channel)) {
            Bukkit.getMessenger().registerOutgoingPluginChannel(plugin,channel);
            Bukkit.getMessenger().registerIncomingPluginChannel(plugin,channel,this);
        }
    }

    public String getServerId() {
        return serverId;
    }
}