package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 玩家传送失败载荷。
 */
public class PlayerConnectFailedPayload implements Payload {
    private UUID playerUuid;
    private String gameId;
    private String roomId;
    private String reason;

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

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}