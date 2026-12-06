package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

/**
 * 房间列表请求载荷。
 */
public class RoomListRequestPayload implements Payload {
    private String gameId;

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}