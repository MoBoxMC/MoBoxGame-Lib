package org.moboxmc.MoBoxGame.Lib.Message;

import org.moboxmc.MoBoxGame.Lib.Config.Config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 基于 YAML 配置的消息服务。
 */
public class YamlMessageService implements MessageService {
    private final Config config;

    public YamlMessageService(Config config) {
        if (config == null) {
            throw new IllegalArgumentException("消息配置不能为空");
        }
        this.config = config;
    }

    @Override
    public String prefix() {
        String globalPrefix = MessagePrefix.get();
        if (globalPrefix != null) {
            return globalPrefix;
        }
        return ColorCode.translate(config.getString("prefix",""));
    }

    @Override
    public boolean contains(String key) {
        return config.contains(key);
    }

    @Override
    public String raw(String key) {
        return config.getString(key,key);
    }

    @Override
    public String get(String key, Object... args) {
        return ColorCode.translate(formatArgs(raw(key),args));
    }

    @Override
    public String get(String key, Map<String,?> placeholders) {
        return ColorCode.translate(formatMap(raw(key),placeholders));
    }

    @Override
    public String getWithPrefix(String key, Object... args) {
        return prefix() + get(key,args);
    }

    @Override
    public List<String> getList(String key) {
        List<String> source = config.getStringList(key);
        List<String> result = new ArrayList<String>(source.size());
        for (int i = 0; i < source.size(); i++) {
            result.add(ColorCode.translate(source.get(i)));
        }
        return result;
    }

    @Override
    public void reload() {
        config.reload();
    }

    private String formatArgs(String template, Object[] args) {
        if (template == null) {
            return null;
        }
        String result = template;
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                result = result.replace("{" + i + "}",args[i] == null ? "" : String.valueOf(args[i]));
            }
        }
        return result;
    }

    private String formatMap(String template, Map<String,?> placeholders) {
        if (template == null) {
            return null;
        }
        String result = template;
        if (placeholders != null) {
            for (Map.Entry<String,?> entry : placeholders.entrySet()) {
                String value = entry.getValue() == null ? "" : String.valueOf(entry.getValue());
                result = result.replace("{" + entry.getKey() + "}",value);
            }
        }
        return result;
    }
}
