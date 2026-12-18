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
 * 子插件模板必须通过该插件的类加载器或 Class<?> 锚点读取，
 * 不能使用 ConfigTemplate 自身的类加载器去读取子插件 JAR 内资源。
 */
public final class ConfigTemplate {
    private ConfigTemplate() {
    }

    /**
     * 使用 Lib 自身类加载器释放 Lib 内置模板。
     */
    public static boolean copyIfMissing(Path target, String resourcePath) {
        ClassLoader loader = ConfigTemplate.class.getClassLoader();
        if (loader == null) {
            loader = ClassLoader.getSystemClassLoader();
        }
        return copyIfMissing(target,resourcePath,loader,"Lib 默认类加载器");
    }

    /**
     * 使用指定类加载器释放模板。
     *
     * 子插件应传入所属插件主类或插件实例的类加载器。
     */
    public static boolean copyIfMissing(Path target, String resourcePath, ClassLoader resourceLoader) {
        if (resourceLoader == null) {
            throw new ConfigException("模板资源加载器不能为空");
        }
        return copyIfMissing(target,resourcePath,resourceLoader,resourceLoader.getClass().getName());
    }

    /**
     * 使用指定类锚点所属的类加载器释放模板。
     *
     * Spigot/Bungee 子插件可直接传入 getClass() 或所属插件主类。
     */
    public static boolean copyIfMissing(Path target, String resourcePath, Class<?> resourceAnchor) {
        if (resourceAnchor == null) {
            throw new ConfigException("模板资源锚点类不能为空");
        }
        ClassLoader loader = resourceAnchor.getClassLoader();
        if (loader == null) {
            throw new ConfigException("模板资源锚点类没有可用类加载器：" + resourceAnchor.getName());
        }
        return copyIfMissing(target,resourcePath,loader,
                resourceAnchor.getName() + " / " + loader.getClass().getName());
    }

    private static boolean copyIfMissing(Path target, String resourcePath, ClassLoader loader,
                                         String loaderDescription) {
        if (target == null) {
            throw new ConfigException("模板目标路径不能为空");
        }
        String normalized = normalizeResourcePath(resourcePath);
        if (Files.exists(target)) {
            return false;
        }
        InputStream input = null;
        try {
            input = loader.getResourceAsStream(normalized);
            if (input == null) {
                throw new ConfigException("找不到内置配置模板：" + normalized
                        + "（资源加载器：" + loaderDescription
                        + "）。请确认模板位于所属插件 JAR 内，并使用该插件的类加载器或 Class<?> 锚点；"
                        + "子插件不要使用 Lib 默认类加载器。");
            }
            Path parent = target.toAbsolutePath().normalize().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.copy(input,target,StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            throw new ConfigException("释放配置模板失败：" + target
                    + "，资源：" + normalized + "，加载器：" + loaderDescription,e);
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

    private static String normalizeResourcePath(String resourcePath) {
        if (resourcePath == null) {
            throw new ConfigException("模板资源路径不能为空");
        }
        String normalized = resourcePath.trim().replace('\\','/');
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (normalized.isEmpty()) {
            throw new ConfigException("模板资源路径不能为空");
        }
        return normalized;
    }
}
