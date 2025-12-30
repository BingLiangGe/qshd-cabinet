package com.gizwits.lease.device.cabinet2.ota.dto;

import java.util.Date;

public class OtaPackageUpgradeNoticeDto {

    /**
     * 验证固件
     */
    public static final Integer TYPE_CHECK_OTAPACKAGE = 0;

    /**
     * 通知升级
     */
    public static final Integer TYPE_UPGRADENOTICE = 1;

    private Integer ota_type;

    private Integer otaPackageId;

    private Date otaRuleBeginTime;

    /**
     * 升级规则sno
     */
    private String ruleSno;

    public Integer getOta_type() {

        return ota_type;
    }

    public void setOta_type(Integer ota_type) {

        this.ota_type = ota_type;
    }

    public Integer getOtaPackageId() {

        return otaPackageId;
    }

    public void setOtaPackageId(Integer otaPackageId) {

        this.otaPackageId = otaPackageId;
    }

    public Date getOtaRuleBeginTime() {

        return otaRuleBeginTime;
    }

    public void setOtaRuleBeginTime(Date otaRuleBeginTime) {

        this.otaRuleBeginTime = otaRuleBeginTime;
    }

    public String getRuleSno() {

        return ruleSno;
    }

    public void setRuleSno(String ruleSno) {

        this.ruleSno = ruleSno;
    }
}
