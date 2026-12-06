package org.moboxmc.MoBoxGame.Lib.Protocol;

/**
 * 跨服消息协议常量。
 */
public final class ProtocolVersion {
    /**
     * 当前协议版本。
     *
     * 新增可选字段或新增消息类型可以保持版本不变；
     * 删除字段、修改语义或改变必填字段时必须递增。
     */
    public static final int CURRENT = 1;

    /** 默认自定义插件消息通道。 */
    public static final String CHANNEL = "moboxgame:network";

    private ProtocolVersion() {
    }
}
