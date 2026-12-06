package org.moboxmc.MoBoxGame.Lib.Config;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.nio.file.Path;

/**
 * 默认 YAML 配置服务。
 *
 * 首次启动释放带中文注释的内置模板；后续只读取，不重写用户文件。
 */
@SuppressWarnings("deprecation")
public class YamlConfigService implements ConfigService {
    private static final String DEFAULT_CONFIG_RESOURCE = "moboxgame/lib/config.yml";
    private static final String DEFAULT_MESSAGES_RESOURCE = "moboxgame/lib/messages.yml";

    private final Path dataDirectory;
    private final String messagesResource;
    private final Yaml yaml;
    private YamlConfig config;
    private YamlConfig messages;
    private Path messagesPath;

    public YamlConfigService(Path dataDirectory) {
        this(dataDirectory,DEFAULT_CONFIG_RESOURCE,DEFAULT_MESSAGES_RESOURCE);
    }

    public YamlConfigService(Path dataDirectory, String configResource, String messagesResource) {
        if (dataDirectory == null) {
            throw new ConfigException("数据目录不能为空");
        }
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        this.messagesResource = messagesResource;
        this.yaml = new Yaml(new SafeConstructor());
        Path configPath = this.dataDirectory.resolve("config.yml");
        ConfigTemplate.copyIfMissing(configPath,configResource);
        this.config = new YamlConfig(configPath,this.yaml);
        String messagesFile = this.config.getString("messages.file","messages.yml");
        this.messagesPath = resolveInsideDataDirectory(messagesFile);
        ConfigTemplate.copyIfMissing(this.messagesPath,messagesResource);
        this.messages = new YamlConfig(this.messagesPath,this.yaml);
    }

    private Path resolveInsideDataDirectory(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "messages.yml";
        }
        Path resolved = dataDirectory.resolve(fileName).normalize();
        if (!resolved.startsWith(dataDirectory)) {
            throw new ConfigException("消息文件必须位于数据目录内：" + fileName);
        }
        return resolved;
    }

    @Override
    public Path getDataDirectory() {
        return dataDirectory;
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public Config getMessages() {
        return messages;
    }

    @Override
    public void reload() {
        this.config.reload();
        String messagesFile = this.config.getString("messages.file","messages.yml");
        Path newMessagesPath = resolveInsideDataDirectory(messagesFile);
        if (!newMessagesPath.equals(this.messagesPath)) {
            ConfigTemplate.copyIfMissing(newMessagesPath,messagesResource);
            this.messagesPath = newMessagesPath;
            this.messages = new YamlConfig(newMessagesPath,this.yaml);
        } else {
            this.messages.reload();
        }
    }
}