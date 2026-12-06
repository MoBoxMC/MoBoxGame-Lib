package org.moboxmc.MoBoxGame.Lib.Config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于内存映射的配置视图，用于配置节和测试。
 */
public class MapConfig implements Config {
    private final Map<String,Object> root;

    public MapConfig(Map<String,Object> root) {
        this.root = root == null ? new LinkedHashMap<String,Object>() : root;
    }

    @Override
    public boolean contains(String path) {
        return get(path) != null;
    }

    @Override
    public Object get(String path) {
        return ConfigMaps.get(root,path);
    }

    @Override
    public String getString(String path, String defaultValue) {
        return ConfigMaps.getString(root,path,defaultValue);
    }

    @Override
    public int getInt(String path, int defaultValue) {
        return ConfigMaps.getInt(root,path,defaultValue);
    }

    @Override
    public long getLong(String path, long defaultValue) {
        return ConfigMaps.getLong(root,path,defaultValue);
    }

    @Override
    public boolean getBoolean(String path, boolean defaultValue) {
        return ConfigMaps.getBoolean(root,path,defaultValue);
    }

    @Override
    public List<String> getStringList(String path) {
        return ConfigMaps.getStringList(root,path);
    }

    @Override
    public Config getSection(String path) {
        Object value = get(path);
        if (value instanceof Map) {
            return new MapConfig(ConfigMaps.castMap((Map<?,?>) value));
        }
        return new MapConfig(new LinkedHashMap<String,Object>());
    }

    @Override
    public Map<String,Object> asMap() {
        return root;
    }

    @Override
    public void reload() {
        //内存配置没有底层文件，无需重载
    }
}