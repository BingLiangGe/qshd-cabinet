package com.gizwits.lease.device.cabinet2.protocol;

import org.springframework.context.ApplicationEvent;

public class FromCabinetEvent extends ApplicationEvent {

    private CabinetAndrProtocol cabinetAndrProtocol;

    private Integer router;

    public FromCabinetEvent(Object source) {

        super(source);

    }

    public CabinetAndrProtocol getCabinetAndrProtocol() {

        return cabinetAndrProtocol;
    }

    public void setCabinetAndrProtocol(CabinetAndrProtocol cabinetAndrProtocol) {

        this.cabinetAndrProtocol = cabinetAndrProtocol;
    }

    public Integer getRouter() {

        return router;
    }

    public void setRouter(Integer router) {

        this.router = router;
    }
}
