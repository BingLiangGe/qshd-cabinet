package com.gizwits.lease.device.cabinet2;

import java.io.Serializable;

public class CabinetDoorConfig implements Serializable {

    private static final long serialVersionUID = 6224895087215610229L;

    /**
     * 0 柜子自己禁用上报  1 业务后台控制禁用上报
     */
    private Integer ctrlFrom;

    /**
     * true 禁用 false 启用
     */
    private boolean forbidden_door;

    /**
     * true 断充 false 开启充电
     */
    private boolean stop_charge;

    private Integer door_no;

    private String reason;

    public Integer getCtrlFrom() {

        return ctrlFrom;
    }

    public void setCtrlFrom(Integer ctrlFrom) {

        this.ctrlFrom = ctrlFrom;
    }

    public boolean isForbidden_door() {

        return forbidden_door;
    }

    public void setForbidden_door(boolean forbidden_door) {

        this.forbidden_door = forbidden_door;
    }

    public boolean isStop_charge() {

        return stop_charge;
    }

    public void setStop_charge(boolean stop_charge) {

        this.stop_charge = stop_charge;
    }

    public Integer getDoor_no() {

        return door_no;
    }

    public void setDoor_no(Integer door_no) {

        this.door_no = door_no;
    }

    public String getReason() {

        return reason;
    }

    public void setReason(String reason) {

        this.reason = reason;
    }

    @Override
    public String toString() {

        return "CabinetDoorConfig{" +
                "ctrlFrom=" + ctrlFrom +
                ", forbidden_door=" + forbidden_door +
                ", stop_charge=" + stop_charge +
                ", door_no=" + door_no +
                ", reason='" + reason + '\'' +
                '}';
    }
}
