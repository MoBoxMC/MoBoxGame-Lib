package org.moboxmc.MoBoxGame.Lib.Platform;

import java.util.UUID;

/**
 * 平台无关玩家视图。
 */
public interface PlatformPlayer {
    UUID getUniqueId();

    String getName();

    String getServerId();

    boolean isOnline();

    void sendMessage(String message);

    boolean hasPermission(String permission);
}