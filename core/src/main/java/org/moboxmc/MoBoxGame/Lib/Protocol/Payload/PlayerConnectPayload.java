package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 玩家传送通知载荷。
 */
public class PlayerConnectPayload implements Payload {
    private UUID playerUuid;
    private String gameId;
    private String roomId;
    private String serverId;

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

    public String getServerId() {
        return serverId;
    }

    public void setServerId(String serverId) {
        this.serverId = serverId;
    }
}