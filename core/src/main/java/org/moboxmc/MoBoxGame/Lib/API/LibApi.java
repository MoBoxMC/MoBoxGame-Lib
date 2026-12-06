package org.moboxmc.MoBoxGame.Lib.API;

import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Message.MessageService;
import org.moboxmc.MoBoxGame.Lib.Motd.MotdCodec;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Protocol.MessageBus;
import org.moboxmc.MoBoxGame.Lib.Protocol.MessageCodec;
import org.moboxmc.MoBoxGame.Lib.Protocol.PayloadCodec;

/**
 * MoBoxGame-Lib 对外门面接口。
 *
 * 通过实例获取，不提供静态 getInstance()。
 */
public interface LibApi {
    void start();

    void stop();

    void reload();

    boolean isStarted();

    String getVersion();

    String getApiVersion();

    int getProtocolVersion();

    String getChannel();

    String getServerId();

    PlatformAdapter getPlatform();

    ConfigService getConfigService();

    Config getConfig();

    /**
     * MOTD 第一行总开关，读取 config.yml 的 motd.enabled。
     */
    boolean isMotdEnabled();

    /**
     * Lib 机器行开关，读取 config.yml 的 motd.machine-line-enabled。
     */
    boolean isMotdMachineLineEnabled();

    MessageService getMessages();

    MessageCodec getMessageCodec();

    PayloadCodec getPayloadCodec();

    MotdCodec getMotdCodec();

    MessageBus getMessageBus();
}
