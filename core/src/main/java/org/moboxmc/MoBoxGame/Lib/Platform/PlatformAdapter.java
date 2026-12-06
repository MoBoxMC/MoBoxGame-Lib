package org.moboxmc.MoBoxGame.Lib.Platform;

import java.util.Collection;
import java.util.UUID;

/**
 * 平台适配入口。
 *
 * 每个插件在启用时创建自己的 PlatformAdapter，不依赖全局单例。
 */
public interface PlatformAdapter {
    String getServerId();

    LibLogger getLogger();

    LibScheduler getScheduler();

    PluginMessenger getMessenger();

    PlatformPlayer getPlayer(UUID uuid);

    PlatformPlayer getPlayer(String name);

    Collection<PlatformPlayer> getOnlinePlayers();
}