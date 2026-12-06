package org.moboxmc.MoBoxGame.Lib.Motd;

import org.moboxmc.MoBoxGame.Lib.Model.MotdStatus;

/**
 * MOTD 机器行编解码接口。
 */
public interface MotdCodec {
    /**
     * 生成第二行机器可读状态。
     */
    String encode(MotdStatus status);

    /**
     * 解析第二行机器可读状态，解析失败时返回不可用结果而不是抛异常。
     */
    MotdParseResult decode(String machineLine);
}