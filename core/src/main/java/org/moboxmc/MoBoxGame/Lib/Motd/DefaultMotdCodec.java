package org.moboxmc.MoBoxGame.Lib.Motd;

import org.moboxmc.MoBoxGame.Lib.Model.GameState;
import org.moboxmc.MoBoxGame.Lib.Model.MotdStatus;
import org.moboxmc.MoBoxGame.Lib.Model.ServerType;

/**
 * 默认 MOTD 机器行编解码实现。
 *
 * 格式：
 * MBG|服务器类型|游戏ID|房间号|状态|在线数|预约数|最大数|地图ID
 */
public class DefaultMotdCodec implements MotdCodec {
    private static final String PREFIX = "MBG";
    private static final int FIELD_COUNT = 9;

    @Override
    public String encode(MotdStatus status) {
        if (status == null || !status.isValid()) {
            throw new IllegalArgumentException("MOTD 状态不完整");
        }
        return PREFIX
                + "|" + status.getServerType().getCode()
                + "|" + safeField(status.getGameId())
                + "|" + safeField(status.getRoomId())
                + "|" + status.getState().name()
                + "|" + status.getOnline()
                + "|" + status.getReserved()
                + "|" + status.getMax()
                + "|" + safeField(status.getMapId());
    }

    @Override
    public MotdParseResult decode(String machineLine) {
        if (machineLine == null || machineLine.trim().isEmpty()) {
            return MotdParseResult.failure("机器行内容为空");
        }
        String[] fields = machineLine.trim().split("\\|",-1);
        if (fields.length != FIELD_COUNT) {
            return MotdParseResult.failure("字段数量不正确：" + fields.length);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        if (fields[2].isEmpty() || fields[3].isEmpty() || fields[8].isEmpty()) {
            return MotdParseResult.failure("游戏ID、房间号或地图ID为空");
        }
        if (!PREFIX.equals(fields[0])) {
            return MotdParseResult.failure("状态格式标识不正确：" + fields[0]);
        }
        ServerType serverType = ServerType.fromCode(fields[1]);
        if (serverType == null) {
            return MotdParseResult.failure("未知服务器类型：" + fields[1]);
        }
        GameState state = GameState.fromCode(fields[4]);
        if (state == null) {
            return MotdParseResult.failure("未知游戏状态：" + fields[4]);
        }
        int online = parseInt(fields[5],-1);
        int reserved = parseInt(fields[6],-1);
        int max = parseInt(fields[7],-1);
        if (online < 0 || reserved < 0 || max < 0) {
            return MotdParseResult.failure("人数字段不是有效整数");
        }
        if (online > max) {
            return MotdParseResult.failure("在线人数大于最大人数");
        }
        MotdStatus status = new MotdStatus();
        status.setServerType(serverType);
        status.setGameId(fields[2]);
        status.setRoomId(fields[3]);
        status.setState(state);
        status.setOnline(online);
        status.setReserved(reserved);
        status.setMax(max);
        status.setMapId(fields[8]);
        return MotdParseResult.success(status);
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private String safeField(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        return value.trim().replace('|','-');
    }
}