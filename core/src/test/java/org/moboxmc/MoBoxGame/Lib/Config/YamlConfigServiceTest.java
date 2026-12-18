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
import static org.junit.Assert.assertTrue;

public class YamlConfigServiceTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void shouldReleaseTemplatesAndReload() throws Exception {
        File directory = temporaryFolder.newFolder("data");
        Path dataDirectory = directory.toPath();

        YamlConfigService service = new YamlConfigService(dataDirectory);

        assertTrue(Files.exists(dataDirectory.resolve("config.yml")));
        assertTrue(Files.exists(dataDirectory.resolve("messages.yml")));
        assertEquals(1,service.getConfig().getInt("config-version",0));
        assertTrue(service.getConfig().getBoolean("motd.enabled",false));
        assertTrue(service.getConfig().getBoolean("motd.machine-line-enabled",false));
        assertFalse(service.getConfig().contains("motd.line1"));
        assertFalse(service.getConfig().contains("configVersion"));
        assertFalse(service.getConfig().contains("machineLineEnabled"));
        assertEquals("moboxgame:network",service.getConfig().getString("protocol.channel",""));
        assertEquals("&b[墨盒次元] &r",service.getMessages().getString("prefix",""));
        assertTrue(service.getMessages().contains("motd.line1-waiting"));

        Path configPath = dataDirectory.resolve("config.yml");
        String content = new String(Files.readAllBytes(configPath),StandardCharsets.UTF_8);
        content = content.replace("debug: false","debug: true");
        Files.write(configPath,content.getBytes(StandardCharsets.UTF_8));

        service.reload();

        assertTrue(service.getConfig().getBoolean("debug",false));
    }

    @Test
    public void shouldReleaseSubpluginTemplatesWithProvidedClassLoader() throws Exception {
        File jarFile = temporaryFolder.newFile("subplugin-sidebar.jar");
        Map<String,byte[]> entries = new LinkedHashMap<String,byte[]>();
        entries.put("moboxgame/test/config.yml",TestResourceJar.utf8(
                "config-version: 1\nmessages:\n  file: \"messages.yml\"\nserver-id: sidebar-test\n"));
        entries.put("moboxgame/test/messages.yml",TestResourceJar.utf8(
                "prefix: \"&b[Sidebar] &r\"\n"));
        URLClassLoader loader = TestResourceJar.create(jarFile,entries);
        try {
            Path dataDirectory = temporaryFolder.newFolder("sidebar-data").toPath();
            YamlConfigService service = new YamlConfigService(dataDirectory,
                    "moboxgame/test/config.yml","moboxgame/test/messages.yml",loader);
            assertTrue(Files.exists(dataDirectory.resolve("config.yml")));
            assertTrue(Files.exists(dataDirectory.resolve("messages.yml")));
            assertEquals("sidebar-test",service.getConfig().getString("server-id",""));
            assertEquals("&b[Sidebar] &r",service.getMessages().getString("prefix",""));
        } finally {
            loader.close();
        }
    }

    @Test
    public void shouldReadNestedMapAndLists() {
        java.util.Map<String,Object> root = new java.util.LinkedHashMap<String,Object>();
        java.util.Map<String,Object> protocol = new java.util.LinkedHashMap<String,Object>();
        protocol.put("version",1);
        protocol.put("enabled",true);
        root.put("protocol",protocol);
        root.put("names",java.util.Arrays.asList("a","b"));

        MapConfig config = new MapConfig(root);

        assertEquals(1,config.getInt("protocol.version",0));
        assertTrue(config.getBoolean("protocol.enabled",false));
        assertEquals(2,config.getStringList("names").size());
        assertEquals(1,config.getSection("protocol").getInt("version",0));
    }
}
