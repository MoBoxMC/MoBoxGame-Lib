package org.moboxmc.MoBoxGame.Lib.Spigot;

import org.moboxmc.MoBoxGame.Lib.API.LibApi;

/**
 * 共享 Lib 的 Spigot 插件实例访问入口。
 *
 * 首选通过 Bukkit ServicesManager 获取 LibApi；本接口用于必须取得插件实例的场景。
 * 不要自行 new 一个 MoBoxGameLib。
 */
public interface SpigotLibProvider {
    /**
     * @return 共享 LibApi；插件尚未启用完成时可能为 null
     */
    LibApi getLibApi();
}
