package org.moboxmc.MoBoxGame.Lib.Protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import java.nio.charset.StandardCharsets;

/**
 * 基于 Gson 的消息信封编解码实现。
 *
 * Gson 由运行服务端提供，Lib Core 不打包 Gson。
 */
public class GsonMessageCodec implements MessageCodec {
    private final Gson gson;

    public GsonMessageCodec() {
        this.gson = new GsonBuilder().disableHtmlEscaping().create();
    }

    @Override
    public byte[] encode(NetworkMessage message) throws ProtocolException {
        if (message == null) {
            throw new ProtocolException("消息不能为空");
        }
        if (!message.isValid()) {
            throw new ProtocolException("消息字段不完整");
        }
        try {
            return gson.toJson(message).getBytes(StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw new ProtocolException("消息序列化失败", e);
        }
    }

    @Override
    public NetworkMessage decode(byte[] data) throws ProtocolException {
        if (data == null || data.length == 0) {
            throw new ProtocolException("消息内容为空");
        }
        try {
            NetworkMessage message = gson.fromJson(new String(data,StandardCharsets.UTF_8),NetworkMessage.class);
            if (message == null) {
                throw new ProtocolException("消息解析结果为空");
            }
            if (!message.isValid()) {
                throw new ProtocolException("消息字段不完整");
            }
            return message;
        } catch (JsonSyntaxException e) {
            throw new ProtocolException("消息 JSON 格式错误",e);
        } catch (ProtocolException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ProtocolException("消息反序列化失败",e);
        }
    }
}