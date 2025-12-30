package com.gizwits.lease.netty.log.listener;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.cabinet2.log.dto.CabinetOffEvent;
import com.gizwits.lease.cabinet2.log.entity.CabinetOffLog;
import com.gizwits.lease.cabinet2log.dao.CabinetOffLogDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-07-08 15:44:26
 */
@Component
public class CabinetOffListener {

    private static final Logger logger = LoggerFactory.getLogger(CabinetOffListener.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private CabinetOffLogDao cabinetOffLogDao;

    @EventListener
    public void doOff(CabinetOffEvent cabinetOffEvent) {

        String mac = cabinetOffEvent.getMac();
        logger.info("mac={}|即将离线", mac);

        EntityWrapper<Device> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("mac", mac).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()).eq("hw_ver", "v2");
        Device device = deviceService.selectOne(entityWrapper);
        logger.info("设备信息：{}", device);
        if (Objects.nonNull(device)) {

            CabinetOffLog cabinetOffLog = new CabinetOffLog();
            cabinetOffLog.setCreateTime(new Date());
            cabinetOffLog.setMac(mac);
            cabinetOffLog.setSno(device.getSno());
            cabinetOffLog.setName(device.getName());

            String version = device.getVersion();
            cabinetOffLog.setMacVersion(version);
            cabinetOffLog.setMacDesc(getMacDesc(version));

            cabinetOffLogDao.insert(cabinetOffLog);

        } else {
            logger.error("mac={}|device is null", mac);
        }

    }

    private String getMacDesc(String version) {

        if (Objects.nonNull(version)) {
            if (version.startsWith("7_")) {
                return "一代升二代柜7寸屏";
            }

            if (version.startsWith("15_")) {
                return "一代升二代柜15寸屏";
            }

            return "二代柜";
        }

        return null;
    }
}
