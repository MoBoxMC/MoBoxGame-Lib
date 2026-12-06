package org.moboxmc.MoBoxGame.Lib.Protocol;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 跨服消息统一信封。
 *
 * target 约定：
 *   proxy                 发往代理层
 *   server:&lt;serverId&gt;    发往指定后端服务器
 *   player:&lt;uuid&gt;        发往指定玩家
 */
public class NetworkMessage {
    private int version;
    private String messageId;
    private MessageType type;
    private String source;
    private String target;
    private long timestamp;
    private Map<String,Object> payload;

    public NetworkMessage() {
        this.payload = new LinkedHashMap<String,Object>();
    }

    /**
     * 创建一条有效消息，自动生成消息 ID 和时间戳。
     */
    public static NetworkMessage create(MessageType type, String source, String target) {
        NetworkMessage message = new NetworkMessage();
        message.version = ProtocolVersion.CURRENT;
        message.messageId = UUID.randomUUID().toString();
        message.type = type;
        message.source = source;
        message.target = target;
        message.timestamp = System.currentTimeMillis();
        return message;
    }

    /**
     * 响应一条请求消息，自动把目标设为请求来源。
     */
    public static NetworkMessage reply(NetworkMessage request, MessageType type, String source) {
        if (request == null) {
            throw new IllegalArgumentException("请求消息不能为空");
        }
        NetworkMessage message = create(type, source, request.getSource());
        message.put("requestMessageId", request.getMessageId());
        return message;
    }

    /**
     * 校验信封必填字段。
     */
    public boolean isValid() {
        return version > 0
                && messageId != null && !messageId.trim().isEmpty()
                && type != null
                && source != null && !source.trim().isEmpty()
                && target != null && !target.trim().isEmpty()
                && timestamp > 0;
    }

    /**
     * 检查协议版本是否与当前 Lib 一致。
     */
    public boolean isCompatible() {
        return version == ProtocolVersion.CURRENT;
    }

    public NetworkMessage put(String key, Object value) {
        if (key == null) {
            return this;
        }
        if (payload == null) {
            payload = new LinkedHashMap<String,Object>();
        }
        payload.put(key,value);
        return this;
    }

    public Object get(String key) {
        if (payload == null || key == null) {
            return null;
        }
        return payload.get(key);
    }

    public String getString(String key) {
        Object value = get(key);
        return value == null ? null : String.valueOf(value);
    }

    public int getInt(String key, int defaultValue) {
        Object value = get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public long getLong(String key, long defaultValue) {
        Object value = get(key);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value != null) {
            try {
                return Long.parseLong(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        Object value = get(key);
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value != null) {
            return Boolean.parseBoolean(String.valueOf(value));
        }
        return defaultValue;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String,Object> getPayload() {
        return payload;
    }

    public void setPayload(Map<String,Object> payload) {
        this.payload = payload == null ? new LinkedHashMap<String,Object>() : payload;
    }
}