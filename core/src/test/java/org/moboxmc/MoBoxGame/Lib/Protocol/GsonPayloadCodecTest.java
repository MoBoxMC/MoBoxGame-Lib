package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Protocol.Payload.PlayerConnectPayload;
import org.moboxmc.MoBoxGame.Lib.Protocol.Payload.PlayerLeaveGamePayload;
import org.moboxmc.MoBoxGame.Lib.Protocol.Payload.QueueJoinPayload;

import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class GsonPayloadCodecTest {
    private final GsonPayloadCodec codec = new GsonPayloadCodec();

    @Test
    public void shouldRoundTripTypedPayload() throws Exception {
        UUID playerId = UUID.randomUUID();
        QueueJoinPayload payload = new QueueJoinPayload();
        payload.setPlayerUuid(playerId);
        payload.setGameId("bedwars");
        payload.setVip(true);
        payload.setRequestAt(1765000000000L);

        Map<String,Object> map = codec.encode(payload);
        QueueJoinPayload decoded = codec.decode(map,QueueJoinPayload.class);

        assertEquals(playerId,decoded.getPlayerUuid());
        assertEquals("bedwars",decoded.getGameId());
        assertTrue(decoded.isVip());
        assertEquals(1765000000000L,decoded.getRequestAt());
    }

    @Test
    public void shouldRoundTripPlayerLeaveGamePayload() throws Exception {
        UUID playerId = UUID.randomUUID();
        PlayerLeaveGamePayload payload = new PlayerLeaveGamePayload();
        payload.setPlayerUuid(playerId);
        payload.setGameId("hunter");
        payload.setRoomId("01");
        payload.setMatchId("A7K2M9Q1");
        payload.setReason("lobby_command");
        payload.setLeaveAt(1765000000000L);

        PlayerLeaveGamePayload decoded = codec.decode(codec.encode(payload),PlayerLeaveGamePayload.class);

        assertEquals(playerId,decoded.getPlayerUuid());
        assertEquals("hunter",decoded.getGameId());
        assertEquals("01",decoded.getRoomId());
        assertEquals("A7K2M9Q1",decoded.getMatchId());
        assertEquals("lobby_command",decoded.getReason());
        assertEquals(1765000000000L,decoded.getLeaveAt());
    }

    @Test
    public void shouldRoundTripReconnectFields() throws Exception {
        UUID playerId = UUID.randomUUID();
        PlayerConnectPayload payload = new PlayerConnectPayload();
        payload.setPlayerUuid(playerId);
        payload.setGameId("hunter");
        payload.setRoomId("01");
        payload.setServerId("hunter-01");
        payload.setMatchId("A7K2M9Q1");
        payload.setReconnect(true);

        PlayerConnectPayload decoded = codec.decode(codec.encode(payload),PlayerConnectPayload.class);

        assertEquals(playerId,decoded.getPlayerUuid());
        assertEquals("hunter-01",decoded.getServerId());
        assertEquals("A7K2M9Q1",decoded.getMatchId());
        assertTrue(decoded.isReconnect());
    }
}
