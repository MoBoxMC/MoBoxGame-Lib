package org.moboxmc.MoBoxGame.Lib.Platform;

import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessageHandler;

import java.util.UUID;

/**
 * 平台无关插件消息接口。
 */
public interface PluginMessenger {
    void registerIncoming(String channel, RawMessageHandler handler);

    void unregisterIncoming(String channel);

    void sendToProxy(UUID playerId, String channel, byte[] data);

    void sendToServer(String serverId, String channel, byte[] data);

    void sendToPlayer(UUID playerId, String channel, byte[] data);
}