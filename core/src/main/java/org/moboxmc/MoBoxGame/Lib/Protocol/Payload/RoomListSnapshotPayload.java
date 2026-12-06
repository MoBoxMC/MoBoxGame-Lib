package org.moboxmc.MoBoxGame.Lib.Protocol.Payload;

import java.util.ArrayList;
import java.util.List;

/**
 * 房间列表快照载荷。
 */
public class RoomListSnapshotPayload implements Payload {
    private String gameId;
    private long generatedAt;
    private List<RoomSummary> rooms = new ArrayList<RoomSummary>();

    public String getGameId() {
        return gameId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public long getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(long generatedAt) {
        this.generatedAt = generatedAt;
    }

    public List<RoomSummary> getRooms() {
        return rooms;
    }

    public void setRooms(List<RoomSummary> rooms) {
        this.rooms = rooms == null ? new ArrayList<RoomSummary>() : rooms;
    }
}