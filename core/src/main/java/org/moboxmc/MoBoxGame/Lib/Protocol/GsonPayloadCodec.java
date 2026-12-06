package org.moboxmc.MoBoxGame.Lib.Protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.moboxmc.MoBoxGame.Lib.Protocol.Payload.Payload;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 基于 Gson 的类型化载荷编解码实现。
 */
public class GsonPayloadCodec implements PayloadCodec {
    private static final Type MAP_TYPE = new TypeToken<Map<String,Object>>() {
    }.getType();

    private final Gson gson;

    public GsonPayloadCodec() {
        this.gson = new GsonBuilder().disableHtmlEscaping().create();
    }

    @Override
    public Map<String,Object> encode(Payload payload) throws ProtocolException {
        if (payload == null) {
            throw new ProtocolException("载荷不能为空");
        }
        try {
            String json = gson.toJson(payload);
            Map<String,Object> map = gson.fromJson(json,MAP_TYPE);
            if (map == null) {
                return new LinkedHashMap<String,Object>();
            }
            return map;
        } catch (RuntimeException e) {
            throw new ProtocolException("载荷序列化失败",e);
        }
    }

    @Override
    public <T extends Payload> T decode(Map<String,Object> payload, Class<T> type) throws ProtocolException {
        if (payload == null || type == null) {
            throw new ProtocolException("载荷或目标类型为空");
        }
        try {
            String json = gson.toJson(payload);
            T result = gson.fromJson(json,type);
            if (result == null) {
                throw new ProtocolException("载荷解析结果为空");
            }
            return result;
        } catch (RuntimeException e) {
            throw new ProtocolException("载荷反序列化失败",e);
        }
    }
}