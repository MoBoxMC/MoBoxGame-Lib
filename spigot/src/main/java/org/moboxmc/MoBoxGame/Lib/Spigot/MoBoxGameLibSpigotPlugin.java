package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.moboxmc.MoBoxGame.Lib.API.LibApi;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.YamlConfigService;
import org.moboxmc.MoBoxGame.Lib.MoBoxGameLib;

import java.util.logging.Level;

/**
 * 独立部署的 Spigot 共享 Lib 插件。
 *
 * 其他插件首选通过 Bukkit ServicesManager 获取 LibApi。
 */
public class MoBoxGameLibSpigotPlugin extends JavaPlugin implements SpigotLibProvider {
    private YamlConfigService configService;
    private MoBoxGameLib lib;
    private boolean serviceRegistered;

    @Override
    public void onEnable() {
        try {
            configService = new YamlConfigService(getDataFolder().toPath());
            Config config = configService.getConfig();
            String serverId = config.getString("server-id","server-01");
            SpigotPlatformAdapter platform = new SpigotPlatformAdapter(this,serverId);
            lib = new MoBoxGameLib(platform,configService);
            lib.start();
            getServer().getServicesManager().register(LibApi.class,lib,this,ServicePriority.Normal);
            serviceRegistered = true;
            getLogger().info("MoBoxGame-Lib 共享 Spigot 插件已启用，server-id=" + serverId);
        } catch (Exception e) {
            getLogger().log(Level.SEVERE,"MoBoxGame-Lib 共享 Spigot 插件启动失败",e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (serviceRegistered && lib != null) {
            getServer().getServicesManager().unregister(LibApi.class,lib);
            serviceRegistered = false;
        }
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
