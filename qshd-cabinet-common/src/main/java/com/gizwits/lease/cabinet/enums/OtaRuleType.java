package com.gizwits.lease.cabinet.enums;

public enum OtaRuleType {

    /**
     * 选择这个类型之后 如果线下有柜子离线未能升级到这个版本，则柜子再次上线之后会自动升级到这个规则版本
     */
    ALL_CABINET_(0, "升级所有柜子"),

    /**
     * 该地区的所有柜子进行升级
     */
    CITY_CABINET(1, "城市"),

    /**
     * 选择这个升级规则之后其它未选中的设备不会进行升级
     */
    PART_CABINET(2, "灰度柜子mac地址");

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

    OtaRuleType(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static OtaRuleType get(Integer code) {

        for (OtaRuleType otaRuleType : values()) {
            if (otaRuleType.type.equals(code)) {
                return otaRuleType;
            }
        }

        return null;
    }
}
