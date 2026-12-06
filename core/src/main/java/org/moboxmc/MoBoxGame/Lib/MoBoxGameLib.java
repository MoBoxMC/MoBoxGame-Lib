package org.moboxmc.MoBoxGame.Lib;

import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Lib.Message.YamlMessageService;
import org.moboxmc.MoBoxGame.Lib.Motd.DefaultMotdCodec;
import org.moboxmc.MoBoxGame.Lib.Motd.MotdCodec;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Protocol.GsonMessageCodec;
import org.moboxmc.MoBoxGame.Lib.Protocol.GsonPayloadCodec;
import org.moboxmc.MoBoxGame.Lib.Protocol.MessageBus;
import org.moboxmc.MoBoxGame.Lib.Protocol.MessageCodec;
import org.moboxmc.MoBoxGame.Lib.Protocol.PayloadCodec;
import org.moboxmc.MoBoxGame.Lib.Protocol.ProtocolVersion;

/**
 * Lib 默认门面实现。
 *
 * 每个插件创建自己的实例；Lib 不持有 Bungee 或 Spigot 全局单例。
 */
public class MoBoxGameLib implements LibApi {
    private final PlatformAdapter platform;
    private final ConfigService configService;
    private final MessageService messages;
    private final MessageCodec messageCodec;
    private final PayloadCodec payloadCodec;
    private final MotdCodec motdCodec;
    private final MessageBus messageBus;
    private volatile boolean started;

    public MoBoxGameLib(PlatformAdapter platform, ConfigService configService) {
        if (platform == null) {
            throw new IllegalArgumentException("平台适配器不能为空");
        }
        if (configService == null) {
            throw new IllegalArgumentException("配置服务不能为空");
        }
        this.platform = platform;
        this.configService = configService;
        this.messages = new YamlMessageService(configService.getMessages());
        this.messageCodec = new GsonMessageCodec();
        this.payloadCodec = new GsonPayloadCodec();
        this.motdCodec = new DefaultMotdCodec();
        Config config = configService.getConfig();
        String channel = config.getString("protocol.channel",ProtocolVersion.CHANNEL);
        this.messageBus = new MessageBus(platform,this.messageCodec,channel);
        platform.getLogger().setDebug(config.getBoolean("debug",false));
        checkProtocolVersion(config);
        checkConfigVersion(config);
    }

    private void checkProtocolVersion(Config config) {
        int configured = config.getInt("protocol.version",ProtocolVersion.CURRENT);
        if (configured != ProtocolVersion.CURRENT) {
            platform.getLogger().warn("配置协议版本 " + configured + " 与 Lib 协议版本 " + ProtocolVersion.CURRENT + " 不一致");
        }
    }

    private void checkConfigVersion(Config config) {
        int configured = config.getInt("config-version",LibVersion.CONFIG_VERSION);
        if (configured > LibVersion.CONFIG_VERSION) {
            throw new IllegalStateException("配置版本 " + configured + " 高于 Lib 支持版本 " + LibVersion.CONFIG_VERSION);
        }
        if (configured < LibVersion.CONFIG_VERSION) {
            platform.getLogger().warn("配置版本 " + configured + " 低于 Lib 支持版本 " + LibVersion.CONFIG_VERSION + "，请迁移配置");
        }
    }

    /**
     * 启动消息通道。重复调用安全。
     */
    @Override
    public void start() {
        if (started) {
            return;
        }
        messageBus.start();
        started = true;
        platform.getLogger().info("MoBoxGame-Lib " + LibVersion.VERSION
                + " 已启动，服务器 " + platform.getServerId()
                + "，协议版本 " + ProtocolVersion.CURRENT);
    }

    /**
     * 停止消息通道。重复调用安全。
     */
    @Override
    public void stop() {
        if (!started) {
            return;
        }
        messageBus.stop();
        started = false;
        platform.getLogger().info("MoBoxGame-Lib 已停止");
    }

    /**
     * 重载配置与消息文件。
     *
     * 消息通道变更需要重启插件，不能热切换。
     */
    @Override
    public void reload() {
        String oldChannel = messageBus.getChannel();
        configService.reload();
        messages.reload();
        Config config = configService.getConfig();
        platform.getLogger().setDebug(config.getBoolean("debug",false));
        checkProtocolVersion(config);
        checkConfigVersion(config);
        String newChannel = config.getString("protocol.channel",ProtocolVersion.CHANNEL);
        if (!oldChannel.equals(newChannel)) {
            platform.getLogger().warn("消息通道配置已变化：" + oldChannel + " -> " + newChannel + "，需要重启插件后生效");
        }
        platform.getLogger().info("MoBoxGame-Lib 配置已重新加载");
    }

    @Override
    public boolean isStarted() {
        return started;
    }

    @Override
    public String getVersion() {
        return LibVersion.VERSION;
    }

    @Override
    public String getApiVersion() {
        return LibVersion.API_VERSION;
    }

    @Override
    public int getProtocolVersion() {
        return ProtocolVersion.CURRENT;
    }

    @Override
    public String getChannel() {
        return messageBus.getChannel();
    }

    @Override
    public String getServerId() {
        return platform.getServerId();
    }

    @Override
    public PlatformAdapter getPlatform() {
        return platform;
    }

    @Override
    public ConfigService getConfigService() {
        return configService;
    }

    @Override
    public Config getConfig() {
        return configService.getConfig();
    }

    @Override
    public boolean isMotdEnabled() {
        return getConfig().getBoolean("motd.enabled",true);
    }

    @Override
    public boolean isMotdMachineLineEnabled() {
        return getConfig().getBoolean("motd.machine-line-enabled",true);
    }

    @Override
    public MessageService getMessages() {
        return messages;
    }

    @Override
    public MessageCodec getMessageCodec() {
        return messageCodec;
    }

    @Override
    public PayloadCodec getPayloadCodec() {
        return payloadCodec;
    }

    @Override
    public MotdCodec getMotdCodec() {
        return motdCodec;
    }

    @Override
    public MessageBus getMessageBus() {
        return messageBus;
    }
}
