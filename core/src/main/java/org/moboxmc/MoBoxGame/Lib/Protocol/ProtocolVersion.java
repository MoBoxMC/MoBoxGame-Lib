package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 跨服消息协议常量。
 */
public final class ProtocolVersion {
    /** 当前协议版本。任何字段或消息语义变更都必须递增。 */
    public static final int CURRENT = 1;

    /** 默认自定义插件消息通道。 */
    public static final String CHANNEL = "moboxgame:network";

    private ProtocolVersion() {
    }
}