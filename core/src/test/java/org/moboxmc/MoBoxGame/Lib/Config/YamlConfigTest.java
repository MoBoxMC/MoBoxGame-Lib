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

public class YamlConfigTest {
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void shouldParseWithInternalYamlEngine() throws Exception {
        File file = temporaryFolder.newFile("config.yml");
        Path path = file.toPath();
        String content = "server-id: test-01\n"
                + "motd:\n"
                + "  enabled: true\n"
                + "names:\n"
                + "  - lobby\n"
                + "  - hunter\n";
        Files.write(path,content.getBytes(StandardCharsets.UTF_8));

        YamlConfig config = new YamlConfig(path);

        assertEquals("test-01",config.getString("server-id",""));
        assertTrue(config.getBoolean("motd.enabled",false));
        assertEquals(2,config.getStringList("names").size());
        assertEquals("hunter",config.getStringList("names").get(1));
    }
}
