package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 已解码消息处理器。
 */
public interface MessageHandler {
    void handle(NetworkMessage message);
}