package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

/**
 * 服务器排空通知载荷。
 */
public class ServerDrainingPayload implements Payload {
    private String serverId;
    private String reason;
    private long drainAt;

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public long getDrainAt() {
        return drainAt;
    }

    public void setDrainAt(long drainAt) {
        this.drainAt = drainAt;
    }
}