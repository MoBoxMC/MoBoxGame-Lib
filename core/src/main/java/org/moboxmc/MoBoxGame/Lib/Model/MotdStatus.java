package org.moboxmc.MoBoxGame.Lib.Model;

/**
 * MOTD 机器行对应的房间状态。
 */
public class MotdStatus {
    private ServerType serverType;
    private String gameId;
    private String roomId;
    private GameState state;
    private int online;
    private int reserved;
    private int max;
    private String mapId;
    private String matchId;

    public boolean isValid() {
        return serverType != null
                && state != null
                && online >= 0
                && reserved >= 0
                && max >= 0
                && online <= max;
    }

    public ServerType getServerType() {
        return serverType;
    }

    public void setServerType(ServerType serverType) {
        this.serverType = serverType;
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

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public int getOnline() {
        return online;
    }

    public void setOnline(int online) {
        this.online = online;
    }

    public int getReserved() {
        return reserved;
    }

    public void setReserved(int reserved) {
        this.reserved = reserved;
    }

    public int getMax() {
        return max;
    }

    public void setMax(int max) {
        this.max = max;
    }

    public String getMapId() {
        return mapId;
    }

    public void setMapId(String mapId) {
        this.mapId = mapId;
    }

    /**
     * 当前比赛短 ID，可选。旧格式机器行没有该字段时为 null。
     */
    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }
}
