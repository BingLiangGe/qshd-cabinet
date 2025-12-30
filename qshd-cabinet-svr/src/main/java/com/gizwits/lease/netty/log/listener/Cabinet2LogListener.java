package com.gizwits.lease.netty.log.listener;

import com.alibaba.fastjson.JSONObject;
import com.gizwits.lease.cabinet.enums.Cabinet2LogFrom;
import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2ConnectLogEvent;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogEvent;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.util.CommandParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.netty.log.listener
 * @Author: Micheal.chen
 * @CreateTime: 2019-04-03 14:59
 * @Description: ${Description}
 */
@Component
public class Cabinet2LogListener {

    private static final Logger logger = LoggerFactory.getLogger(Cabinet2LogListener.class);

    @Autowired
    private Cabinet2LogService cabinet2LogService;

    @EventListener
    public void CabinetLogMessageListener(Cabinet2LogEvent cabinet2LogEvent) {

        CabinetAndrProtocol cabinetAndrProtocol;
        if (cabinet2LogEvent.getMsg() instanceof CabinetAndrProtocol) {
            cabinetAndrProtocol = (CabinetAndrProtocol) cabinet2LogEvent.getMsg();
        } else {
            logger.warn("兼容日志string字符串=>{}", cabinet2LogEvent.getMsg());
            String data = cabinet2LogEvent.getMsg().toString();
            cabinetAndrProtocol = JSONObject.toJavaObject(JSONObject.parseObject(data), CabinetAndrProtocol.class);
        }

        if (Objects.nonNull(cabinetAndrProtocol)) {
            Cabinet2Log cabinet2Log = new Cabinet2Log();
            cabinet2Log.setCabinetMac(cabinetAndrProtocol.getMac());
            cabinet2Log.setCtx(cabinetAndrProtocol.toString());
            cabinet2Log.setCtime(new Date());
            cabinet2Log.setMsgType(cabinetAndrProtocol.getType());

            if (CabinetAndrProtocolType.HEART_BEAT.getType().equals(cabinetAndrProtocol.getType())) {
                cabinet2Log.setType(Cabinet2LogType.HEART_BEAT_LOG.getType());
            } else if (CabinetAndrProtocolType.SEND_BORROW.getType().equals(cabinetAndrProtocol.getType()) ||
                    CabinetAndrProtocolType.SEND_RETURN.getType().equals(cabinetAndrProtocol.getType()) ||
                    CabinetAndrProtocolType.REPORT_ORDER_QRCODE.getType().equals(cabinetAndrProtocol.getType()) ||
                    CabinetAndrProtocolType.REPORT_BORROW.getType().equals(cabinetAndrProtocol.getType()) ||
                    CabinetAndrProtocolType.REPORT_RETURN.getType().equals(cabinetAndrProtocol.getType())
            ) {
                cabinet2Log.setType(Cabinet2LogType.ORDER_LOG.getType());
            } else if (CabinetAndrProtocolType.CABINET_REPORT_EXCEPTION.getType().equals(cabinetAndrProtocol.getType())) {
                cabinet2Log.setType(Cabinet2LogType.EXCEPTION_LOG.getType());
            } else {
                cabinet2Log.setType(Cabinet2LogType.OTHER_LOG.getType());
            }

            if (CabinetAndrProtocolFrom.CABINET.getType().equals(cabinetAndrProtocol.getFrom())) {
                cabinet2Log.setFromType(Cabinet2LogFrom.FROM_CABINET.getFrom());
            } else {
                cabinet2Log.setFromType(Cabinet2LogFrom.FROM_SERVER.getFrom());
            }

            try {
                cabinet2Log.setCtx(cabinet2Log.getCtx() + "---> from: " + CommandParam.getHostIp());
                cabinet2LogService.insert(cabinet2Log);
            } catch (Exception exception) {
                logger.error("cabinetAndrProtocol=" + cabinetAndrProtocol.toString() + "  exception=" + exception);
                exception.printStackTrace();
            }

        }
    }

    @EventListener
    public void CabinetConnectServerLogMessageListener(Cabinet2ConnectLogEvent cabinet2ConnectLogEvent) {

        Cabinet2Log cabinet2Log = cabinet2ConnectLogEvent.getCabinet2Log();
        if (Objects.nonNull(cabinet2Log)) {
            try {
                cabinet2Log.setCtx(cabinet2Log.getCtx() + "---> from: " + CommandParam.getHostIp());
                cabinet2LogService.insert(cabinet2Log);
            } catch (Exception exception) {
                logger.error("cabinet2Log=" + cabinet2Log.toString() + "  exception=" + exception.getMessage());
                exception.printStackTrace();
            }
        }
    }

}
