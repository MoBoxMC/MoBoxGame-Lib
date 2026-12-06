package org.moboxmc.MoBoxGame.Lib.Model;

import java.util.UUID;

/**
 * 玩家业务资料快照。
 */
public class PlayerProfile {
    private UUID uuid;
    private String username;
    private long points;
    private int level;
    private long experience;
    private int vipLevel;
    private long vipExpiresAt;
    private long updatedAt;

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getPoints() {
        return points;
    }

    public void setPoints(long points) {
        this.points = points;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getExperience() {
        return experience;
    }

    public void setExperience(long experience) {
        this.experience = experience;
    }

    public int getVipLevel() {
        return vipLevel;
    }

    public void setVipLevel(int vipLevel) {
        this.vipLevel = vipLevel;
    }

    public long getVipExpiresAt() {
        return vipExpiresAt;
    }

    public void setVipExpiresAt(long vipExpiresAt) {
        this.vipExpiresAt = vipExpiresAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isVipActive(long now) {
        return vipLevel > 0 && vipExpiresAt > now;
    }
}