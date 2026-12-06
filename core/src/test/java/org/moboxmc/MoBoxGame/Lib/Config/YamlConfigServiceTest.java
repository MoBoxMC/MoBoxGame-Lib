package org.moboxmc.MoBoxGame.Lib.Config;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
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
        assertEquals("moboxgame:network",service.getConfig().getString("protocol.channel",""));
        assertEquals("&b[MoBoxGame] &r",service.getMessages().getString("prefix",""));

        Path configPath = dataDirectory.resolve("config.yml");
        String content = new String(Files.readAllBytes(configPath),StandardCharsets.UTF_8);
        content = content.replace("debug: false","debug: true");
        Files.write(configPath,content.getBytes(StandardCharsets.UTF_8));

        service.reload();

        assertTrue(service.getConfig().getBoolean("debug",false));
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