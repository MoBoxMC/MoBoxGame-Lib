package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.junit.Test;

import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NetworkMessageCodecTest {
    private final GsonMessageCodec codec = new GsonMessageCodec();

    @Test
    public void shouldRoundTripEnvelope() throws Exception {
        UUID playerId = UUID.randomUUID();
        NetworkMessage message = NetworkMessage.create(MessageType.QUEUE_JOIN,"lobby-01","proxy");
        message.put("playerUuid",playerId.toString());
        message.put("gameId","bedwars");

        NetworkMessage decoded = codec.decode(codec.encode(message));

        assertEquals(ProtocolVersion.CURRENT,decoded.getVersion());
        assertEquals(message.getMessageId(),decoded.getMessageId());
        assertEquals(MessageType.QUEUE_JOIN,decoded.getType());
        assertEquals("lobby-01",decoded.getSource());
        assertEquals("proxy",decoded.getTarget());
        assertEquals(playerId.toString(),decoded.getString("playerUuid"));
        assertEquals("bedwars",decoded.getString("gameId"));
        assertTrue(decoded.isValid());
        assertTrue(decoded.isCompatible());
    }

    @Test
    public void shouldRejectIncompleteMessage() throws Exception {
        NetworkMessage message = new NetworkMessage();
        message.setVersion(ProtocolVersion.CURRENT);
        message.setMessageId(UUID.randomUUID().toString());
        message.setType(MessageType.AUTH_SUCCESS);
        message.setSource("login-01");
        message.setTarget("proxy");
        message.setTimestamp(System.currentTimeMillis());
        assertTrue(message.isValid());

        message.setSource("");
        assertFalse(message.isValid());
    }

    @Test(expected = ProtocolException.class)
    public void shouldRejectEmptyData() throws Exception {
        codec.decode(new byte[0]);
    }
}