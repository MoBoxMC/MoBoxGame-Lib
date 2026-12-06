package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 协议编解码异常。
 */
public class ProtocolException extends Exception {
    public ProtocolException(String message) {
        super(message);
    }

    public ProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}