package org.moboxmc.MoBoxGame.Lib.Message;

import java.util.List;
import java.util.Map;

/**
 * 统一消息服务接口。
 */
public interface MessageService {
    String prefix();

    boolean contains(String key);

    String raw(String key);

    String get(String key, Object... args);

    String get(String key, Map<String,?> placeholders);

    String getWithPrefix(String key, Object... args);

    List<String> getList(String key);

    void reload();
}