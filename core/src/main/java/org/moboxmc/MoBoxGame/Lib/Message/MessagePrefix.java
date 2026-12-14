package org.moboxmc.MoBoxGame.Lib.Message;

import java.util.concurrent.atomic.AtomicReference;

/**
 * 全局消息前缀提供器。
 *
 * 由共享 Lib 插件启动或重载时，从 Lib 自己的 messages.yml 设置。
 * 业务插件不需要自行设置；YamlMessageService.prefix() 会优先读取这里。
 */
public final class MessagePrefix {
    private static final AtomicReference<String> GLOBAL_PREFIX = new AtomicReference<String>();

    private MessagePrefix() {
    }

    public static String get() {
        return GLOBAL_PREFIX.get();
    }

    public static boolean isSet() {
        return GLOBAL_PREFIX.get() != null;
    }

    public static void set(String prefix) {
        GLOBAL_PREFIX.set(prefix);
    }

    public static void clear() {
        GLOBAL_PREFIX.set(null);
    }
}
