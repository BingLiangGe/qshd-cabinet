package com.gizwits.lease.cabinet.enums;

/**
 * 智能柜协议类型枚举类
 * 定义了智能柜系统中的各种协议类型及其对应的描述信息
 */
public enum CabinetAndrProtocolType {



    // 心跳相关协议
    HEART_BEAT(1, "心跳"),  // 心跳协议，用于保持连接


    // 二维码相关协议
    REQUEST_QR_CODE(2, "请求生成二维码使用"),  // 请求生成二维码协议


    // 状态报告相关协议
    REPORT_ALL_STATUS(3, "整柜的状态"),  // 整柜状态报告协议


    // 借还操作相关协议
    SEND_BORROW(4, "下发借指令"),  // 下发借出指令协议
    REPORT_BORROW(5, "上报借订单结果"),  // 上报借出订单结果协议
    SEND_RETURN(6, "下发还指令"),  // 下发归还指令协议
    REPORT_RETURN(7, "上报订单归还结果"),  // 上报归还订单结果协议


    // 订单相关协议
    REPORT_ORDER_PROGRESS(8, "订单过程中仓门变化过程状态"),  // 订单进度报告协议


    // 仓门控制相关协议
    SEND_DOOR_DISABLE_ENABLE(9, "禁用,启用仓门"),  // 禁用/启用仓门协议
    SEND_DOOR_OPEN(10, "开仓门"),  // 开仓门协议


    // 设备控制相关协议
    SEND_DEVICE_REBOOT(11, "重启柜子"),  // 重启设备协议
    SEND_CABINET_SYNC(12, "同步utc 或者pin码"),  // 同步时间或PIN码协议


    // 二维码订单相关协议
    REPORT_ORDER_QRCODE(13, "二维码订单结果上报"),  // 二维码订单结果上报协议


    // 系统升级相关协议
    PUSH_OTA(14, "OTA 升级"),  // OTA升级协议


    // 版本报告相关协议
    REPORT_DOOR_VER(15, "单元仓软件版本上报"),  // 单元仓软件版本上报协议


    // 设备信息相关协议
    CABINET_SIMCARD_ICCID(16, "查询柜子流量卡的iccid 信息"),  // 查询流量卡ICCID信息协议


    // 列表同步相关协议
    SYNC_CABINET_DOOR_DISABLELIST(17, "柜子同步业仓门禁用列表"),  // 同步仓门禁用列表协议


    // 预警相关协议
    CABINET_WARNING(18, "柜子预警"),  // 柜子预警协议


    // 后台管理相关协议
    CABINET_EXIST_BACKEND(19, "柜子是否存在或者显示到业务后台"),  // 柜子存在状态协议
    CABINET_REPORT_EXCEPTION(20, "柜子上报数据处理异常"),  // 数据异常报告协议
    MANAGER_OPEN_DOOR(21, "下发柜子开仓门运营人员取或放电池"),  // 运营人员开仓门协议


    // 电量相关协议
    OUT_BATTERY_THRESHOLD(22, "出电池电量的阀值"),  // 电量阈值协议


    // 监控相关协议
    CABINET_DOOR_CAPTURE_SHOT(23, "柜门快照"),  // 柜门快照协议


    // 通知相关协议
    CABINET_OFFLINE_NOTICE(25, "服务设置柜子离线通知"),  // 离线通知协议


    // 热点控制相关协议
    CABINET_HOTSPOT_CTL(27, "柜子热点控制"),  // 热点控制协议


    // 升级相关协议
    CABINET_PULL_OTA(28, "柜子请求柜子APP最新版本");  // 请求最新版本协议

    // 协议类型编码
    private Integer type;

    // 协议描述信息
    private String desc;

    /**
     * 设置协议类型编码
     * @param type 协议类型编码
     */
    public void setType(Integer type) {

        this.type = type;
    }

    /**
     * 获取协议类型编码
     * @return 协议类型编码
     */
    public Integer getType() {

        return type;
    }

    /**
     * 获取协议描述信息
     * @return 协议描述信息
     */
    public String getDesc() {

        return desc;
    }

    /**
     * 设置协议描述信息
     * @param desc 协议描述信息
     */
    public void setDesc(String desc) {

        this.desc = desc;
    }

    /**
     * 构造函数
     * @param type 协议类型编码
     * @param desc 协议描述信息
     */
    CabinetAndrProtocolType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    /**
     * 根据编码获取对应的协议类型
     * @param code 协议类型编码
     * @return 对应的协议类型，如果不存在则返回null
     */
    public static CabinetAndrProtocolType get(Integer code) {

        for (CabinetAndrProtocolType cabinetProtocolType : values()) {
            if (cabinetProtocolType.type.equals(code)) {
                return cabinetProtocolType;
            }
        }
        return null;
    }

}
