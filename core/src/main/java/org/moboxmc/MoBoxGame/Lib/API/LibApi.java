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

    MessageService getMessages();

    MessageCodec getMessageCodec();

    PayloadCodec getPayloadCodec();

    MotdCodec getMotdCodec();

    MessageBus getMessageBus();
}