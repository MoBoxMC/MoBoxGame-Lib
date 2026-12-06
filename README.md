# MoBoxGame-Lib

MoBoxGame 系列插件的公共基础库，采用 Maven 多模块结构。

## 模块

| 模块 | 说明 | 产物 |
|---|---|---|
| `core` | 跨平台公共模型、配置、消息、协议、MOTD 编解码与工具类 | Maven 依赖 |
| `bungee` | BungeeCord 适配层 + 核心类 | 可独立部署的共享 Lib 插件 |
| `spigot` | Spigot 适配层 + 核心类 | 可独立部署的共享 Lib 插件 |

## 共享 Lib 部署方式

- Spigot 后端只安装 `MoBoxGame-Lib-Spigot-*.jar`。
- BungeeCord 代理只安装 `MoBoxGame-Lib-Bungee-*.jar`。
- 同一个服务端不要同时安装 Spigot 和 Bungee 两个 Lib JAR。
- 首次启动后修改 `plugins/MoBoxGame-Lib/config.yml` 的 `server-id`，与 Proxy 配置中的服务器名保持一致。
- 其他插件不再把 Lib 打进自己的 JAR，统一依赖已部署的 `MoBoxGame-Lib` 插件。

## 业务插件依赖约定

Spigot 插件：

```xml
<dependency>
  <groupId>org.moboxmc</groupId>
  <artifactId>MoBoxGame-Lib-Spigot</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <scope>provided</scope>
</dependency>
```

BungeeCord 插件：

```xml
<dependency>
  <groupId>org.moboxmc</groupId>
  <artifactId>MoBoxGame-Lib-Bungee</artifactId>
  <version>0.1.0-SNAPSHOT</version>
  <scope>provided</scope>
</dependency>
```

描述文件：

- Spigot `plugin.yml`：`depend: [MoBoxGame-Lib]` 或 `softdepend: [MoBoxGame-Lib]`
- Bungee `bungee.yml`：`depends: [MoBoxGame-Lib]` 或 `softDepends: [MoBoxGame-Lib]`

不要使用 shade 把 `MoBoxGame-Lib-*` 打进业务插件。

## 运行时获取 Lib

Spigot 首选服务注册：

```java
LibApi lib = Bukkit.getServicesManager().load(LibApi.class);
```

也可以把 `MoBoxGame-Lib` 插件实例转换为 `SpigotLibProvider`。

BungeeCord 使用插件实例：

```java
Plugin plugin = ProxyServer.getInstance().getPluginManager().getPlugin("MoBoxGame-Lib");
LibApi lib = ((BungeeLibProvider) plugin).getLibApi();
```

业务插件不要自行 `new MoBoxGameLib`，也不要新增 `getInstance()` 静态单例。

## SnakeYAML 兼容说明

- 旧写法：`new YamlConfig(path,new Yaml(new SafeConstructor()))`。
- 新写法：`new YamlConfig(path)`。
- 优先写法：使用 `YamlConfigService` 加载配置与消息文件。
- `YamlConfigService` 与 `YamlMessageService` 的公共 API 保持不变。
- Paper 26.3 等现代服务端的 SnakeYAML 2.x 不再影响 Lib，因为共享插件使用私有重定位的 1.33。

## 技术基线

- 代码风格保持 Java 8：不使用 Lombok、`var`、`stream`、`record` 等写法。
- 公共模块编译目标为 Java 8 字节码。
- 配置与消息模板使用中文注释。
- 跨服消息协议版本为 `1`，通道为 `moboxgame:network`。
- `core` 的 Gson 与 SnakeYAML 在编译期以 `provided` 方式声明。
- 共享 Spigot/Bungee 插件内置 SnakeYAML 1.33，并重定位到 `org.moboxmc.MoBoxGame.Lib.Shaded.SnakeYaml`；Gson 仍使用服务端提供版本。
- 业务插件不要自行引入或 shade SnakeYAML。

## 构建

仓库内置 Maven Wrapper，不依赖本机 Maven：

```powershell
.\mvnw.cmd -B clean verify
```

或：

```powershell
.\build.ps1
```

`build.ps1` 和 GitHub Actions 会在构建后校验共享 Lib 插件 JAR：

- Spigot JAR 包含 `plugin.yml`、核心类和 Spigot 适配层。
- Bungee JAR 包含 `bungee.yml`、核心类和 Bungee 适配层。
- 包含私有重定位的 SnakeYAML 1.33。
- 不包含 Spigot/Bungee API、Gson、原始 `org/yaml/snakeyaml` 命名空间。
- 运行 `YamlCompatCheck`，在没有外部 SnakeYAML 的类加载环境中解析 `YamlConfig` 与 `YamlConfigService` 模板。

## 文档

- [AGENTS.md](AGENTS.md)：协作约束与交付自检
- `../Plan/基础规划.txt`
- `../Plan/总体开发规划.md`
- `../Plan/MoBoxGame-Lib-开发文档.md`

## GitHub Actions 自动构建

- push / pull request：自动执行 Maven 构建和测试，并校验共享 Lib JAR 内容。
- 推送 `v*` 标签：自动构建并创建 GitHub Release，附加 JAR 和 `SHA256SUMS.txt`。
