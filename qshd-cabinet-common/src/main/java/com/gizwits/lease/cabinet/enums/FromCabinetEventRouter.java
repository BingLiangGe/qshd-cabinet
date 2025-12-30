package com.gizwits.lease.cabinet.enums;

public enum FromCabinetEventRouter {

    NETTY(1, "netty tcp 协议上报"),
    HTTP_APP(2, "http 协议上报");

    private Integer type;

    private String desc;

    public void setType(Integer type) {

        this.type = type;
    }

    public Integer getType() {

        return type;
    }

    public String getDesc() {

        return desc;
    }

    public void setDesc(String desc) {

        this.desc = desc;
    }

    FromCabinetEventRouter(Integer type, String desc) {

        this.type = type;
        this.desc = desc;
    }

    public static FromCabinetEventRouter get(Integer code) {

        for (FromCabinetEventRouter fromCabinetEventRouter : values()) {
            if (fromCabinetEventRouter.type.equals(code)) {
                return fromCabinetEventRouter;
            }
        }
        return null;
    }
}
