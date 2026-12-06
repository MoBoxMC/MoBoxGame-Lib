package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.UUID;

/**
 * 玩家主动离开游戏载荷。
 *
 * 该消息表示玩家通过 /lobby 等主动操作离开当前游戏，不是网络断线。
 * 游戏服收到后应按主动离开处理，不建立断线重连保留。
 */
public class PlayerLeaveGamePayload implements Payload {
    private UUID playerUuid;
    private String gameId;
    private String roomId;
    private String matchId;
    private String reason;
    private long leaveAt;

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

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public long getLeaveAt() {
        return leaveAt;
    }

    public void setLeaveAt(long leaveAt) {
        this.leaveAt = leaveAt;
    }
}
