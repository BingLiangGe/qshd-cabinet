package com.gizwits.lease.device.battery.dto;

import java.io.Serializable;

public class BatteryUpdateDto implements Serializable {

    /**
     * 电池条码
     */
    private String barCode;

    /**
     * 单元仓编号
     */
    private Integer cabinetIndex;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 电池状态
     */
    private Integer batteryStatus;

    /**
     * 备注
     */
    private String remark;

    /**
     * 来源
     */
    private Integer source;

    public String getBarCode() {

        return barCode;
    }

    public void setBarCode(String barCode) {

        this.barCode = barCode;
    }

    public Integer getCabinetIndex() {

        return cabinetIndex;
    }

    public void setCabinetIndex(Integer cabinetIndex) {

        this.cabinetIndex = cabinetIndex;
    }

    public String getOrderNo() {

        return orderNo;
    }

    public void setOrderNo(String orderNo) {

        this.orderNo = orderNo;
    }

    public Integer getBatteryStatus() {

        return batteryStatus;
    }

    public void setBatteryStatus(Integer batteryStatus) {

        this.batteryStatus = batteryStatus;
    }

    public String getRemark() {

        return remark;
    }

    public void setRemark(String remark) {

        this.remark = remark;
    }

    public Integer getSource() {

        return source;
    }

    public void setSource(Integer source) {

        this.source = source;
    }
}
