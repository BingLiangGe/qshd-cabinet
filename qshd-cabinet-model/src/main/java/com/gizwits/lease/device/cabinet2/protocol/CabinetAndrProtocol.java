package com.gizwits.lease.device.cabinet2.protocol;

import java.io.Serializable;

public class CabinetAndrProtocol implements Serializable {

    /**
     * 控制类型
     */
    private Integer type;

    /**
     * 内容
     */
    private String data;

    /**
     * 时间戳
     */
    private long ts;

    private String mac;

    /**
     * 0柜子，1服务端，2小程序端
     */
    private Integer from;

    private boolean ack;

    public Integer getType() {

        return type;
    }

    public void setType(Integer type) {

        this.type = type;
    }

    public String getData() {

        return data;
    }

    public void setData(String data) {

        this.data = data;
    }

    public long getTs() {

        return ts;
    }

    public void setTs(long ts) {

        this.ts = ts;
    }

    public String getMac() {

        return mac;
    }

    public void setMac(String mac) {

        this.mac = mac;
    }

    public Integer getFrom() {

        return from;
    }

    public void setFrom(Integer from) {

        this.from = from;
    }

    public boolean isAck() {

        return ack;
    }

    public void setAck(boolean ack) {

        this.ack = ack;
    }

    @Override
    public String toString() {

        return "CabinetAndrProtocol{" +
                "type=" + type +
                ", data=" + data +
                ", ts=" + ts +
                ", mac='" + mac + '\'' +
                ", from=" + from +
                ", ack=" + ack +
                '}';
    }
}
