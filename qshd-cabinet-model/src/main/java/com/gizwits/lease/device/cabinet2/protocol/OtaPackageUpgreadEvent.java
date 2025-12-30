package com.gizwits.lease.device.cabinet2.protocol;

import org.springframework.context.ApplicationEvent;

public class OtaPackageUpgreadEvent extends ApplicationEvent {

    private CabinetAndrProtocol cabinetAndrProtocol;

    public CabinetAndrProtocol getCabinetAndrProtocol() {

        return cabinetAndrProtocol;
    }

    public void setCabinetAndrProtocol(CabinetAndrProtocol cabinetAndrProtocol) {

        this.cabinetAndrProtocol = cabinetAndrProtocol;
    }

    public OtaPackageUpgreadEvent(CabinetAndrProtocol cabinetAndrProtocol) {

        super(cabinetAndrProtocol);
        this.cabinetAndrProtocol = cabinetAndrProtocol;
    }
}
