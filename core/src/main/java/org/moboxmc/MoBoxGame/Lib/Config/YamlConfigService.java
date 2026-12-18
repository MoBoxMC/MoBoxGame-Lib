package org.moboxmc.MoBoxGame.Lib.Config;

import java.nio.file.Path;

/**
 * 默认 YAML 配置服务。
 *
 * 首次启动释放带中文注释的内置模板；后续只读取，不重写用户文件。
 * Lib 自身使用默认类加载器；子插件使用带 ClassLoader 或 Class<?> 的构造器，
 * 从所属插件 JAR 读取自己的模板资源。
 */
public class YamlConfigService implements ConfigService {
    private static final String DEFAULT_CONFIG_RESOURCE = "moboxgame/lib/config.yml";
    private static final String DEFAULT_MESSAGES_RESOURCE = "moboxgame/lib/messages.yml";

    private final Path dataDirectory;
    private final String messagesResource;
    private final ClassLoader resourceLoader;
    private YamlConfig config;
    private YamlConfig messages;
    private Path messagesPath;

    public YamlConfigService(Path dataDirectory) {
        this(dataDirectory,DEFAULT_CONFIG_RESOURCE,DEFAULT_MESSAGES_RESOURCE,defaultResourceLoader());
    }

    public YamlConfigService(Path dataDirectory, ClassLoader resourceLoader) {
        this(dataDirectory,DEFAULT_CONFIG_RESOURCE,DEFAULT_MESSAGES_RESOURCE,resourceLoader);
    }

    public YamlConfigService(Path dataDirectory, Class<?> resourceAnchor) {
        this(dataDirectory,DEFAULT_CONFIG_RESOURCE,DEFAULT_MESSAGES_RESOURCE,resolveAnchorLoader(resourceAnchor));
    }

    public YamlConfigService(Path dataDirectory, String configResource, String messagesResource) {
        this(dataDirectory,configResource,messagesResource,defaultResourceLoader());
    }

    public YamlConfigService(Path dataDirectory, String configResource, String messagesResource,
                             ClassLoader resourceLoader) {
        if (dataDirectory == null) {
            throw new ConfigException("数据目录不能为空");
        }
        if (resourceLoader == null) {
            throw new ConfigException("模板资源加载器不能为空");
        }
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        this.messagesResource = messagesResource;
        this.resourceLoader = resourceLoader;
        Path configPath = this.dataDirectory.resolve("config.yml");
        ConfigTemplate.copyIfMissing(configPath,configResource,resourceLoader);
        this.config = new YamlConfig(configPath);
        String messagesFile = this.config.getString("messages.file","messages.yml");
        this.messagesPath = resolveInsideDataDirectory(messagesFile);
        ConfigTemplate.copyIfMissing(this.messagesPath,messagesResource,resourceLoader);
        this.messages = new YamlConfig(this.messagesPath);
    }

    public YamlConfigService(Path dataDirectory, String configResource, String messagesResource,
                             Class<?> resourceAnchor) {
        this(dataDirectory,configResource,messagesResource,resolveAnchorLoader(resourceAnchor));
    }

    private static ClassLoader defaultResourceLoader() {
        ClassLoader loader = ConfigTemplate.class.getClassLoader();
        return loader == null ? ClassLoader.getSystemClassLoader() : loader;
    }

    private static ClassLoader resolveAnchorLoader(Class<?> resourceAnchor) {
        if (resourceAnchor == null) {
            throw new ConfigException("模板资源锚点类不能为空");
        }
        ClassLoader loader = resourceAnchor.getClassLoader();
        if (loader == null) {
            throw new ConfigException("模板资源锚点类没有可用类加载器：" + resourceAnchor.getName());
        }
        return loader;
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
            ConfigTemplate.copyIfMissing(newMessagesPath,messagesResource,resourceLoader);
            this.messagesPath = newMessagesPath;
            this.messages = new YamlConfig(newMessagesPath);
        } else {
            this.messages.reload();
        }
    }
}
