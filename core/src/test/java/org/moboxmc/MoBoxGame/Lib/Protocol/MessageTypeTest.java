package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MessageTypeTest {
    @Test
    public void shouldParsePlayerLeaveGame() {
        assertEquals(MessageType.PLAYER_LEAVE_GAME,MessageType.fromCode("PLAYER_LEAVE_GAME"));
    }

    @Test
    public void shouldReturnNullForUnknownType() {
        assertNull(MessageType.fromCode("NOT_A_MESSAGE"));
    }
}
