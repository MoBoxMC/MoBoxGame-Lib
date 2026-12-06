package org.moboxmc.MoBoxGame.Lib.Bungee;

import net.md_5.bungee.api.plugin.Plugin;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfigService;
import org.moboxmc.MoBoxGame.Lib.MoBoxGameLib;

import java.util.logging.Level;

/**
 * 独立部署的 BungeeCord 共享 Lib 插件。
 */
public class MoBoxGameLibBungeePlugin extends Plugin implements BungeeLibProvider {
    private YamlConfigService configService;
    private MoBoxGameLib lib;

    @Override
    public void onEnable() {
        try {
            configService = new YamlConfigService(getDataFolder().toPath());
            Config config = configService.getConfig();
            String serverId = config.getString("server-id","proxy");
            BungeePlatformAdapter platform = new BungeePlatformAdapter(this,serverId);
            lib = new MoBoxGameLib(platform,configService);
            lib.start();
            getLogger().info("MoBoxGame-Lib 共享 Bungee 插件已启用，server-id=" + serverId);
        } catch (Exception e) {
            getLogger().log(Level.SEVERE,"MoBoxGame-Lib 共享 Bungee 插件启动失败",e);
            throw new IllegalStateException("MoBoxGame-Lib 共享 Bungee 插件启动失败",e);
        }
    }

    @Override
    public void onDisable() {
        if (lib != null) {
            lib.stop();
            lib.getMessageBus().clearHandlers();
            lib = null;
        }
    }

    @Override
    public LibApi getLibApi() {
        return lib;
    }
}
