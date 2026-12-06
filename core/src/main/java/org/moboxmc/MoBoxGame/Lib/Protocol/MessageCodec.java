package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 跨服消息编解码接口。
 */
public interface MessageCodec {
    byte[] encode(NetworkMessage message) throws ProtocolException;

    NetworkMessage decode(byte[] data) throws ProtocolException;
}