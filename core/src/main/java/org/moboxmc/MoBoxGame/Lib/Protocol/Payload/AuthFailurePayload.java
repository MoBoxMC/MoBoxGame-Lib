package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 登录失败通知载荷。
 */
public class AuthFailurePayload implements Payload {
    private UUID playerUuid;
    private String username;
    private String reason;
    private long retryAfterMillis;

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public void setPlayerUuid(UUID playerUuid) {
        this.playerUuid = playerUuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public long getRetryAfterMillis() {
        return retryAfterMillis;
    }

    public void setRetryAfterMillis(long retryAfterMillis) {
        this.retryAfterMillis = retryAfterMillis;
    }
}