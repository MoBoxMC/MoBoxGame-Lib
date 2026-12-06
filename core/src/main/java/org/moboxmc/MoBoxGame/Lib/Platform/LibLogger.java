package org.moboxmc.MoBoxGame.Lib.Platform;

/**
 * 平台无关日志接口。
 */
public interface LibLogger {
    void info(String message);

    void warn(String message);

    void error(String message);

    void error(String message, Throwable throwable);

    void debug(String message);

    boolean isDebug();

    void setDebug(boolean debug);
}