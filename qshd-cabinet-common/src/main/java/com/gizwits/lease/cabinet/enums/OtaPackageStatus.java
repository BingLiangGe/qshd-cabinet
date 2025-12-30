package com.gizwits.lease.cabinet.enums;

public enum OtaPackageStatus {

    UNCHECK(0, "未验证"),
    VERIFICATION(1, "已经验证");

    private Integer status;

    private String desc;

    public void setStatus(Integer status) {

        this.status = status;
    }

    public Integer getStatus() {

        return status;
    }

    public String getDesc() {

        return desc;
    }

    public void setDesc(String desc) {

        this.desc = desc;
    }

    OtaPackageStatus(Integer status, String desc) {

        this.status = status;
        this.desc = desc;
    }

    public static OtaPackageStatus get(Integer code) {

        for (OtaPackageStatus otaPackageStatus : values()) {
            if (otaPackageStatus.status.equals(code)) {
                return otaPackageStatus;
            }
        }
        return null;
    }
}
