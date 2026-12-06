package org.moboxmc.MoBoxGame.Lib.Protocol;

import org.junit.Test;
import org.moboxmc.MoBoxGame.Lib.Platform.LibLogger;
import org.moboxmc.MoBoxGame.Lib.Platform.LibScheduler;
import org.moboxmc.MoBoxGame.Lib.Platform.LibTask;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformAdapter;
import org.moboxmc.MoBoxGame.Lib.Platform.PlatformPlayer;
import org.moboxmc.MoBoxGame.Lib.Platform.PluginMessenger;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class MessageBusTest {
    @Test
    public void shouldUnregisterBusinessHandler() throws Exception {
        TestPlatform platform = new TestPlatform();
        MessageBus bus = new MessageBus(platform,new GsonMessageCodec(),ProtocolVersion.CHANNEL);
        final int[] handled = new int[1];
        MessageHandler handler = new MessageHandler() {
            @Override
            public void handle(NetworkMessage message) {
                handled[0]++;
            }
        };
        bus.register(MessageType.PLAYER_LEAVE_GAME,handler);
        bus.start();

        NetworkMessage message = NetworkMessage.create(MessageType.PLAYER_LEAVE_GAME,"proxy","server:test-01");
        byte[] data = new GsonMessageCodec().encode(message);
        platform.messenger.emit(new RawMessage(ProtocolVersion.CHANNEL,"proxy",data));
        assertEquals(1,handled[0]);

        bus.unregister(MessageType.PLAYER_LEAVE_GAME,handler);
        platform.messenger.emit(new RawMessage(ProtocolVersion.CHANNEL,"proxy",data));
        assertEquals(1,handled[0]);

        bus.stop();
    }

    private static class TestPlatform implements PlatformAdapter {
        private final TestLogger logger = new TestLogger();
        private final DirectScheduler scheduler = new DirectScheduler();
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
            return false;
        }

        @Override
        public void setDebug(boolean debug) {
            //测试日志忽略
        }
    }

    private static class DirectScheduler implements LibScheduler {
        private final LibTask task = new TestTask();

        @Override
        public void runSync(Runnable task) {
            task.run();
        }

        @Override
        public void runAsync(Runnable task) {
            task.run();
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
        private RawMessageHandler handler;

        private void emit(RawMessage message) {
            if (handler != null) {
                handler.handle(message);
            }
        }

        @Override
        public void registerIncoming(String channel, RawMessageHandler handler) {
            this.handler = handler;
        }

        @Override
        public void unregisterIncoming(String channel) {
            this.handler = null;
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
