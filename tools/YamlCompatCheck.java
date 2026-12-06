import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 共享 Lib JAR 的 YAML 类加载兼容检查。
 *
 * 只把共享 Lib JAR 放入子类加载器，不提供任何 org.yaml.snakeyaml 依赖；
 * 如果 Lib 仍引用服务端原始 SnakeYAML 命名空间，这里会直接失败。
 */
public final class YamlCompatCheck {
    private YamlCompatCheck() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            throw new IllegalArgumentException("用法：YamlCompatCheck <shared-lib.jar>");
        }
        Path jarPath = Paths.get(args[0]).toAbsolutePath().normalize();
        Path yamlPath = Files.createTempFile("moboxgame-lib-yaml", ".yml");
        Files.write(yamlPath,"server-id: compat-01\nmotd:\n  enabled: true\n".getBytes(StandardCharsets.UTF_8));

        URLClassLoader loader = new URLClassLoader(
                new URL[]{jarPath.toUri().toURL()},
                ClassLoader.getSystemClassLoader().getParent());
        Path dataDirectory = null;
        try {
            Class<?> configClass = loader.loadClass("org.moboxmc.MoBoxGame.Lib.Config.YamlConfig");
            Object config = configClass.getConstructor(Path.class).newInstance(yamlPath);
            Method getString = configClass.getMethod("getString",String.class,String.class);
            Method getBoolean = configClass.getMethod("getBoolean",String.class,boolean.class);
            Object serverId = getString.invoke(config,"server-id","");
            Object enabled = getBoolean.invoke(config,"motd.enabled",false);
            if (!"compat-01".equals(serverId)) {
                throw new IllegalStateException("server-id 解析失败：" + serverId);
            }
            if (!Boolean.TRUE.equals(enabled)) {
                throw new IllegalStateException("motd.enabled 解析失败：" + enabled);
            }

            dataDirectory = Files.createTempDirectory("moboxgame-lib-config");
            Class<?> serviceClass = loader.loadClass("org.moboxmc.MoBoxGame.Lib.Config.YamlConfigService");
            Object service = serviceClass.getConstructor(Path.class).newInstance(dataDirectory);
            Object serviceConfig = serviceClass.getMethod("getConfig").invoke(service);
            Object serviceMessages = serviceClass.getMethod("getMessages").invoke(service);
            Class<?> apiConfigClass = loader.loadClass("org.moboxmc.MoBoxGame.Lib.Config.Config");
            Method apiGetString = apiConfigClass.getMethod("getString",String.class,String.class);
            Object templateServerId = apiGetString.invoke(serviceConfig,"server-id","");
            Object prefix = apiGetString.invoke(serviceMessages,"prefix","");
            if (!"server-01".equals(templateServerId)) {
                throw new IllegalStateException("共享配置 server-id 解析失败：" + templateServerId);
            }
            if (!"&b[MoBoxGame] &r".equals(prefix)) {
                throw new IllegalStateException("共享消息 prefix 解析失败：" + prefix);
            }
            System.out.println("YamlCompatCheck OK: " + jarPath.getFileName());
        } finally {
            loader.close();
            deleteDirectory(dataDirectory);
            Files.deleteIfExists(yamlPath);
        }
    }

    private static void deleteDirectory(Path directory) throws IOException {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        if (Files.isDirectory(directory)) {
            DirectoryStream<Path> children = Files.newDirectoryStream(directory);
            try {
                for (Path child : children) {
                    deleteDirectory(child);
                }
            } finally {
                children.close();
            }
        }
        Files.deleteIfExists(directory);
    }
}
