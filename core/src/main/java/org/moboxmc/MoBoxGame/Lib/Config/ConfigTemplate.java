package org.moboxmc.MoBoxGame.Lib.Config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * 内置配置模板释放工具。
 *
 * 只在目标文件不存在时复制，避免覆盖用户配置与注释。
 */
public final class ConfigTemplate {
    private ConfigTemplate() {
    }

    public static boolean copyIfMissing(Path target, String resourcePath) {
        if (target == null) {
            throw new ConfigException("模板目标路径不能为空");
        }
        if (resourcePath == null || resourcePath.trim().isEmpty()) {
            throw new ConfigException("模板资源路径不能为空");
        }
        if (Files.exists(target)) {
            return false;
        }
        Path parent = target.toAbsolutePath().normalize().getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new ConfigException("创建配置目录失败：" + parent,e);
            }
        }
        InputStream input = null;
        try {
            input = ConfigTemplate.class.getClassLoader().getResourceAsStream(resourcePath);
            if (input == null) {
                throw new ConfigException("找不到内置配置模板：" + resourcePath);
            }
            Files.copy(input,target,StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            throw new ConfigException("释放配置模板失败：" + target,e);
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                    //关闭失败不覆盖原始异常
                }
            }
        }
    }
}