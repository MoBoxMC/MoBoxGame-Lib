package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 原始插件消息处理器。
 */
public interface RawMessageHandler {
    void handle(RawMessage message);
}