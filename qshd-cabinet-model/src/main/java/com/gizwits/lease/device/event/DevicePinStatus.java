package com.gizwits.lease.device.event;

public enum DevicePinStatus {
    
    NEWGENERATION(1, "新生成"),
    ALREADYUSED(2, "已领用"),
    CONSUMED(3, "已消费"),
    EXPIRED(4, "已过期");

    private Integer code;

    private String msg;

    DevicePinStatus(int key, String msg) {

        this.code = key;
        this.msg = msg;
    }

    public Integer getCode() {

        return code;
    }

    public void setCode(Integer code) {

        this.code = code;
    }

    public String getMsg() {

        return msg;
    }

    public void setMsg(String msg) {

        this.msg = msg;
    }

    public static DevicePinStatus get(Integer code) {

        for (DevicePinStatus pinStatus : values()) {
            if (pinStatus.code.equals(code)) {
                return pinStatus;
            }
        }
        return null;
    }
}
