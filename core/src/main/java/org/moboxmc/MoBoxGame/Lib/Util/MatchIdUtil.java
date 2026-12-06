package org.moboxmc.MoBoxGame.Lib.Util;

import java.util.Locale;

/**
 * 比赛短 ID 工具。
 *
 * 比赛 ID 固定为 8 位大写 Base36（0-9、A-Z），用于 MOTD 机器行和跨服消息。
 */
public final class MatchIdUtil {
    public static final int LENGTH = 8;

    private MatchIdUtil() {
    }

    public static boolean isPresent(String matchId) {
        return matchId != null && !matchId.trim().isEmpty();
    }

    /**
     * 严格校验：只接受 8 位大写 Base36。
     */
    public static boolean isValid(String matchId) {
        if (matchId == null) {
            return false;
        }
        String value = matchId.trim();
        if (value.length() != LENGTH) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            boolean digit = current >= '0' && current <= '9';
            boolean upper = current >= 'A' && current <= 'Z';
            if (!digit && !upper) {
                return false;
            }
        }
        return true;
    }

    /**
     * 归一化：去空格并转大写，然后严格校验。
     *
     * @return 空值返回 null
     */
    public static String normalize(String matchId) {
        if (!isPresent(matchId)) {
            return null;
        }
        String value = matchId.trim().toUpperCase(Locale.ROOT);
        if (!isValid(value)) {
            throw new IllegalArgumentException("比赛ID必须是 8 位大写 Base36");
        }
        return value;
    }
}
