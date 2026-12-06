package org.moboxmc.MoBoxGame.Lib.Config;

import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/**
 * 内部 YAML 引擎工厂。
 *
 * 该类是 core 中唯一直接依赖 SnakeYAML 的位置；
 * 共享 Lib 插件会在 shade 时把 SnakeYAML 和本类引用一并重定位到私有命名空间。
 */
final class YamlSupport {
    private YamlSupport() {
    }

    static Yaml newYaml() {
        return new Yaml(new SafeConstructor());
    }
}
