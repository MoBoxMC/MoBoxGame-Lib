package org.moboxmc.MoBoxGame.Lib.Config;

import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于 SnakeYAML 的文件配置。
 *
 * 读取时只解析，不写回文件，因此不会丢失用户追加的注释和未知配置项。
 */
public class YamlConfig implements Config {
    private final Path path;
    private final Yaml yaml;
    private Map<String,Object> root;

    public YamlConfig(Path path, Yaml yaml) {
        this.path = path;
        this.yaml = yaml;
        this.root = load(path,yaml);
    }

    private static Map<String,Object> load(Path path, Yaml yaml) {
        if (path == null) {
            throw new ConfigException("配置文件路径不能为空");
        }
        if (!Files.exists(path)) {
            throw new ConfigException("配置文件不存在：" + path);
        }
        InputStream input = null;
        try {
            input = Files.newInputStream(path);
            Object loaded = yaml.load(input);
            if (loaded == null) {
                return new LinkedHashMap<String,Object>();
            }
            if (!(loaded instanceof Map)) {
                throw new ConfigException("配置文件根节点必须是映射：" + path);
            }
            return ConfigMaps.castMap((Map<?,?>) loaded);
        } catch (IOException e) {
            throw new ConfigException("读取配置文件失败：" + path,e);
        } catch (RuntimeException e) {
            if (e instanceof ConfigException) {
                throw e;
            }
            throw new ConfigException("解析配置文件失败：" + path,e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    //关闭失败不覆盖原始异常
                }
            }
        }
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
        this.root = load(path,yaml);
    }

    public Path getPath() {
        return path;
    }
}