# MoBoxGame-Lib

MoBoxGame 系列插件的公共基础库，采用 Maven 多模块结构。

## 模块

| 模块 | 说明 |
|---|---|
| `core` | 跨平台公共模型、配置、消息、协议、MOTD 编解码与工具类 |
| `bungee` | BungeeCord 薄适配层：插件、调度器、玩家和插件消息 |
| `spigot` | Spigot 薄适配层：插件、调度器、玩家和插件消息 |

## 技术基线

- 代码风格保持 Java 8：不使用 Lombok、`var`、`stream`、`record` 等写法。
- 公共模块编译目标为 Java 8 字节码。
- BungeeCord 适配层按 BungeeCord 运行要求选择构建 JDK，业务代码仍保持 Java 8 风格。
- 配置与消息模板使用中文注释。
- 跨服消息协议版本为 `1`，通道为 `moboxgame:network`。

## 构建

仓库内置 Maven Wrapper，不依赖本机 Maven：

```powershell
.\mvnw.cmd -B clean verify
```

或：

```powershell
.\build.ps1
```

## 依赖约定

- `core` 的 Gson 与 SnakeYAML 以 `provided` 方式声明，运行时使用服务端已提供的实现。
- `bungee` 依赖 BungeeCord API，`spigot` 依赖 Spigot API，均不打包进产物。
- 插件项目依赖 Lib 时，应保持协议版本和 Lib 版本一致。

## 文档

- [AGENTS.md](AGENTS.md)：协作约束与交付自检
- `../Plan/基础规划.txt`
- `../Plan/总体开发规划.md`
- `../Plan/MoBoxGame-Lib-开发文档.md`
## GitHub Actions 自动构建

- push / pull request：自动执行 Maven 构建和测试。
- 推送 * 标签：自动构建并创建 GitHub Release，附加 JAR 和 SHA256SUMS.txt。

