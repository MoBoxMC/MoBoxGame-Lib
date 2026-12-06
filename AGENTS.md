# AGENTS.md

## 前置约束

- 技术栈锁定：Java 8 代码风格；不使用 Lombok、`var`、`stream()`、`record`、`Optional` 作为业务写法。
- 公共代码保持 Java 8 字节码兼容；BungeeCord 适配层可按代理版本要求选择更高构建 JDK。
- 中文注释、中文日志、中文配置说明；不用 emoji。
- 公共 API、消息协议、配置键和数据库结构变更必须同步更新 `../Plan/MoBoxGame-Lib-开发文档.md`。
- YAML 键统一使用小写短横线；Java 字段仍使用小驼峰。
- `config-version` 属于具体插件，Lib 不读取、不校验；插件自行迁移自己的配置版本。
- MOTD 开关放在 `config.yml`，人类可读文本放在 `messages.yml`，不维护两套文本。
- `MoBoxGameLib` 是实例门面，不得新增静态 `getInstance()`、`BasicInfo` 或可变静态业务状态。
- 保持一致比“更现代”更重要，修改前先阅读同包同类实现。

## 仓库边界

`MoBoxGame-Lib` 是 MoBoxGame 系列插件的公共依赖，不实现具体游戏规则。

允许包含：

- 跨平台模型、配置、消息、协议、MOTD 和工具类。
- BungeeCord 与 Spigot 的薄适配层。
- 公共 API 和协议版本常量。

不允许包含：

- 具体小游戏规则。
- 其他插件目录或业务数据库表的 DAO。
- BungeeCord 或 Spigot 全局单例的静态持有。
- 把 Lib 类 shade 进业务插件；业务插件必须依赖共享 `MoBoxGame-Lib` 插件。
- 明文密码、Token、API Key 或真实账号信息。

## 模块

| 模块 | 边界 |
|---|---|
| `core` | 不依赖 BungeeCord/Spigot API；Gson、SnakeYAML 以 provided 使用 |
| `bungee` | 可独立部署的共享 Lib 插件：BungeeCord 适配层 + core |
| `spigot` | 可独立部署的共享 Lib 插件：Spigot 适配层 + core |

## 共享 Lib 依赖约定

- 业务插件 Maven 依赖 `MoBoxGame-Lib-Spigot` 或 `MoBoxGame-Lib-Bungee`，作用域 `provided`。
- Spigot `plugin.yml` 使用 `depend: [MoBoxGame-Lib]` 或 `softdepend: [MoBoxGame-Lib]`。
- Bungee `bungee.yml` 使用 `depends: [MoBoxGame-Lib]` 或 `softDepends: [MoBoxGame-Lib]`。
- Spigot 通过 `ServicesManager` 获取 `LibApi`；Bungee 通过 `BungeeLibProvider` 获取。
- 业务插件不得自行 `new MoBoxGameLib`，不得把 Lib 打进自己的 JAR。
- 共享 Lib 插件内置并重定位 SnakeYAML 1.33；业务插件不得声明、导入或 shade SnakeYAML。
- `YamlConfigService`/`YamlMessageService` API 保持稳定；业务插件使用 `YamlConfig(Path)` 或 `YamlConfigService`。

## 构建

```powershell
.\mvnw.cmd -B clean verify
```

或：

```powershell
.\build.ps1
```

## 版本与协议

- Lib 当前版本：`0.1.0-SNAPSHOT`。
- 消息协议当前版本：`1`。
- 新增可选字段可保持协议版本；删除字段、修改语义或改变必填字段必须递增协议版本。
- 公共 API 破坏性变更递增次版本号，并同步开发文档。

## 交付前自检

1. `.\mvnw.cmd -B clean verify` 通过。
2. Core 单元测试全部通过。
3. 没有新增 `System.out`、`printStackTrace`、`var`、`stream()`、Lombok。
4. 配置模板保持完整中文注释和短横线键名，默认文件不覆盖用户已有文件。
5. 新增或修改的消息类型、载荷、MOTD 字段和配置键已写入开发文档。
6. 共享 Lib 插件 JAR 已通过内容校验和 `YamlCompatCheck`：包含描述文件、core 和私有重定位 SnakeYAML 1.33；不包含服务端 API、Gson、原始 SnakeYAML 命名空间。
7. 没有新增 `getInstance()`、`BasicInfo` 或 camelCase YAML 键；业务插件没有重新引入 SnakeYAML。
8. 不提交 `target/`、日志、数据库、真实凭据和其他插件目录。
