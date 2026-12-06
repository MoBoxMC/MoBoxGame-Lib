package org.moboxmc.MoBoxGame.Lib.Util;

/**
 * 时间格式化工具。
 */
public final class TimeUtil {
    private TimeUtil() {
    }

    public static long now() {
        return System.currentTimeMillis();
    }

    public static String formatDuration(long millis) {
        if (millis <= 0) {
            return "0秒";
        }
        long totalSeconds = millis / 1000L;
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        if (hours > 0) {
            return hours + "小时" + minutes + "分" + seconds + "秒";
        }
        if (minutes > 0) {
            return minutes + "分" + seconds + "秒";
        }
        return seconds + "秒";
    }
}