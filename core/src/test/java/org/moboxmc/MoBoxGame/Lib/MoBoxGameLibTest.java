package org.moboxmc.MoBoxGame.Lib;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Config.Config;
import org.moboxmc.MoBoxGame.Lib.Config.ConfigService;
import org.moboxmc.MoBoxGame.Lib.Config.MapConfig;
import org.moboxmc.MoBoxGame.Lib.Message.MessagePrefix;
import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;
import org.moboxmc.MoBoxGame.Lib.Protocol.RawMessageHandler;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class MoBoxGameLibTest {
    @Before
    public void clearGlobalPrefix() {
        MessagePrefix.clear();
    }

    @After
    public void clearGlobalPrefixAfter() {
        MessagePrefix.clear();
    }

    @Test
    public void shouldNotTreatPluginConfigVersionAsLibVersion() {
        Map<String,Object> configMap = new LinkedHashMap<String,Object>();
        configMap.put("config-version",2);

        Map<String,Object> protocol = new LinkedHashMap<String,Object>();
        protocol.put("version",1);
        protocol.put("channel","moboxgame:network");
        configMap.put("protocol",protocol);

        Map<String,Object> messagesMap = new LinkedHashMap<String,Object>();
        messagesMap.put("prefix","&b[MoBoxGame] &r");

        TestConfigService configService = new TestConfigService(new MapConfig(configMap),new MapConfig(messagesMap));
        MoBoxGameLib lib = new MoBoxGameLib(new TestPlatformAdapter(),configService);

        assertEquals("0.1.0-SNAPSHOT",lib.getVersion());
        assertEquals(1,lib.getProtocolVersion());

        lib.reload();

        assertEquals("0.1.0-SNAPSHOT",lib.getVersion());
        assertEquals(1,lib.getProtocolVersion());
    }

    @Test
    public void shouldApplyRefreshAndClearGlobalPrefix() {
        Map<String,Object> configMap = new LinkedHashMap<String,Object>();
        Map<String,Object> protocol = new LinkedHashMap<String,Object>();
        protocol.put("version",1);
        protocol.put("channel","moboxgame:network");
        configMap.put("protocol",protocol);

        Map<String,Object> messagesMap = new LinkedHashMap<String,Object>();
        messagesMap.put("prefix","&b[Lib] &r");
        TestConfigService configService = new TestConfigService(new MapConfig(configMap),new MapConfig(messagesMap));
        MoBoxGameLib lib = new MoBoxGameLib(new TestPlatformAdapter(),configService);

        lib.start();
        assertEquals("\u00A7b[Lib] \u00A7r",MessagePrefix.get());

        messagesMap.put("prefix","&d[Updated] &r");
        lib.reload();
        assertEquals("\u00A7d[Updated] \u00A7r",MessagePrefix.get());

        lib.stop();
        assertNull(MessagePrefix.get());
    }

    private static class TestConfigService implements ConfigService {
        private final Config config;
        private final Config messages;

        private TestConfigService(Config config, Config messages) {
            this.config = config;
            this.messages = messages;
        }

        @Override
        public Path getDataDirectory() {
            return null;
        }

        @Override
        public Config getConfig() {
            return config;
        }

        @Override
        public Config getMessages() {
            return messages;
        }

        @Override
        public void reload() {
            //测试配置没有底层文件，无需重载
        }
    }

    private static class TestPlatformAdapter implements PlatformAdapter {
        private final TestLogger logger = new TestLogger();
        private final TestScheduler scheduler = new TestScheduler();
        private final TestMessenger messenger = new TestMessenger();

        @Override
        public String getServerId() {
            return "test-01";
        }

        @Override
        public LibLogger getLogger() {
            return logger;
        }

        @Override
        public LibScheduler getScheduler() {
            return scheduler;
        }

        @Override
        public PluginMessenger getMessenger() {
            return messenger;
        }

        @Override
        public PlatformPlayer getPlayer(UUID uuid) {
            return null;
        }

        @Override
        public PlatformPlayer getPlayer(String name) {
            return null;
        }

        @Override
        public Collection<PlatformPlayer> getOnlinePlayers() {
            return Collections.emptyList();
        }
    }

    private static class TestLogger implements LibLogger {
        private boolean debug;

        @Override
        public void info(String message) {
            //测试日志忽略
        }

        @Override
        public void warn(String message) {
            //测试日志忽略
        }

        @Override
        public void error(String message) {
            //测试日志忽略
        }

        @Override
        public void error(String message, Throwable throwable) {
            //测试日志忽略
        }

        @Override
        public void debug(String message) {
            //测试日志忽略
        }

        @Override
        public boolean isDebug() {
            return debug;
        }

        @Override
        public void setDebug(boolean debug) {
            this.debug = debug;
        }
    }

    private static class TestScheduler implements LibScheduler {
        private final LibTask task = new TestTask();

        @Override
        public void runSync(Runnable task) {
            //测试调度忽略
        }

        @Override
        public void runAsync(Runnable task) {
            //测试调度忽略
        }

        @Override
        public LibTask runSyncLater(Runnable task, long delayMillis) {
            return this.task;
        }

        @Override
        public LibTask runSyncTimer(Runnable task, long delayMillis, long periodMillis) {
            return this.task;
        }

        @Override
        public void cancelAll() {
            //测试调度忽略
        }
    }

    private static class TestTask implements LibTask {
        @Override
        public void cancel() {
            //测试任务忽略
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    private static class TestMessenger implements PluginMessenger {
        @Override
        public void registerIncoming(String channel, RawMessageHandler handler) {
            //测试消息忽略
        }

        @Override
        public void unregisterIncoming(String channel) {
            //测试消息忽略
        }

        @Override
        public void sendToProxy(UUID playerId, String channel, byte[] data) {
            //测试消息忽略
        }

        @Override
        public void sendToServer(String serverId, String channel, byte[] data) {
            //测试消息忽略
        }

        @Override
        public void sendToPlayer(UUID playerId, String channel, byte[] data) {
            //测试消息忽略
        }
    }
}
