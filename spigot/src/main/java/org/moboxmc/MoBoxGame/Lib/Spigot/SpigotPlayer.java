package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.entity.Player;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;

import java.util.UUID;

/**
 * Spigot 玩家视图适配。
 */
public class SpigotPlayer implements PlatformPlayer {
    private final Player player;
    private final String serverId;

    public SpigotPlayer(Player player, String serverId) {
        if (player == null) {
            throw new IllegalArgumentException("玩家不能为空");
        }
        this.player = player;
        this.serverId = serverId;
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
        return serverId;
    }

    @Override
    public boolean isOnline() {
        return player.isOnline();
    }

    @Override
    public void sendMessage(String message) {
        player.sendMessage(message);
    }

    @Override
    public boolean hasPermission(String permission) {
        return player.hasPermission(permission);
    }
}