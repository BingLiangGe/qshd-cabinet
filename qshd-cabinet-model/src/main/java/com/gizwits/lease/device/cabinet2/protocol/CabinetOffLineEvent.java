package com.gizwits.lease.device.cabinet2.protocol;

import org.springframework.context.ApplicationEvent;

public class CabinetOffLineEvent extends ApplicationEvent {

    private String cabinetMac;

    private String offLineDesc;

    private boolean onLine;

    public CabinetOffLineEvent(String cabinetMac) {

        super(cabinetMac);
        this.cabinetMac = cabinetMac;
    }

    public String getCabinetMac() {

        return cabinetMac;
    }

    public void setCabinetMac(String cabinetMac) {

        this.cabinetMac = cabinetMac;
    }

    public String getOffLineDesc() {

        return offLineDesc;
    }

    public void setOffLineDesc(String offLineDesc) {

        this.offLineDesc = offLineDesc;
    }

    public boolean isOnLine() {

        return onLine;
    }

    public void setOnLine(boolean onLine) {

        this.onLine = onLine;
    }
}
