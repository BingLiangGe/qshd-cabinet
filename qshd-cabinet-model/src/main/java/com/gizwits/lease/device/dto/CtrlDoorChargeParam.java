package com.gizwits.lease.device.dto;

public class CtrlDoorChargeParam {

    public static final int enableCharge = 1;

    public static final int disableCharge = 0;

    /**
     * 控制单元仓停止充电或者启用充电
     */
    private String cfg_type = "charge";

    /**
     * 0 = 关闭充电 1 = 开启充电
     */
    private Integer ctrl_type;

    /**
     * 仓门编号
     */
    private Integer idx;

    public String getCfg_type() {

        return cfg_type;
    }

    public void setCfg_type(String cfg_type) {

        this.cfg_type = cfg_type;
    }

    public Integer getCtrl_type() {

        return ctrl_type;
    }

    public void setCtrl_type(Integer ctrl_type) {

        this.ctrl_type = ctrl_type;
    }

    public Integer getIdx() {

        return idx;
    }

    public void setIdx(Integer idx) {

        this.idx = idx;
    }
}
