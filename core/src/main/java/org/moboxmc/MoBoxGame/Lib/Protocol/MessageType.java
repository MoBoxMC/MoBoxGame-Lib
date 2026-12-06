package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 第一版跨服消息类型。
 */
public enum MessageType {
    AUTH_SUCCESS,
    AUTH_FAILURE,
    QUEUE_JOIN,
    QUEUE_LEAVE,
    QUEUE_STATUS,
    ROOM_LIST_REQUEST,
    ROOM_LIST_SNAPSHOT,
    ROOM_RESERVE,
    ROOM_RESERVE_RESULT,
    PLAYER_CONNECT,
    PLAYER_CONNECT_FAILED,
    PLAYER_LEAVE_GAME,
    GAME_FINISHED,
    RETURN_TO_LOBBY,
    SERVER_DRAINING;

    /**
     * 按枚举名称解析消息类型。
     *
     * @param code 枚举名称
     * @return 匹配的类型，无法识别时返回 null
     */
    public static MessageType fromCode(String code) {
        if (code == null) {
            return null;
        }
        MessageType[] types = values();
        for (int i = 0; i < types.length; i++) {
            if (types[i].name().equals(code)) {
                return types[i];
            }
        }
        return null;
    }
}
