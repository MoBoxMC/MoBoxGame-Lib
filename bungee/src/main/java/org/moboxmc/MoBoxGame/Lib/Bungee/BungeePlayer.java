package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.connection.ProxiedPlayer;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;

import java.util.UUID;

/**
 * BungeeCord 玩家视图适配。
 */
public class BungeePlayer implements PlatformPlayer {
    private final ProxiedPlayer player;
    private final String fallbackServerId;

    public BungeePlayer(ProxiedPlayer player, String fallbackServerId) {
        if (player == null) {
            throw new IllegalArgumentException("玩家不能为空");
        }
        this.player = player;
        this.fallbackServerId = fallbackServerId;
    }

    @Override
    public UUID getUniqueId() {
        return player.getUniqueId();
    }

    @Override
    public String getName() {
        return player.getName();
    }

    @Override
    public String getServerId() {
        if (player.getServer() != null) {
            return player.getServer().getInfo().getName();
        }
        return fallbackServerId;
    }

    @Override
    public boolean isOnline() {
        return player.isConnected();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void sendMessage(String message) {
        player.sendMessage(message);
    }

    @Override
    public boolean hasPermission(String permission) {
        return player.hasPermission(permission);
    }
}