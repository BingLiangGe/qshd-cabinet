package com.gizwits.lease.device.cabinet2;

public class CabinetScanQrCodeResultData {

    private boolean is_online;

    private Integer opt_type;//0代表借电，1还电码，2代表换电

    private boolean validTime;//二维码是否已经失效，柜子那边根据二维码中的时间戳进行判断

    private long order_ts;//订单发生时间 毫秒

    private String returnOrderNo;//归还的订单号

    private Integer returnDoorNo;//归还的仓门

    private String returnBarCode;//归还的电池条码

    private Integer returnType;//归还结果类型 对应OrderAbnormalReason.java

    //    private Integer orderResultType;//订单结果类型 对应OrderAbnormalReason.java
    private String borrowOrderNo;//借订单号

    private String borrowBarCode;//借电池条码

    private Integer borrowDoorNo;//借仓门号

    private Integer borrowType;//借订单结果类型 对应OrderAbnormalReason.java

    public boolean isIs_online() {

        return is_online;
    }

    public void setIs_online(boolean is_online) {

        this.is_online = is_online;
    }

    public Integer getOpt_type() {

        return opt_type;
    }

    public void setOpt_type(Integer opt_type) {

        this.opt_type = opt_type;
    }

    public boolean isValidTime() {

        return validTime;
    }

    public void setValidTime(boolean validTime) {

        this.validTime = validTime;
    }

    public long getOrder_ts() {

        return order_ts;
    }

    public void setOrder_ts(long order_ts) {

        this.order_ts = order_ts;
    }

    public String getReturnOrderNo() {

        return returnOrderNo;
    }

    public void setReturnOrderNo(String returnOrderNo) {

        this.returnOrderNo = returnOrderNo;
    }

    public Integer getReturnDoorNo() {

        return returnDoorNo;
    }

    public void setReturnDoorNo(Integer returnDoorNo) {

        this.returnDoorNo = returnDoorNo;
    }

    public String getReturnBarCode() {

        return returnBarCode;
    }

    public void setReturnBarCode(String returnBarCode) {

        this.returnBarCode = returnBarCode;
    }

    public Integer getReturnType() {

        return returnType;
    }

    public void setReturnType(Integer returnType) {

        this.returnType = returnType;
    }

    public String getBorrowOrderNo() {

        return borrowOrderNo;
    }

    public void setBorrowOrderNo(String borrowOrderNo) {

        this.borrowOrderNo = borrowOrderNo;
    }

    public String getBorrowBarCode() {

        return borrowBarCode;
    }

    public void setBorrowBarCode(String borrowBarCode) {

        this.borrowBarCode = borrowBarCode;
    }

    public Integer getBorrowDoorNo() {

        return borrowDoorNo;
    }

    public void setBorrowDoorNo(Integer borrowDoorNo) {

        this.borrowDoorNo = borrowDoorNo;
    }

    public Integer getBorrowType() {

        return borrowType;
    }

    public void setBorrowType(Integer borrowType) {

        this.borrowType = borrowType;
    }
}
