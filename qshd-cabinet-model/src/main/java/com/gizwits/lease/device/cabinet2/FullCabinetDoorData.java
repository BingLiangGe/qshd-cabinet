package com.gizwits.lease.device.cabinet2;

import java.io.Serializable;

public class FullCabinetDoorData implements Serializable {

    private static final long serialVersionUID = 8095550499790823362L;

    private String batteryErrorsStringHex;

    private String doorDescription;

    /**
     * 电池条码
     */
    private String sn;

    /**
     * 仓门禁用情况 0 = 启用 1 = 禁用
     */
    private Integer banstat;

    /**
     * 电芯实时最高温度
     */
    private Integer battery_chip_realtime_highest_temperature;

    private Integer charger_status;

    private Integer devId;

    /**
     * 仓门
     */
    private Integer door_no;

    /**
     * 剩余电量
     */
    private Integer energy_left;

    /**
     * true 表示当前正常活跃状态  false 表示掉仓，或者仓门已挂
     */
    private Boolean if_active;

    /**
     * true表示电池锁已锁， false 表示电池锁打开
     */
    private Boolean if_battery_lock;

    private Boolean if_communicate_ok;

    /**
     * true表示仓门锁已锁，false 表示餐门锁打开
     */
    private Boolean if_door_lock;

    /**
     * true 仓门突变从有电池变为无电池
     */
    private Boolean if_sudden_change;

    /**
     * true 表示行程开关关闭，false 行程开关打开
     */
    private Boolean if_switch_close;

    private Integer index;

    /**
     * 仓门状态
     */
    private Integer status;

    /**
     * 电池压差，单位mV
     */
    private Integer volume_diff;

    public String getBatteryErrorsStringHex() {

        return batteryErrorsStringHex;
    }

    public void setBatteryErrorsStringHex(String batteryErrorsStringHex) {

        this.batteryErrorsStringHex = batteryErrorsStringHex;
    }

    public String getDoorDescription() {

        return doorDescription;
    }

    public void setDoorDescription(String doorDescription) {

        this.doorDescription = doorDescription;
    }

    public String getSn() {

        return sn;
    }

    public void setSn(String sn) {

        this.sn = sn;
    }

    public Integer getBanstat() {

        return banstat;
    }

    public void setBanstat(Integer banstat) {

        this.banstat = banstat;
    }

    public Integer getBattery_chip_realtime_highest_temperature() {

        return battery_chip_realtime_highest_temperature;
    }

    public void setBattery_chip_realtime_highest_temperature(Integer battery_chip_realtime_highest_temperature) {

        this.battery_chip_realtime_highest_temperature = battery_chip_realtime_highest_temperature;
    }

    public Integer getCharger_status() {

        return charger_status;
    }

    public void setCharger_status(Integer charger_status) {

        this.charger_status = charger_status;
    }

    public Integer getDevId() {

        return devId;
    }

    public void setDevId(Integer devId) {

        this.devId = devId;
    }

    public Integer getDoor_no() {

        return door_no;
    }

    public void setDoor_no(Integer door_no) {

        this.door_no = door_no;
    }

    public Integer getEnergy_left() {

        return energy_left;
    }

    public void setEnergy_left(Integer energy_left) {

        this.energy_left = energy_left;
    }

    public Boolean getIf_active() {

        return if_active;
    }

    public void setIf_active(Boolean if_active) {

        this.if_active = if_active;
    }

    public Boolean getIf_battery_lock() {

        return if_battery_lock;
    }

    public void setIf_battery_lock(Boolean if_battery_lock) {

        this.if_battery_lock = if_battery_lock;
    }

    public Boolean getIf_communicate_ok() {

        return if_communicate_ok;
    }

    public void setIf_communicate_ok(Boolean if_communicate_ok) {

        this.if_communicate_ok = if_communicate_ok;
    }

    public Boolean getIf_door_lock() {

        return if_door_lock;
    }

    public void setIf_door_lock(Boolean if_door_lock) {

        this.if_door_lock = if_door_lock;
    }

    public Boolean getIf_sudden_change() {

        return if_sudden_change;
    }

    public void setIf_sudden_change(Boolean if_sudden_change) {

        this.if_sudden_change = if_sudden_change;
    }

    public Boolean getIf_switch_close() {

        return if_switch_close;
    }

    public void setIf_switch_close(Boolean if_switch_close) {

        this.if_switch_close = if_switch_close;
    }

    public Integer getIndex() {

        return index;
    }

    public void setIndex(Integer index) {

        this.index = index;
    }

    public Integer getStatus() {

        return status;
    }

    public void setStatus(Integer status) {

        this.status = status;
    }

    public Integer getVolume_diff() {

        return volume_diff;
    }

    public void setVolume_diff(Integer volume_diff) {

        this.volume_diff = volume_diff;
    }
}
