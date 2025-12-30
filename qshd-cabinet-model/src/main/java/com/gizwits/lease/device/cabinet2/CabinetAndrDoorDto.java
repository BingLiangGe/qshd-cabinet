package com.gizwits.lease.device.cabinet2;

import java.util.List;

public class CabinetAndrDoorDto {

    /**
     * Android版本
     */
    private String apk_version;

    /**
     * Android ROM版本
     */
    private String rom_version_date;

    /**
     * 消防版的固件版本
     */
    private Integer fire_dev_ver;

    /**
     * 水泵版的版本号
     */
    private Integer pump_dev_ver;

    private List<CabinetAndrDoorInfo> doors;

    /**
     * 升级规则sno（升级后上报）
     */
    private String rule_sno;

    public String getApk_version() {

        return apk_version;
    }

    public void setApk_version(String apk_version) {

        this.apk_version = apk_version;
    }

    public String getRom_version_date() {

        return rom_version_date;
    }

    public void setRom_version_date(String rom_version_date) {

        this.rom_version_date = rom_version_date;
    }

    public Integer getFire_dev_ver() {

        return fire_dev_ver;
    }

    public void setFire_dev_ver(Integer fire_dev_ver) {

        this.fire_dev_ver = fire_dev_ver;
    }

    public Integer getPump_dev_ver() {

        return pump_dev_ver;
    }

    public void setPump_dev_ver(Integer pump_dev_ver) {

        this.pump_dev_ver = pump_dev_ver;
    }

    public List<CabinetAndrDoorInfo> getDoors() {

        return doors;
    }

    public void setDoors(List<CabinetAndrDoorInfo> doors) {

        this.doors = doors;
    }

    public String getRule_sno() {

        return rule_sno;
    }

    public void setRule_sno(String rule_sno) {

        this.rule_sno = rule_sno;
    }
}
