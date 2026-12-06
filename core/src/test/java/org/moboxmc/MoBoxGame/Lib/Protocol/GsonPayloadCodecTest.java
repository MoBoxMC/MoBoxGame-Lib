package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.junit.Test;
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
}