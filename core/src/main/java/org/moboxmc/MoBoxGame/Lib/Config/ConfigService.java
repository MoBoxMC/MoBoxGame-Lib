package org.moboxmc.MoBoxGame.Lib.Config;

import java.nio.file.Path;

/**
 * 配置服务接口，统一管理 config.yml 与 messages.yml。
 */
public interface ConfigService {
    Path getDataDirectory();

    Config getConfig();

    Config getMessages();

    void reload();
}