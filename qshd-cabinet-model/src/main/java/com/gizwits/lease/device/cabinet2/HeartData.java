package com.gizwits.lease.device.cabinet2;

import com.gizwits.lease.device.cabinet2.ota.dto.DoorVersionInfo;

import java.util.List;

public class HeartData {

    //总电量，单位：kwh
    private double energy;

    //可借用数量
    private Integer borrow_avail;

    //可还数量
    private Integer remand_avail;

    //是否可换，0 or 1
    private Integer exchange_avail;

    //电池数
    private Integer bat_sum;

    //门数
    private Integer door_sum;

    // 充电柜状态：
    // err -> 故障,
    // disable -> 停用,
    // normal -> 正常
    private Integer status;

    private Integer door_coding_status; //0 未编码 1 编码  DoorCodingStatus.java

    private List<DoorVersionInfo> doorsVer;

    /**
     * 柜子端的信号强度
     */
    private Integer rssi;

    /**
     * 是否静音
     */
    private Boolean if_speaker_mute;

    /**
     * 柜子喇叭音量
     */
    private Integer speaker_volume;

    /**
     * 热点状态
     */
    private Boolean if_ap_on;

    public double getEnergy() {

        return energy;
    }

    public void setEnergy(double energy) {

        this.energy = energy;
    }

    public Integer getBorrow_avail() {

        return borrow_avail;
    }

    public void setBorrow_avail(Integer borrow_avail) {

        this.borrow_avail = borrow_avail;
    }

    public Integer getRemand_avail() {

        return remand_avail;
    }

    public void setRemand_avail(Integer remand_avail) {

        this.remand_avail = remand_avail;
    }

    public Integer getExchange_avail() {

        return exchange_avail;
    }

    public void setExchange_avail(Integer exchange_avail) {

        this.exchange_avail = exchange_avail;
    }

    public Integer getBat_sum() {

        return bat_sum;
    }

    public void setBat_sum(Integer bat_sum) {

        this.bat_sum = bat_sum;
    }

    public Integer getDoor_sum() {

        return door_sum;
    }

    public void setDoor_sum(Integer door_sum) {

        this.door_sum = door_sum;
    }

    public Integer getStatus() {

        return status;
    }

    public void setStatus(Integer status) {

        this.status = status;
    }

    public Integer getDoor_coding_status() {

        return door_coding_status;
    }

    public void setDoor_coding_status(Integer door_coding_status) {

        this.door_coding_status = door_coding_status;
    }

    public List<DoorVersionInfo> getDoorsVer() {

        return doorsVer;
    }

    public void setDoorsVer(List<DoorVersionInfo> doorsVer) {

        this.doorsVer = doorsVer;
    }

    public Integer getRssi() {

        return rssi;
    }

    public void setRssi(Integer rssi) {

        this.rssi = rssi;
    }

    public Boolean getIf_speaker_mute() {

        return if_speaker_mute;
    }

    public void setIf_speaker_mute(Boolean if_speaker_mute) {

        this.if_speaker_mute = if_speaker_mute;
    }

    public Integer getSpeaker_volume() {

        return speaker_volume;
    }

    public void setSpeaker_volume(Integer speaker_volume) {

        this.speaker_volume = speaker_volume;
    }

    public Boolean getIf_ap_on() {

        return if_ap_on;
    }

    public void setIf_ap_on(Boolean if_ap_on) {

        this.if_ap_on = if_ap_on;
    }
}
