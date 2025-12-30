package com.gizwits.lease.cabinet2.log.dto;

import org.springframework.context.ApplicationEvent;

public class Cabinet2LogEvent extends ApplicationEvent {

    private Object msg;

    public Object getMsg() {

        return msg;
    }

    public void setMsg(Object msg) {

        this.msg = msg;
    }

    public Cabinet2LogEvent(Object msg) {

        super(msg);
        this.msg = msg;
    }
}
