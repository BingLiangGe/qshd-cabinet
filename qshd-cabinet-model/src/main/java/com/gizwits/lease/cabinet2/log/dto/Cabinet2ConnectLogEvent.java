package com.gizwits.lease.cabinet2.log.dto;

import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import org.springframework.context.ApplicationEvent;

public class Cabinet2ConnectLogEvent extends ApplicationEvent {

    Cabinet2Log cabinet2Log;

    public Cabinet2ConnectLogEvent(Cabinet2Log cabinet2Log) {

        super(cabinet2Log);
        this.cabinet2Log = cabinet2Log;
    }

    public Cabinet2Log getCabinet2Log() {

        return cabinet2Log;
    }

    public void setCabinet2Log(Cabinet2Log cabinet2Log) {

        this.cabinet2Log = cabinet2Log;
    }
}