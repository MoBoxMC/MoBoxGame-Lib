package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.moboxmc.MoBoxGame.Lib.Protocol.Payload.Payload;

import java.util.Map;

/**
 * 类型化载荷编解码接口。
 */
public interface PayloadCodec {
    Map<String,Object> encode(Payload payload) throws ProtocolException;

    <T extends Payload> T decode(Map<String,Object> payload, Class<T> type) throws ProtocolException;
}