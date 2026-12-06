package org.moboxmc.MoBoxGame.Lib.Config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 配置路径读取工具。
 */
final class ConfigMaps {
    private ConfigMaps() {
    }

    static Object get(Map<String,Object> root, String path) {
        if (root == null || path == null || path.trim().isEmpty()) {
            return null;
        }
        String[] parts = path.split("\\.");
        Object current = root;
        for (int i = 0; i < parts.length; i++) {
            if (!(current instanceof Map)) {
                return null;
            }
            Map<?,?> currentMap = (Map<?,?>) current;
            current = currentMap.get(parts[i]);
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    static String getString(Map<String,Object> root, String path, String defaultValue) {
        Object value = get(root,path);
        return value == null ? defaultValue : String.valueOf(value);
    }

    static int getInt(Map<String,Object> root, String path, int defaultValue) {
        Object value = get(root,path);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    static long getLong(Map<String,Object> root, String path, long defaultValue) {
        Object value = get(root,path);
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        if (value != null) {
            try {
                return Long.parseLong(String.valueOf(value));
            } catch (NumberFormatException ignored) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    static boolean getBoolean(Map<String,Object> root, String path, boolean defaultValue) {
        Object value = get(root,path);
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value != null) {
            return Boolean.parseBoolean(String.valueOf(value));
        }
        return defaultValue;
    }

    static List<String> getStringList(Map<String,Object> root, String path) {
        Object value = get(root,path);
        if (value instanceof List) {
            List<?> source = (List<?>) value;
            List<String> result = new ArrayList<String>(source.size());
            for (int i = 0; i < source.size(); i++) {
                Object item = source.get(i);
                result.add(item == null ? "" : String.valueOf(item));
            }
            return result;
        }
        if (value != null) {
            return Collections.singletonList(String.valueOf(value));
        }
        return Collections.emptyList();
    }

    static Map<String,Object> castMap(Map<?,?> source) {
        Map<String,Object> result = new LinkedHashMap<String,Object>();
        if (source == null) {
            return result;
        }
        for (Map.Entry<?,?> entry : source.entrySet()) {
            if (entry.getKey() == null) {
                continue;
            }
            result.put(String.valueOf(entry.getKey()),normalize(entry.getValue()));
        }
        return result;
    }

    private static Object normalize(Object value) {
        if (value instanceof Map) {
            return castMap((Map<?,?>) value);
        }
        if (value instanceof List) {
            List<?> source = (List<?>) value;
            List<Object> result = new ArrayList<Object>(source.size());
            for (int i = 0; i < source.size(); i++) {
                result.add(normalize(source.get(i)));
            }
            return result;
        }
        return value;
    }
}