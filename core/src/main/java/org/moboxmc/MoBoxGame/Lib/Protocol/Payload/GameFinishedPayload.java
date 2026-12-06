package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.ArrayList;
import java.util.List;

/**
 * 比赛结束与结算载荷。
 */
public class GameFinishedPayload implements Payload {
    private String matchId;
    private String gameId;
    private String roomId;
    private String mapId;
    private long startedAt;
    private long endedAt;
    private String result;
    private List<MatchPlayerResult> players = new ArrayList<MatchPlayerResult>();

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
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

    public String getMapId() {
        return mapId;
    }

    public void setMapId(String mapId) {
        this.mapId = mapId;
    }

    public long getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(long startedAt) {
        this.startedAt = startedAt;
    }

    public long getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(long endedAt) {
        this.endedAt = endedAt;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public List<MatchPlayerResult> getPlayers() {
        return players;
    }

    public void setPlayers(List<MatchPlayerResult> players) {
        this.players = players == null ? new ArrayList<MatchPlayerResult>() : players;
    }
}