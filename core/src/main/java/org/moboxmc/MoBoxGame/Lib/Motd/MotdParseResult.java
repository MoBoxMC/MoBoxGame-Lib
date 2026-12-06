package org.moboxmc.MoBoxGame.Lib.Motd;

import org.moboxmc.MoBoxGame.Lib.Model.MotdStatus;

/**
 * MOTD 解析结果。
 */
public final class MotdParseResult {
    private final boolean available;
    private final MotdStatus status;
    private final String error;

    private MotdParseResult(boolean available, MotdStatus status, String error) {
        this.available = available;
        this.status = status;
        this.error = error;
    }

    public static MotdParseResult success(MotdStatus status) {
        return new MotdParseResult(true,status,null);
    }

    public static MotdParseResult failure(String error) {
        return new MotdParseResult(false,null,error);
    }

    public boolean isAvailable() {
        return available;
    }

    public MotdStatus getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }
}