package com.gizwits.lease.cabinet.enums;

public enum OtapackageType {
    
    CABINET_APK(0, "柜子APK"),
    DOOR_FIRMWARE(1, "单元仓固件"),
    FIRE_SYS_FIRMWARE(2, "消防固件"),
    CABINET_FIRMWARE(3, "系统固件"),
    CABINET_PUMP_FIRMWARE(4, "柜子水泵板固件");

    private Integer type;

    private String desc;

    public void setType(Integer type) {

        this.type = type;
    }

    public Integer getType() {

        return type;
    }

    public String getDesc() {

        return desc;
    }

    public void setDesc(String desc) {

        this.desc = desc;
    }

    OtapackageType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtapackageType get(Integer code) {

        for (OtapackageType otapackageType : values()) {
            if (otapackageType.type.equals(code)) {
                return otapackageType;
            }
        }
        return null;
    }

}
