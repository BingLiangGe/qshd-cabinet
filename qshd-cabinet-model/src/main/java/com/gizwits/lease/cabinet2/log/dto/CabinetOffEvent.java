package com.gizwits.lease.cabinet2.log.dto;

import org.springframework.context.ApplicationEvent;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-07-08 15:40:41
 */
public class CabinetOffEvent extends ApplicationEvent {

    private String mac;

    public CabinetOffEvent(String mac) {

        super(mac);
        this.mac = mac;
    }

    public String getMac() {

        return mac;
    }

    public void setMac(String mac) {

        this.mac = mac;
    }
}
