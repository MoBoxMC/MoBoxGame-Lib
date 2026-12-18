package org.moboxmc.MoBoxGame.Lib.Config;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ConfigTemplateTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void shouldCopyTemplateUsingProvidedClassLoader() throws Exception {
        File jarFile = temporaryFolder.newFile("subplugin-loader.jar");
        Map<String,byte[]> entries = new LinkedHashMap<String,byte[]>();
        entries.put("moboxgame/test/config.yml",TestResourceJar.utf8("server-id: child-01\n"));
        URLClassLoader loader = TestResourceJar.create(jarFile,entries);
        try {
            assertNull(ConfigTemplate.class.getClassLoader().getResource("moboxgame/test/config.yml"));
            Path target = temporaryFolder.getRoot().toPath().resolve("plugins/test/config.yml");
            assertTrue(ConfigTemplate.copyIfMissing(target,"moboxgame/test/config.yml",loader));
            assertTrue(Files.exists(target));
            assertEquals("server-id: child-01\n",
                    new String(Files.readAllBytes(target),StandardCharsets.UTF_8));
        } finally {
            loader.close();
        }
    }

    @Test
    public void shouldCopyTemplateUsingAnchorClassLoader() throws Exception {
        File jarFile = temporaryFolder.newFile("subplugin-anchor.jar");
        Map<String,byte[]> entries = new LinkedHashMap<String,byte[]>();
        entries.put("moboxgame/test/anchor.yml",TestResourceJar.utf8("anchor-id: child-02\n"));
        URLClassLoader loader = TestResourceJar.create(jarFile,entries);
        try {
            Class<?> anchor = loader.loadClass("org.moboxmc.MoBoxGame.Lib.Config.SubpluginAnchor");
            assertNotSame(ConfigTemplate.class.getClassLoader(),anchor.getClassLoader());
            Path target = temporaryFolder.getRoot().toPath().resolve("plugins/test/anchor.yml");
            assertTrue(ConfigTemplate.copyIfMissing(target,"/moboxgame/test/anchor.yml",anchor));
            assertEquals("anchor-id: child-02\n",
                    new String(Files.readAllBytes(target),StandardCharsets.UTF_8));
        } finally {
            loader.close();
        }
    }

    @Test
    public void shouldNotOverwriteExistingFile() throws Exception {
        File jarFile = temporaryFolder.newFile("subplugin-existing.jar");
        Map<String,byte[]> entries = new LinkedHashMap<String,byte[]>();
        entries.put("moboxgame/test/existing.yml",TestResourceJar.utf8("new-content\n"));
        URLClassLoader loader = TestResourceJar.create(jarFile,entries);
        try {
            Path target = temporaryFolder.getRoot().toPath().resolve("plugins/test/existing.yml");
            Files.createDirectories(target.getParent());
            Files.write(target,"existing-content\n".getBytes(StandardCharsets.UTF_8));
            assertFalse(ConfigTemplate.copyIfMissing(target,"moboxgame/test/existing.yml",loader));
            assertEquals("existing-content\n",
                    new String(Files.readAllBytes(target),StandardCharsets.UTF_8));
        } finally {
            loader.close();
        }
    }

    @Test
    public void shouldFailWithClearMessageWhenResourceMissing() throws Exception {
        Path target = temporaryFolder.getRoot().toPath().resolve("plugins/test/missing.yml");
        try {
            ConfigTemplate.copyIfMissing(target,"moboxgame/test/missing.yml");
            fail("缺失模板应抛出 ConfigException");
        } catch (ConfigException e) {
            assertTrue(e.getMessage().contains("找不到内置配置模板"));
            assertTrue(e.getMessage().contains("moboxgame/test/missing.yml"));
            assertTrue(e.getMessage().contains("资源加载器"));
            assertTrue(e.getMessage().contains("子插件不要使用 Lib 默认类加载器"));
        }
        assertFalse(Files.exists(target));
    }
}
