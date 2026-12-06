package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 排队状态载荷。
 */
public class QueueStatusPayload implements Payload {
    private UUID playerUuid;
    private String gameId;
    private int position;
    private long estimatedWaitMillis;
    private String status;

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

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public long getEstimatedWaitMillis() {
        return estimatedWaitMillis;
    }

    public void setEstimatedWaitMillis(long estimatedWaitMillis) {
        this.estimatedWaitMillis = estimatedWaitMillis;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}