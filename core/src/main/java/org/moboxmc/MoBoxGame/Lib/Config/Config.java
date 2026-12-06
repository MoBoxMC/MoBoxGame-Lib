package org.moboxmc.MoBoxGame.Lib.Config;

import java.util.List;
import java.util.Map;

/**
 * 只读配置访问接口。
 *
 * 键使用点号路径，例如 protocol.channel。
 */
public interface Config {
    boolean contains(String path);

    Object get(String path);

    String getString(String path, String defaultValue);

    int getInt(String path, int defaultValue);

    long getLong(String path, long defaultValue);

    boolean getBoolean(String path, boolean defaultValue);

    List<String> getStringList(String path);

    Config getSection(String path);

    Map<String,Object> asMap();

    /**
     * 重新读取配置。内存配置实现为空操作。
     */
    void reload();
}