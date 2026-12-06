package org.moboxmc.MoBoxGame.Lib.Protocol;

import java.util.Arrays;

/**
 * 平台适配层收到的原始插件消息。
 */
public class RawMessage {
    private final String channel;
    private final String senderId;
    private final byte[] data;

    public RawMessage(String channel, String senderId, byte[] data) {
        this.channel = channel;
        this.senderId = senderId;
        this.data = data == null ? new byte[0] : Arrays.copyOf(data,data.length);
    }

    public String getChannel() {
        return channel;
    }

    public String getSenderId() {
        return senderId;
    }

    public byte[] getData() {
        return Arrays.copyOf(data,data.length);
    }
}