package com.gizwits.lease.device.cabinet2.protocol;

import org.springframework.context.ApplicationEvent;

public class SendCabinetEvent extends ApplicationEvent {

    private CabinetAndrProtocol cabinetAndrProtocol;

    public SendCabinetEvent(Object source) {

        super(source);
    }

    public CabinetAndrProtocol getCabinetAndrProtocol() {

        return cabinetAndrProtocol;
    }

    public void setCabinetAndrProtocol(CabinetAndrProtocol cabinetAndrProtocol) {

        this.cabinetAndrProtocol = cabinetAndrProtocol;
    }
}