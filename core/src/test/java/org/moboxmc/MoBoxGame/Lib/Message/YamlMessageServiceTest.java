package org.moboxmc.MoBoxGame.Lib.Message;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Config.MapConfig;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class YamlMessageServiceTest {
    @Test
    public void shouldFormatArgsAndColorCodes() {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        root.put("prefix","&b[Test] ");
        Map<String,Object> general = new LinkedHashMap<String,Object>();
        general.put("hello","&a你好，{0}");
        root.put("general",general);

        YamlMessageService service = new YamlMessageService(new MapConfig(root));

        assertEquals("\u00A7b[Test] ",service.prefix());
        assertEquals("\u00A7a你好，玩家",service.get("general.hello","玩家"));
        assertTrue(service.getWithPrefix("general.hello","玩家").startsWith("\u00A7b[Test] "));
    }

    @Test
    public void shouldFormatNamedPlaceholders() {
        Map<String,Object> root = new LinkedHashMap<String,Object>();
        Map<String,Object> general = new LinkedHashMap<String,Object>();
        general.put("welcome","&a欢迎 {player} 来到 {server}");
        root.put("general",general);
        Map<String,String> placeholders = new LinkedHashMap<String,String>();
        placeholders.put("player","Steve");
        placeholders.put("server","lobby-01");

        YamlMessageService service = new YamlMessageService(new MapConfig(root));

        assertEquals("\u00A7a欢迎 Steve 来到 lobby-01",service.get("general.welcome",placeholders));
    }
}