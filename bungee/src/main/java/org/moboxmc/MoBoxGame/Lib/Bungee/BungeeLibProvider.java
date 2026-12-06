package org.moboxmc.MoBoxGame.Lib.Bungee;

import org.moboxmc.MoBoxGame.Lib.API.LibApi;

/**
 * 共享 Lib 的 BungeeCord 访问入口。
 *
 * 其他 BungeeCord 插件通过 PluginManager 获取 MoBoxGame-Lib 插件实例，
 * 再转换为本接口取得 LibApi。不要自行 new 一个 MoBoxGameLib。
 */
public interface BungeeLibProvider {
    /**
     * @return 共享 LibApi；插件尚未启用完成时可能为 null
     */
    LibApi getLibApi();
}
