package org.moboxmc.MoBoxGame.Lib.Motd;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Model.GameState;
import org.moboxmc.MoBoxGame.Lib.Model.MotdStatus;
import org.moboxmc.MoBoxGame.Lib.Model.ServerType;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DefaultMotdCodecTest {
    private final DefaultMotdCodec codec = new DefaultMotdCodec();

    @Test
    public void shouldEncodeAndDecode() {
        MotdStatus status = new MotdStatus();
        status.setServerType(ServerType.GAME);
        status.setGameId("hunter");
        status.setRoomId("01");
        status.setState(GameState.WAITING);
        status.setOnline(3);
        status.setReserved(2);
        status.setMax(8);
        status.setMapId("map01");

        String line = codec.encode(status);
        assertEquals("MBG|G|hunter|01|WAITING|3|2|8|map01",line);

        MotdParseResult result = codec.decode(line);
        assertTrue(result.isAvailable());
        assertNotNull(result.getStatus());
        assertEquals(ServerType.GAME,result.getStatus().getServerType());
        assertEquals(GameState.WAITING,result.getStatus().getState());
        assertEquals(3,result.getStatus().getOnline());
        assertEquals(2,result.getStatus().getReserved());
        assertEquals(8,result.getStatus().getMax());
        assertEquals("map01",result.getStatus().getMapId());
    }

    @Test
    public void shouldReturnUnavailableForMalformedLine() {
        MotdParseResult result = codec.decode("MBG|G|hunter");
        assertFalse(result.isAvailable());
        assertNotNull(result.getError());
    }

    @Test
    public void shouldReturnUnavailableWhenOnlineExceedsMax() {
        MotdParseResult result = codec.decode("MBG|G|hunter|01|WAITING|9|2|8|map01");
        assertFalse(result.isAvailable());
    }
}