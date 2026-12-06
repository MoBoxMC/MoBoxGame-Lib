package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 跨服消息来源校验。
 *
 * 代理层与 Spigot 插件应各自实现来源白名单，不能只依赖消息里的 source 字段。
 */
public interface MessageSourceValidator {
    boolean isAllowed(NetworkMessage message, RawMessage rawMessage);
}