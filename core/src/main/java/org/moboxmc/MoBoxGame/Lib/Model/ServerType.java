package org.moboxmc.MoBoxGame.Lib.Model;

/**
 * 服务器类型。
 */
public enum ServerType {
    LOGIN("L"),
    LOBBY("B"),
    GAME("G");

    private final String code;

    ServerType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ServerType fromCode(String code) {
        if (code == null) {
            return null;
        }
        ServerType[] types = values();
        for (int i = 0; i < types.length; i++) {
            if (types[i].code.equalsIgnoreCase(code)) {
                return types[i];
            }
        }
        return null;
    }
}