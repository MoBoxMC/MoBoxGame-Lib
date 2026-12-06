package org.moboxmc.MoBoxGame.Lib.Bungee;

import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * BungeeCord 日志适配。
 */
public class BungeeLogger implements LibLogger {
    private final Logger logger;
    private volatile boolean debug;

    public BungeeLogger(Logger logger) {
        if (logger == null) {
            throw new IllegalArgumentException("日志器不能为空");
        }
        this.logger = logger;
    }

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void warn(String message) {
        logger.warning(message);
    }

    @Override
    public void error(String message) {
        logger.severe(message);
    }

    @Override
    public void error(String message, Throwable throwable) {
        logger.log(Level.SEVERE,message,throwable);
    }

    @Override
    public void debug(String message) {
        if (debug) {
            logger.info("[DEBUG] " + message);
        }
    }

    @Override
    public boolean isDebug() {
        return debug;
    }

    @Override
    public void setDebug(boolean debug) {
        this.debug = debug;
    }
}