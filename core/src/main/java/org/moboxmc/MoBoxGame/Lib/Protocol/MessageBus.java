package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 跨服消息总线。
 *
 * 接收原始插件消息后异步解码与分发；发送失败只记录日志，不抛到主线程。
 */
public class MessageBus implements RawMessageHandler {
    private final PlatformAdapter platform;
    private final MessageCodec codec;
    private final String channel;
    private final Map<MessageType,List<MessageHandler>> handlers;
    private final List<MessageHandler> globalHandlers;
    private volatile MessageSourceValidator sourceValidator;
    private volatile boolean started;

    public MessageBus(PlatformAdapter platform, MessageCodec codec, String channel) {
        if (platform == null) {
            throw new IllegalArgumentException("平台适配器不能为空");
        }
        if (codec == null) {
            throw new IllegalArgumentException("消息编解码器不能为空");
        }
        if (channel == null || channel.trim().isEmpty()) {
            throw new IllegalArgumentException("消息通道不能为空");
        }
        this.platform = platform;
        this.codec = codec;
        this.channel = channel;
        this.handlers = new ConcurrentHashMap<MessageType,List<MessageHandler>>();
        this.globalHandlers = new CopyOnWriteArrayList<MessageHandler>();
    }

    public void start() {
        if (started) {
            return;
        }
        platform.getMessenger().registerIncoming(channel,this);
        started = true;
        platform.getLogger().info("跨服消息通道已注册：" + channel);
    }

    public void stop() {
        if (!started) {
            return;
        }
        platform.getMessenger().unregisterIncoming(channel);
        started = false;
        platform.getLogger().info("跨服消息通道已注销：" + channel);
    }

    public void register(MessageType type, MessageHandler handler) {
        if (type == null || handler == null) {
            return;
        }
        List<MessageHandler> list = handlers.get(type);
        if (list == null) {
            List<MessageHandler> created = new CopyOnWriteArrayList<MessageHandler>();
            List<MessageHandler> existing = handlers.putIfAbsent(type,created);
            list = existing == null ? created : existing;
        }
        if (!list.contains(handler)) {
            list.add(handler);
        }
    }

    public void registerGlobal(MessageHandler handler) {
        if (handler != null && !globalHandlers.contains(handler)) {
            globalHandlers.add(handler);
        }
    }

    /**
     * 注销某个消息类型的处理器，供业务插件停用时清理。
     */
    public void unregister(MessageType type, MessageHandler handler) {
        if (type == null || handler == null) {
            return;
        }
        List<MessageHandler> list = handlers.get(type);
        if (list == null) {
            return;
        }
        list.remove(handler);
        if (list.isEmpty()) {
            handlers.remove(type,list);
        }
    }

    /**
     * 从所有消息类型和全局处理器中注销同一个处理器。
     */
    public void unregister(MessageHandler handler) {
        if (handler == null) {
            return;
        }
        for (Map.Entry<MessageType,List<MessageHandler>> entry : handlers.entrySet()) {
            List<MessageHandler> list = entry.getValue();
            list.remove(handler);
            if (list.isEmpty()) {
                handlers.remove(entry.getKey(),list);
            }
        }
        globalHandlers.remove(handler);
    }

    /**
     * 清空全部处理器。仅供共享 Lib 插件停用或整体重载时使用。
     */
    public void clearHandlers() {
        handlers.clear();
        globalHandlers.clear();
    }

    public void setSourceValidator(MessageSourceValidator sourceValidator) {
        this.sourceValidator = sourceValidator;
    }

    public boolean sendToProxy(UUID playerId, NetworkMessage message) {
        if (playerId == null) {
            platform.getLogger().warn("发送到代理失败：玩家 ID 为空");
            return false;
        }
        byte[] data = encode(message);
        if (data == null) {
            return false;
        }
        try {
            platform.getMessenger().sendToProxy(playerId,channel,data);
            return true;
        } catch (RuntimeException e) {
            platform.getLogger().error("发送到代理失败",e);
            return false;
        }
    }

    public boolean sendToServer(String serverId, NetworkMessage message) {
        if (serverId == null || serverId.trim().isEmpty()) {
            platform.getLogger().warn("发送到后端失败：服务器 ID 为空");
            return false;
        }
        byte[] data = encode(message);
        if (data == null) {
            return false;
        }
        try {
            platform.getMessenger().sendToServer(serverId,channel,data);
            return true;
        } catch (RuntimeException e) {
            platform.getLogger().error("发送到后端失败：" + serverId,e);
            return false;
        }
    }

    public boolean sendToPlayer(UUID playerId, NetworkMessage message) {
        if (playerId == null) {
            platform.getLogger().warn("发送到玩家失败：玩家 ID 为空");
            return false;
        }
        byte[] data = encode(message);
        if (data == null) {
            return false;
        }
        try {
            platform.getMessenger().sendToPlayer(playerId,channel,data);
            return true;
        } catch (RuntimeException e) {
            platform.getLogger().error("发送到玩家失败：" + playerId,e);
            return false;
        }
    }

    private byte[] encode(NetworkMessage message) {
        try {
            return codec.encode(message);
        } catch (ProtocolException e) {
            platform.getLogger().error("跨服消息编码失败：" + e.getMessage(),e);
            return null;
        }
    }

    @Override
    public void handle(RawMessage rawMessage) {
        if (!started || rawMessage == null) {
            return;
        }
        NetworkMessage message;
        try {
            message = codec.decode(rawMessage.getData());
        } catch (ProtocolException e) {
            platform.getLogger().warn("跨服消息解析失败：" + e.getMessage());
            return;
        }
        if (!message.isCompatible()) {
            platform.getLogger().warn("跨服消息协议版本不匹配：本机 " + ProtocolVersion.CURRENT + "，收到 " + message.getVersion());
            return;
        }
        MessageSourceValidator validator = this.sourceValidator;
        if (validator != null && !validator.isAllowed(message,rawMessage)) {
            platform.getLogger().warn("跨服消息来源校验失败：" + message.getType() + " / " + message.getSource());
            return;
        }
        try {
            platform.getScheduler().runAsync(new Runnable() {
                @Override
                public void run() {
                    dispatch(message);
                }
            });
        } catch (RuntimeException e) {
            platform.getLogger().error("跨服消息调度失败：" + message.getType(),e);
        }
    }

    private void dispatch(NetworkMessage message) {
        List<MessageHandler> targets = new ArrayList<MessageHandler>();
        targets.addAll(globalHandlers);
        List<MessageHandler> typed = handlers.get(message.getType());
        if (typed != null) {
            targets.addAll(typed);
        }
        if (targets.isEmpty()) {
            platform.getLogger().debug("没有处理器接收跨服消息：" + message.getType());
            return;
        }
        for (int i = 0; i < targets.size(); i++) {
            MessageHandler handler = targets.get(i);
            try {
                handler.handle(message);
            } catch (Exception e) {
                platform.getLogger().error("处理跨服消息失败：" + message.getType(),e);
            }
        }
    }

    public String getChannel() {
        return channel;
    }

    public boolean isStarted() {
        return started;
    }
}
