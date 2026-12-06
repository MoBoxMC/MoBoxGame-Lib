package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 排队请求载荷。
 */
public class QueueJoinPayload implements Payload {
    private UUID playerUuid;
    private String gameId;
    private boolean vip;
    private long requestAt;

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public void setPlayerUuid(UUID playerUuid) {
        this.playerUuid = playerUuid;
    }

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public boolean isVip() {
        return vip;
    }

    public void setVip(boolean vip) {
        this.vip = vip;
    }

    public long getRequestAt() {
        return requestAt;
    }

    public void setRequestAt(long requestAt) {
        this.requestAt = requestAt;
    }
}