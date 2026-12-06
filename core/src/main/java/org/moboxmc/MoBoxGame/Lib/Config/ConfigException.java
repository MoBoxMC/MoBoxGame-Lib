package org.moboxmc.MoBoxGame.Lib.Config;

/**
 * 配置读取异常。
 */
public class ConfigException extends RuntimeException {
    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}