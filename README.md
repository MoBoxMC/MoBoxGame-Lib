# MoBoxGame-Lib

## 简介

MoBoxGame-Lib 是 MoBoxGame 系列插件共用的基础库插件，为登录、大厅、小游戏和服务端提供统一的配置、消息、MOTD 状态和跨服通信基础。

它本身不包含具体游戏玩法，也不负责玩家登录、积分、VIP、等级或游戏规则。

## 环境要求

| 项目 | 要求 |
|---|---|
| Spigot/Paper 服务端 | Spigot/Paper 1.8.9 及以上，包含现代 Paper |
| BungeeCord/Waterfall 代理 | 与当前使用的代理版本匹配 |
| Java | Java 8 及以上；代理端 Java 版本以 BungeeCord/Waterfall 要求为准 |
| 插件依赖 | 业务插件需要与当前 Lib 版本匹配 |
| 其他依赖 | 无需额外安装 YAML 库 |

## 安装/部署

### Spigot/Paper

1. 将 `MoBoxGame-Lib-Spigot-*.jar` 放入服务端的 `plugins/` 目录。
2. 启动服务端。
3. 首次启动会生成 `plugins/MoBoxGame-Lib/` 配置目录。
4. 按“配置说明”修改 `config.yml` 后重启服务端。

### BungeeCord/Waterfall

1. 将 `MoBoxGame-Lib-Bungee-*.jar` 放入代理的 `plugins/` 目录。
2. 启动代理。
3. 首次启动会生成 `plugins/MoBoxGame-Lib/` 配置目录。
4. 按“配置说明”修改 `config.yml` 后重启代理。

### 部署注意

- 同一个服务端只能安装一个 Lib 插件：Spigot/Paper 使用 Spigot 版本，BungeeCord/Waterfall 使用 Bungee 版本。
- 不要同时安装 Spigot 和 Bungee 两个 Lib JAR。
- 依赖 Lib 的业务插件会自动声明 `MoBoxGame-Lib` 依赖，无需手动调整加载顺序。
- `server-id` 必须与 Proxy 配置中的服务器名保持一致。

## 配置说明

首次启动后，配置文件位于：

```text
plugins/MoBoxGame-Lib/config.yml
plugins/MoBoxGame-Lib/messages.yml
```

### config.yml

| 键 | 说明 |
|---|---|
| `config-version` | 配置结构版本，由具体插件维护，不要随意修改 |
| `server-id` | 当前服务器在网络中的唯一标识，必须与 Proxy 配置一致 |
| `debug` | 是否输出调试日志 |
| `protocol.version` | 跨服通信协议版本，当前为 `1`，所有服务器必须一致 |
| `protocol.channel` | 跨服通信通道，除非统一调整，否则不要修改 |
| `motd.enabled` | 是否发布 MOTD 第一行 |
| `motd.machine-line-enabled` | 是否发布 MOTD 机器行 |
| `messages.file` | 消息文件名 |

### messages.yml

- `prefix`：全局消息前缀，默认 `&b[墨盒次元] &r`。
- `general.*`：通用提示文本。
- `protocol.*`：跨服通信提示文本。
- `motd.line1-*`：MOTD 人类可读文本。
- 支持 `&` 颜色代码。
- 支持 `{0}`、`{1}` 位置占位符和 `{name}` 命名占位符。

### 统一消息前缀

- Lib 的 `messages.yml` 中的 `prefix` 是整个 MoBoxGame 网络的全局前缀。
- 默认值：`&b[墨盒次元] &r`。
- 优先级：Lib 全局 `prefix` 高于业务插件自己 `messages.yml` 中的 `prefix`。
- Lib 未设置或全局前缀为空时，业务插件自动回退到自己的 `prefix`，保持兼容。
- 修改 Lib 的 `messages.yml` 后，重载或重启共享 Lib，所有依赖插件会使用新前缀。
- 不删除业务插件现有的消息 key；它们只作为本地回退配置保留。

### 修改配置

- 修改后重启服务端或代理生效。
- Lib 本身不提供重载命令；如业务插件提供重载命令，可按对应插件说明执行。
- 修改 `server-id`、`protocol.version`、`protocol.channel` 后必须重启。
- 不建议在生产环境频繁修改协议版本或通信通道。

## 命令与权限

- **无玩家命令、无权限节点。**
- Lib 不注册任何玩家命令或管理命令。
- Lib 不提供任何权限节点。
- 业务插件的命令和权限由各自插件提供。

## 兼容性/常见问题

### 兼容范围

- Spigot/Paper 1.8.9 及以上。
- 现代 Paper 服务端可直接使用。
- BungeeCord/Waterfall 按当前代理版本使用。
- 不需要额外安装或替换 YAML 库。

### 业务插件提示找不到 `MoBoxGame-Lib`

- 确认已安装对应平台的 Lib JAR。
- 确认 JAR 文件名以 `MoBoxGame-Lib-Spigot-` 或 `MoBoxGame-Lib-Bungee-` 开头。
- 确认服务端没有同时安装两个平台的 Lib。
- 安装后重启服务端或代理。

### `server-id` 不一致

- 检查 `plugins/MoBoxGame-Lib/config.yml` 的 `server-id`。
- 确保与 Proxy 配置中的服务器名完全一致。
- 修改后重启。

### 配置文件没有生成

- 确认 Lib 插件已成功加载。
- 确认 `plugins/` 目录可写。
- 检查服务端启动日志中是否有 Lib 加载错误。

### 修改配置后没有生效

- 重启服务端或代理。
- 如果业务插件提供自己的重载命令，请按业务插件说明执行。
- Lib 本身没有玩家命令或管理命令。

### 现代 Paper 启动时报 YAML 相关错误

- 使用当前版本的 MoBoxGame-Lib。
- 不需要额外安装、替换或升级服务端的 YAML 库。
- 升级 Lib 后重启服务端。

### 协议版本不一致

- 确保所有服务器使用相同的 Lib 版本。
- 确保所有 `config.yml` 的 `protocol.version` 都为 `1`。
- 修改后重启全部相关服务器。
