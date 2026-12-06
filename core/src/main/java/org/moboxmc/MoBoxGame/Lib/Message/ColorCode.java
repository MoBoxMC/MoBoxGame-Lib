package org.moboxmc.MoBoxGame.Lib.Message;

/**
 * 颜色代码工具。
 *
 * 统一把 &amp; 转换为 Minecraft 的 § 颜色控制符，避免各插件各写一套。
 */
public final class ColorCode {
    private static final char SECTION = '\u00A7';
    private static final String CODES = "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx";

    private ColorCode() {
    }

    public static String translate(String text) {
        if (text == null) {
            return null;
        }
        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length - 1; i++) {
            if (chars[i] == '&' && CODES.indexOf(chars[i + 1]) >= 0) {
                chars[i] = SECTION;
            }
        }
        return new String(chars);
    }

    public static String strip(String text) {
        if (text == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == SECTION && i + 1 < text.length() && CODES.indexOf(text.charAt(i + 1)) >= 0) {
                i++;
                continue;
            }
            builder.append(current);
        }
        return builder.toString();
    }
}