package org.moboxmc.MoBoxGame.Lib.Model;

/**
 * 游戏房间状态。
 */
public enum GameState {
    BOOTING,
    IDLE,
    WAITING,
    COUNTDOWN,
    RUNNING,
    ENDING,
    RESETTING,
    DRAINING,
    OFFLINE;

    public static GameState fromCode(String code) {
        if (code == null) {
            return null;
        }
        GameState[] states = values();
        for (int i = 0; i < states.length; i++) {
            if (states[i].name().equalsIgnoreCase(code)) {
                return states[i];
            }
        }
        return null;
    }
}