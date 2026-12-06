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
    private String matchId;
    private boolean reconnect;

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

    /**
     * 重连或进入已有比赛时携带的比赛短 ID，可选。
     */
    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    /**
     * 是否为断线重连。旧版代理不传该字段时默认为 false。
     */
    public boolean isReconnect() {
        return reconnect;
    }

    public void setReconnect(boolean reconnect) {
        this.reconnect = reconnect;
    }
}
