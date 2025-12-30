package com.gizwits.lease.device.cabinet2;

import java.io.Serializable;
import java.util.List;

public class FullCabinetData implements Serializable {

    private static final long serialVersionUID = -2804138068082981797L;

    private String cabinetStringStatus;

    private String cmdDescription;

    private String curConnectClientSessionId;

    private Integer heartbeatIndex;

    private Integer bat_sum;

    /**
     * 可借的数量
     */
    private Integer borrow_avail;

    private Integer door_coding_status;

    private Integer door_sum;

    /**
     * 电表度数
     */
    private Double energy;

    private Integer exchange_avail;

    private Boolean if_ap_on;

    private Boolean if_firefighter_active;

    private Boolean if_speaker_mute;

    /**
     * 可归还的电池数
     */
    private Integer remand_avail;

    private Integer rssi;

    private Integer screen_type;

    private Integer speaker_volume;

    /**
     * 电柜的状态，0, "正常";1, "故障";2, "停用";3, "繁忙"
     */
    private Integer status;

    /**
     * 当前更新时间
     */
    private Long status_time;

    private List<FullCabinetDoorData> doors;

    public String getCabinetStringStatus() {

        return cabinetStringStatus;
    }

    public void setCabinetStringStatus(String cabinetStringStatus) {

        this.cabinetStringStatus = cabinetStringStatus;
    }

    public String getCmdDescription() {

        return cmdDescription;
    }

    public void setCmdDescription(String cmdDescription) {

        this.cmdDescription = cmdDescription;
    }

    public String getCurConnectClientSessionId() {

        return curConnectClientSessionId;
    }

    public void setCurConnectClientSessionId(String curConnectClientSessionId) {

        this.curConnectClientSessionId = curConnectClientSessionId;
    }

    public Integer getHeartbeatIndex() {

        return heartbeatIndex;
    }

    public void setHeartbeatIndex(Integer heartbeatIndex) {

        this.heartbeatIndex = heartbeatIndex;
    }

    public Integer getBat_sum() {

        return bat_sum;
    }

    public void setBat_sum(Integer bat_sum) {

        this.bat_sum = bat_sum;
    }

    public Integer getBorrow_avail() {

        return borrow_avail;
    }

    public void setBorrow_avail(Integer borrow_avail) {

        this.borrow_avail = borrow_avail;
    }

    public Integer getDoor_coding_status() {

        return door_coding_status;
    }

    public void setDoor_coding_status(Integer door_coding_status) {

        this.door_coding_status = door_coding_status;
    }

    public Integer getDoor_sum() {

        return door_sum;
    }

    public void setDoor_sum(Integer door_sum) {

        this.door_sum = door_sum;
    }

    public Double getEnergy() {

        return energy;
    }

    public void setEnergy(Double energy) {

        this.energy = energy;
    }

    public Integer getExchange_avail() {

        return exchange_avail;
    }

    public void setExchange_avail(Integer exchange_avail) {

        this.exchange_avail = exchange_avail;
    }

    public Boolean getIf_ap_on() {

        return if_ap_on;
    }

    public void setIf_ap_on(Boolean if_ap_on) {

        this.if_ap_on = if_ap_on;
    }

    public Boolean getIf_firefighter_active() {

        return if_firefighter_active;
    }

    public void setIf_firefighter_active(Boolean if_firefighter_active) {

        this.if_firefighter_active = if_firefighter_active;
    }

    public Boolean getIf_speaker_mute() {

        return if_speaker_mute;
    }

    public void setIf_speaker_mute(Boolean if_speaker_mute) {

        this.if_speaker_mute = if_speaker_mute;
    }

    public Integer getRemand_avail() {

        return remand_avail;
    }

    public void setRemand_avail(Integer remand_avail) {

        this.remand_avail = remand_avail;
    }

    public Integer getRssi() {

        return rssi;
    }

    public void setRssi(Integer rssi) {

        this.rssi = rssi;
    }

    public Integer getScreen_type() {

        return screen_type;
    }

    public void setScreen_type(Integer screen_type) {

        this.screen_type = screen_type;
    }

    public Integer getSpeaker_volume() {

        return speaker_volume;
    }

    public void setSpeaker_volume(Integer speaker_volume) {

        this.speaker_volume = speaker_volume;
    }

    public Integer getStatus() {

        return status;
    }

    public void setStatus(Integer status) {

        this.status = status;
    }

    public Long getStatus_time() {

        return status_time;
    }

    public void setStatus_time(Long status_time) {

        this.status_time = status_time;
    }

    public List<FullCabinetDoorData> getDoors() {

        return doors;
    }

    public void setDoors(List<FullCabinetDoorData> doors) {

        this.doors = doors;
    }
}
