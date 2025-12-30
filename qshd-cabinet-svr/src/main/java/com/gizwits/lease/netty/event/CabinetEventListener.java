package com.gizwits.lease.netty.event;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.gizwits.boot.utils.StringKit;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.BoliweiHeartAParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.boliwei.PushToDingDingService;
import com.gizwits.lease.boliwei.qshd.BoliweiCtrlResponseParam;
import com.gizwits.lease.cabinet.enums.Cabinet2LogFrom;
import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.CabinetDoorConfigCtrlFrom;
import com.gizwits.lease.cabinet.enums.FromCabinetEventRouter;
import com.gizwits.lease.cabinet.enums.OtapackageType;
import com.gizwits.lease.cabinet.service.CabinetPasswordService;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogEvent;
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
import com.gizwits.lease.cabinet2ota.dao.OtaPackageDao;
import com.gizwits.lease.cabinet2warning.dto.CabinetWarningDto;
import com.gizwits.lease.cabinet2warning.service.Cabinet2WarningService;
import com.gizwits.lease.company.service.CompanyUserService;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.constant.DeviceWorkStatus;
import com.gizwits.lease.device.cabinet2.Cabinet2DoorCaptureShot;
import com.gizwits.lease.device.cabinet2.CabinetDoorConfig;
import com.gizwits.lease.device.cabinet2.CabinetExistDto;
import com.gizwits.lease.device.cabinet2.CabinetInfo;
import com.gizwits.lease.device.cabinet2.CabinetInfoConfig;
import com.gizwits.lease.device.cabinet2.CabinetSimCardInfoDto;
import com.gizwits.lease.device.cabinet2.CabinetSyncDto;
import com.gizwits.lease.device.cabinet2.FullCabinetData;
import com.gizwits.lease.device.cabinet2.FullCabinetDoorData;
import com.gizwits.lease.device.cabinet2.HeartData;
import com.gizwits.lease.device.cabinet2.OrderCtrlData;
import com.gizwits.lease.device.cabinet2.OrderCtrlResultData;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageProtocolDto;
import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageUpgradeNoticeDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaPackage;
import com.gizwits.lease.device.cabinet2.ota.service.OtaPackageService;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleService;
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.CabinetOffLineEvent;
import com.gizwits.lease.device.cabinet2.protocol.FromCabinetEvent;
import com.gizwits.lease.device.cabinet2.protocol.OtaPackageUpgreadEvent;
import com.gizwits.lease.device.cabinet2.protocol.SendCabinetEvent;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtCabinetDoor;
import com.gizwits.lease.device.entity.OperationRecord;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IOperationRecordService;
import com.gizwits.lease.enums.BoliweiCtrlStateType;
import com.gizwits.lease.enums.CabinetStatus;
import com.gizwits.lease.enums.DeviceCabinetDoorEnableStatus;
import com.gizwits.lease.enums.OperationRecordType;
import com.gizwits.lease.enums.OrderAbnormalReason;
import com.gizwits.lease.netty.ConnectionPoolUtils;
import com.gizwits.lease.netty.ServerChannelHandlerAdapter;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.pinkey.service.CabinetPinKeyService;
import com.gizwits.lease.qshd.wx.service.SendWxMsgService;
import com.gizwits.lease.redis.RedisService;
import com.gizwits.lease.util.BoliweiUtil;
import com.gizwits.lease.util.CommandParam;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.google.gson.Gson;
import com.qshd.util.kafka.QshdKafkaProducer;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
public class CabinetEventListener {

    private static final Logger logger = LoggerFactory.getLogger(CabinetEventListener.class);

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private PushToDingDingService pushToDingDingService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Autowired
    private OtaPackageService otaPackageService;

    @Autowired
    private OtaRuleService otaRuleService;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private Cabinet2LogService cabinet2LogService;

    @Autowired
    private DeviceExtCabinetDoorService deviceExtCabinetDoorService;

    @Autowired
    private IOperationRecordService operationRecordService;

    @Autowired
    private Cabinet2WarningService cabinet2WarningService;

    @Autowired
    private CabinetPinKeyService cabinetPinKeyService;

    @Autowired
    private CabinetPasswordService cabinetPasswordService;

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private SendWxMsgService sendWxMsgService;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    @Qualifier("cabinetHeartProducer")
    private QshdKafkaProducer cabinetHeartProducer;

    @Autowired
    private OtaPackageDao otaPackageDao;

//    Timer timer = new Timer();
//
//    TimerTask cabinetUpdateTimerTask = new TimerTask() {
//        @Override
//        public void run() {
//
//            List<OtaRule> otaRuleList = otaRuleService.getOtaRuleListForStatusRuning();
//            if (Objects.nonNull(otaRuleList)) {
//                if (otaRuleList.size() > 0) {
//                    OtaRule otaRuleForType = otaRuleList.get(0);
//                    OtaPackage otaPackage = otaPackageService.getOtaPackageById(otaRuleForType.getOtaPackageId());
//                    if (Objects.isNull(otaPackage)) {
//                        LeaseException.throwSystemException(LeaseExceEnums.OTAPACKAGE_DONT_EXISTS);
//                    }
//
//                    Integer otaPackageType = otaPackage.getType();
//                    Integer otaVersion = Integer.valueOf(otaPackage.getVersion());
//                    if (OtaRuleType.PART_CABINET.getType().equals(otaRuleForType.getType())) {
//                        for (int i = 0; i < otaRuleList.size(); i++) {
//                            OtaRule otaRule = otaRuleList.get(i);
//                            Integer forceType = otaRule.getForceType();
//                            boolean flag = false;
//                            // 判断是否满足满足强制/不强制升级条件
//                            if (OtaForceType.FORCE.getType().equals(forceType)) {
//                                flag = true;
//                            } else {  //  比对版本，高版本升级
//
//                                Device device = deviceService.selectOne(new EntityWrapper<Device>().eq("mac", otaRule.getCabinetMac()));
//                                if (OtapackageType.CABINET_APK.getType().equals(otaPackageType)) { // 柜子apk
//                                    int androidDevCodeVer = 0;
//                                    if (Objects.nonNull(device.getVersion())) {
//                                        androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
//                                    }
//                                    if (otaVersion > androidDevCodeVer) {
//                                        flag = true;
//                                    }
//                                } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
//                                    List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
//                                            eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
//                                    if (Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0) {
//                                        for (DeviceExtCabinetDoor decd : deviceExtCabinetDoors) {
//                                            Integer ver = decd.getVer();
//                                            if (Objects.isNull(ver) || otaVersion > ver) {
//                                                flag = true;
//                                                break;
//                                            }
//                                        }
//                                    }
//
//                                } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
//                                    Integer fireDeviceVer = device.getFireDeviceVer();
//                                    if (Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer) {
//                                        flag = true;
//                                    }
//
//                                } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
//                                    Integer pumpDeviceVersion = device.getPumpDeviceVersion();
//                                    if (Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion) {
//                                        flag = true;
//                                    }
//
//                                } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件不管强制，不强制，都升级（强哥）
//                                    flag = true;
//                                }
//                            }
//
//                            if (flag) {
//                                ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(otaRule.getCabinetMac());
//                                if (Objects.isNull(ctx)) {
//                                    continue;
//                                }
//                                CabinetAndrProtocol cabinetAndrProtocol = buildOtaPackageUpgreadNotice(otaRule.getCabinetMac(), otaPackage, otaRule.getSno());
//                                sendMessageToClient(ctx, cabinetAndrProtocol);
//                            }
//
//                        }
//                    } else if (OtaRuleType.CITY_CABINET.getType().equals(otaRuleForType.getType())) {
//                        for (int i = 0; i < otaRuleList.size(); i++) {
//                            Integer forceType = otaRuleList.get(i).getForceType();
//                            List<Device> cabinetDevcieList = deviceService.getAndroidCabinetDeviceByCity(otaRuleList.get(i).getCity());
//                            for (int j = 0; j < cabinetDevcieList.size(); j++) {
//                                boolean flag = false;
//                                // 判断是否满足满足强制/不强制升级条件
//                                Device device = cabinetDevcieList.get(j);
//                                if (OtaForceType.FORCE.getType().equals(forceType)) {
//                                    flag = true;
//                                } else {  //  比对版本，高版本升级
//
//                                    if (OtapackageType.CABINET_APK.getType().equals(otaPackageType)) { // 柜子apk
//                                        int androidDevCodeVer = 0;
//                                        if (Objects.nonNull(device.getVersion())) {
//                                            androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
//                                        }
//                                        if (otaVersion > androidDevCodeVer) {
//                                            flag = true;
//                                        }
//                                    } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
//                                        List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
//                                                eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
//                                        if (Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0) {
//                                            for (DeviceExtCabinetDoor decd : deviceExtCabinetDoors) {
//                                                Integer ver = decd.getVer();
//                                                if (Objects.isNull(ver) || otaVersion > ver) {
//                                                    flag = true;
//                                                    break;
//                                                }
//                                            }
//                                        }
//
//                                    } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
//                                        Integer fireDeviceVer = device.getFireDeviceVer();
//                                        if (Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer) {
//                                            flag = true;
//                                        }
//
//                                    } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
//                                        Integer pumpDeviceVersion = device.getPumpDeviceVersion();
//                                        if (Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion) {
//                                            flag = true;
//                                        }
//
//                                    } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件不管强制，不强制，都升级（强哥）
//                                        flag = true;
//                                    }
//                                }
//
//                                if (flag) {
//                                    ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(cabinetDevcieList.get(j).getMac());
//                                    if (Objects.isNull(ctx)) {
//                                        continue;
//                                    }
//                                    CabinetAndrProtocol cabinetAndrProtocol = buildOtaPackageUpgreadNotice(cabinetDevcieList.get(j).getMac(), otaPackage, otaRuleForType.getSno());
//                                    sendMessageToClient(ctx, cabinetAndrProtocol);
//                                }
//
//                            }
//                        }
//
//                    } else if (OtaRuleType.ALL_CABINET_.getType().equals(otaRuleForType.getType())) {
//                        List<Device> cabinetDevcieList = deviceService.getAllAndroidCabinetDevice();
//                        Integer forceType = otaRuleForType.getForceType();
//                        cabinetDevcieList.forEach(device -> {
//                            boolean flag = false;
//                            // 判断是否满足满足强制/不强制升级条件
//                            if (OtaForceType.FORCE.getType().equals(forceType)) {
//                                flag = true;
//                            } else {  //  比对版本，高版本升级
//
//                                if (OtapackageType.CABINET_APK.getType().equals(otaPackageType)) { // 柜子apk
//                                    int androidDevCodeVer = 0;
//                                    if (Objects.nonNull(device.getVersion())) {
//                                        androidDevCodeVer = CabinetVersionUtils.getAndroidDevCodeVer(device.getVersion());
//                                    }
//                                    if (otaVersion > androidDevCodeVer) {
//                                        flag = true;
//                                    }
//                                } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackageType)) {
//                                    List<DeviceExtCabinetDoor> deviceExtCabinetDoors = deviceExtCabinetDoorService.selectList(new EntityWrapper<DeviceExtCabinetDoor>().
//                                            eq("mac", device.getMac()).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode()));
//                                    if (Objects.nonNull(deviceExtCabinetDoors) && deviceExtCabinetDoors.size() > 0) {
//                                        for (DeviceExtCabinetDoor decd : deviceExtCabinetDoors) {
//                                            Integer ver = decd.getVer();
//                                            if (Objects.isNull(ver) || otaVersion > ver) {
//                                                flag = true;
//                                                break;
//                                            }
//                                        }
//                                    }
//
//                                } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackageType)) {
//                                    Integer fireDeviceVer = device.getFireDeviceVer();
//                                    if (Objects.isNull(fireDeviceVer) || otaVersion > fireDeviceVer) {
//                                        flag = true;
//                                    }
//
//                                } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackageType)) {
//                                    Integer pumpDeviceVersion = device.getPumpDeviceVersion();
//                                    if (Objects.isNull(pumpDeviceVersion) || otaVersion > pumpDeviceVersion) {
//                                        flag = true;
//                                    }
//
//                                } else if (OtapackageType.CABINET_FIRMWARE.getType().equals(otaPackageType)) {  // 系统固件不管强制，不强制，都升级（强哥）
//                                    flag = true;
//                                }
//                            }
//
//                            if (flag) {
//                                ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(device.getMac());
//                                if (Objects.nonNull(ctx)) {
//                                    CabinetAndrProtocol cabinetAndrProtocol = buildOtaPackageUpgreadNotice(device.getMac(), otaPackage, otaRuleForType.getSno());
//                                    sendMessageToClient(ctx, cabinetAndrProtocol);
//                                }
//                            }
//
//                        });
//                    }
//
//                    for (int i = 0; i < otaRuleList.size(); i++) {
//                        otaRuleList.get(i).setStatus(OtaRuleStatus.DONE.getType());
//                    }
//                    otaRuleService.updateBatchById(otaRuleList);
//                }
//            }
//            cabinetUpdateTimerTask.cancel();
//        }
//    };

    @EventListener
    public void sendCabinetEventMessageDispatch(SendCabinetEvent sendCabinetEvent) {

        logger.info("发送到柜子的消息:" + JSONObject.toJSONString(sendCabinetEvent.getCabinetAndrProtocol()));
        try {
            CabinetAndrProtocol cabinetAndrProtocol = sendCabinetEvent.getCabinetAndrProtocol();
            String cabinetMac = cabinetAndrProtocol.getMac();
            ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(cabinetMac);
            if (Objects.isNull(ctx)) {
                logger.error("发送到柜子消息，获取管道为null");
                return;
            }

            Device cabinetDevice = deviceService.getDeviceByMac(cabinetMac);
            if (Objects.isNull(cabinetDevice)) {
                logger.error("找不到设备mac:" + cabinetMac);
                return;
            }

            CabinetAndrProtocolType cabinetAndrProtocolType = CabinetAndrProtocolType.get(cabinetAndrProtocol.getType());
            if (Objects.isNull(cabinetAndrProtocolType)) {
                logger.error("下发到柜子{}数据未知的数据类型！！！", cabinetAndrProtocol.getMac());
                return;
            }

            switch (cabinetAndrProtocolType) {
                case REQUEST_QR_CODE:
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {// backend 修改柜子站点名称的时候推送柜子名称给柜子
                        CabinetInfo cabinetInfo = new CabinetInfo();
                        cabinetInfo.setQr_code_info(cabinetDevice.getContentUrl());
                        cabinetInfo.setName(cabinetDevice.getName());

                        cabinetAndrProtocol.setData(JSON.toJSONString(cabinetInfo));
                        cabinetAndrProtocol.setTs(System.currentTimeMillis());

                        logger.info("柜子二维码指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case SEND_BORROW://订单操作下发借指令
                    logger.info("=====【借】指令下发===" + cabinetAndrProtocol.getData().toString());
                    String defaultSendTimeOutTimeStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSendTimeOutTime();
                    Integer defaultSendTimeOutTime = Integer.valueOf(defaultSendTimeOutTimeStr);

                    String dataBorrowStr = cabinetAndrProtocol.getData().toString().trim();
                    OrderCtrlData orderCtrlDataBorrow = JSONObject.parseObject(dataBorrowStr, OrderCtrlData.class);
                    orderCtrlDataBorrow.setTime_out_config(defaultSendTimeOutTime);

                    cabinetAndrProtocol.setData(JSON.toJSONString(orderCtrlDataBorrow));
                    cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());
                    sendMessageToClient(ctx, cabinetAndrProtocol);

                    break;
                case SEND_RETURN:   //订单操作下发还指令
                    logger.info("=====【还】指令下发===" + cabinetAndrProtocol.getData().toString());
                    String defaultSendTimeOutTimeStrReturn = SysConfigUtils.get(CommonSystemConfig.class).getDefaultSendTimeOutTime();
                    Integer defaultSendTimeOutTimeReturn = Integer.valueOf(defaultSendTimeOutTimeStrReturn);

                    String dataReturnStr = cabinetAndrProtocol.getData().toString().trim();
                    OrderCtrlData orderCtrlDataReturn = JSONObject.parseObject(dataReturnStr, OrderCtrlData.class);
                    orderCtrlDataReturn.setTime_out_config(defaultSendTimeOutTimeReturn);

                    String orderNo = orderCtrlDataReturn.getOrder_no();
                    if (orderNo.length() > 19) {//临时解决订单被固定截取掉后3位bug
                        orderNo = BoliweiUtil.parseCtrlNumber(orderNo);
                    }

                    redisService.setOrderFlow(orderNo);

                    cabinetAndrProtocol.setData(JSON.toJSONString(orderCtrlDataReturn));
                    cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.WX_APP.getType());
                    sendMessageToClient(ctx, cabinetAndrProtocol);

                    break;
                case REPORT_ALL_STATUS: //整柜状态查询
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        cabinetAndrProtocol.setTs(System.currentTimeMillis());
                        logger.info("柜子整柜查询指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case SEND_DOOR_DISABLE_ENABLE://设置禁用或者启用仓门
//                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom()) || CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType().equals(cabinetAndrProtocol.getFrom())) {
                    cabinetAndrProtocol.setTs(System.currentTimeMillis());
                    logger.info("柜子禁用启用仓门指令下发:{}", cabinetAndrProtocol.toString());
                    sendMessageToClient(ctx, cabinetAndrProtocol);
//                    }

                    break;
                case SEND_DEVICE_REBOOT://重启柜子
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        logger.info("柜子重启指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case SEND_DOOR_OPEN://开仓门
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        cabinetAndrProtocol.setTs(System.currentTimeMillis());
                        logger.info("柜子开空仓指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case PUSH_OTA://OTA 升级

                    break;
                case CABINET_SIMCARD_ICCID://查询流量卡的iccid 信息
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        logger.info("柜子查询iccid指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case SEND_CABINET_SYNC:
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        cabinetAndrProtocol.setTs(System.currentTimeMillis());
                        logger.info("柜子同步utc和pin 码指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case CABINET_EXIST_BACKEND:
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        logger.info("柜子是否导入业务后台指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case MANAGER_OPEN_DOOR:
                    if (CabinetAndrProtocolFrom.OPERATION_ASSISTANT.getType().equals(cabinetAndrProtocol.getFrom())) {
                        logger.info("运营助手指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case OUT_BATTERY_THRESHOLD:
                    if (CabinetAndrProtocolFrom.BACKEND_JS.getType().equals(cabinetAndrProtocol.getFrom())) {
                        logger.info("出电池电量阀值指令下发:{}", cabinetAndrProtocol.toString());
                        sendMessageToClient(ctx, cabinetAndrProtocol);
                    }

                    break;
                case CABINET_HOTSPOT_CTL:
                    logger.info("=====【热点控制】指令下发===" + cabinetAndrProtocol.getData().toString());
                    cabinetAndrProtocol.setTs(System.currentTimeMillis());
                    cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                    sendMessageToClient(ctx, cabinetAndrProtocol);

                    break;
            }
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        } finally {
            ReferenceCountUtil.release(sendCabinetEvent);
        }
    }

    @EventListener
    public void CabinetEventMessageDispatch(FromCabinetEvent fromCabinetEvent) {

        try {
            CabinetAndrProtocol fromCabinetReportMsg = fromCabinetEvent.getCabinetAndrProtocol();
            String cabinetMac = fromCabinetReportMsg.getMac();
            Integer fromRouter = fromCabinetEvent.getRouter();
            ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(cabinetMac);
            if (FromCabinetEventRouter.NETTY.getType().equals(fromRouter) && Objects.isNull(ctx)) {
                logger.error("ctx is null|message from netty");
                return;
            }

            if (!CabinetAndrProtocolFrom.CABINET.getType().equals(fromCabinetReportMsg.getFrom())) {
                logger.error("柜子设备上报存在问题！！！---from 来源未标记为柜子-----:" + cabinetMac);
                return;
            }

            Device cabinetDevice = deviceService.getDeviceByMac(cabinetMac);
            if (Objects.isNull(cabinetDevice)) {
                CabinetExistDto cabinetExistDto = new CabinetExistDto();
                cabinetExistDto.setExist_backend(false);
                cabinetExistDto.setShow_in_client(false);
                fromCabinetReportMsg.setData(JSON.toJSONString(cabinetExistDto));
                fromCabinetReportMsg.setTs(System.currentTimeMillis());
                fromCabinetReportMsg.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                fromCabinetReportMsg.setType(CabinetAndrProtocolType.CABINET_EXIST_BACKEND.getType());

                sendMessageToClient(ctx, fromCabinetReportMsg);
                logger.error("找不到设备mac:{},服务器主动断开连接", cabinetMac);

                if (Objects.nonNull(ctx)) {
                    releaseChannelHandlerByNotFindDevice(ctx, "not find dev mac cabinetMac");
                    ServerChannelHandlerAdapter.deviceIdleMap.remove(ctx);
                    ctx.close();
                }

                return;
            }

            CabinetAndrProtocolType cabinetAndrProtocolType = CabinetAndrProtocolType.get(fromCabinetReportMsg.getType());
            if (Objects.isNull(cabinetAndrProtocolType)) {
                logger.error("柜子{}上报了未知的数据类型type:{}！！！", fromCabinetReportMsg.getMac(), fromCabinetReportMsg.getType());
                return;
            }

            switch (cabinetAndrProtocolType) {
                case HEART_BEAT:
                    if (cabinetDevice.getOnlineStatus().equals(DeviceOnlineStatus.OFFLINE.getCode())) {
                        Date now = new Date();
                        Device forUpdate = new Device();
                        forUpdate.setSno(cabinetDevice.getSno());
                        forUpdate.setOnlineStatus(DeviceOnlineStatus.ONLINE.getCode());
                        forUpdate.setLastOnlineTime(now);
                        forUpdate.setUtime(now);
                        deviceService.updateById(forUpdate);

                        CabinetAndrProtocol hearBeat = new CabinetAndrProtocol();
                        hearBeat.setMac(cabinetMac);
                        hearBeat.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                        hearBeat.setData("");
                        hearBeat.setType(CabinetAndrProtocolType.HEART_BEAT.getType());
                        hearBeat.setTs(System.currentTimeMillis());
                        sendMessageToClient(ctx, hearBeat);

                        onLineCheckCabinetVersionForUpdate(cabinetDevice);

                        CabinetOffLineEvent cabinetOffLineEvent = new CabinetOffLineEvent(cabinetMac);
                        cabinetOffLineEvent.setOffLineDesc("on line");
                        cabinetOffLineEvent.setOnLine(true);
                        applicationEventPublisher.publishEvent(cabinetOffLineEvent);
                    }

                    handleHeartBeat(cabinetDevice, fromCabinetReportMsg);

                    break;
                case REQUEST_QR_CODE:
                    CabinetAndrProtocol cabinetAndrProtocolToCabinet = new CabinetAndrProtocol();
                    CabinetInfo cabinetInfo = new CabinetInfo();
                    cabinetInfo.setQr_code_info(cabinetDevice.getContentUrl());
                    cabinetInfo.setName(cabinetDevice.getName());
                    cabinetAndrProtocolToCabinet.setData(JSON.toJSONString(cabinetInfo));
                    cabinetAndrProtocolToCabinet.setTs(System.currentTimeMillis());
                    cabinetAndrProtocolToCabinet.setType(CabinetAndrProtocolType.REQUEST_QR_CODE.getType());
                    cabinetAndrProtocolToCabinet.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                    cabinetAndrProtocolToCabinet.setMac(cabinetMac);

                    sendMessageToClient(ctx, cabinetAndrProtocolToCabinet);

//                    CabinetSimCardInfoDto cabinetSimCardInfoDto = JSON.parseObject(fromCabinetReportMsg.getData(), CabinetSimCardInfoDto.class);
//                    String simIccid = "";
//                    if (Objects.nonNull(cabinetSimCardInfoDto)) {
//                        simIccid = cabinetSimCardInfoDto.getIccid();
//                    } else {
//                        simIccid = "--";
//                        logger.error("柜子{}读取不到iccid", cabinetMac);
//                    }
//
//                    if (Objects.nonNull(simIccid) && !simIccid.equals(cabinetDevice.getSimIccid())) {
//                        cabinetDevice.setSimIccid(simIccid);
//                        deviceService.updateById(cabinetDevice);
//                    }

                    break;
                case REPORT_ALL_STATUS:
                    reportCabinetAllStatus(cabinetDevice, fromCabinetReportMsg);

                    break;
                case SEND_BORROW:
                    String tsStrBorrow = String.valueOf(fromCabinetReportMsg.getTs());
                    String typeStrBorrow = String.valueOf(fromCabinetReportMsg.getType());
                    redisService.cacheCommandAck(fromCabinetReportMsg.getMac(), tsStrBorrow, typeStrBorrow, "" + fromCabinetReportMsg.isAck());

                    break;
                case REPORT_BORROW:
                    reportOrderProgress(fromCabinetReportMsg, false);
                    handleOrderReport(true, cabinetDevice, fromCabinetReportMsg);

                    break;
                case SEND_RETURN:
                    String tsStrReturn = String.valueOf(fromCabinetReportMsg.getTs());
                    String typeStrReturn = String.valueOf(fromCabinetReportMsg.getType());
                    redisService.cacheCommandAck(fromCabinetReportMsg.getMac(), tsStrReturn, typeStrReturn, "" + fromCabinetReportMsg.isAck());

                    break;
                case REPORT_RETURN:
                    reportOrderProgress(fromCabinetReportMsg, false);
                    handleOrderReport(false, cabinetDevice, fromCabinetReportMsg);

                    break;
                case REPORT_ORDER_PROGRESS:
                    reportOrderProgress(fromCabinetReportMsg, true);

                    break;
                case SEND_DOOR_DISABLE_ENABLE:
                    String data = fromCabinetReportMsg.getData();
                    if (StringKit.isNotEmpty(data)) {
                        CabinetDoorConfig cabinetDoorConfig = JSONObject.parseObject(data, CabinetDoorConfig.class);
                        dispatchCabinetDoorEnableEvent(cabinetDevice, cabinetDoorConfig);
                    }

                    break;
                case SEND_DOOR_OPEN:

                    break;
                case SEND_DEVICE_REBOOT:
                    String ts_reboot_cmd_str = String.valueOf(fromCabinetReportMsg.getTs());
                    String type_reboot_cmd_str = String.valueOf(fromCabinetReportMsg.getType());
                    redisService.cacheCommandAck(fromCabinetReportMsg.getMac(), ts_reboot_cmd_str, type_reboot_cmd_str, "" + fromCabinetReportMsg.isAck());

                    break;
                case SEND_CABINET_SYNC:
                    CabinetSyncDto cabinetSyncDto = new CabinetSyncDto();
                    int remainderPinkey = cabinetPinKeyService.getRemainderPinKey(cabinetDevice.getMac());
                    String defaultLowPinKeyCountStr = SysConfigUtils.get(CommonSystemConfig.class).getDefaultLowPinKeyCount();
                    String enableAckStrategy = SysConfigUtils.get(CommonSystemConfig.class).getEnableAckStrategy();
                    Integer lowPinKeyCount = Integer.valueOf(defaultLowPinKeyCountStr);

                    if (remainderPinkey < lowPinKeyCount) {
                        cabinetSyncDto.setSyncPin(true);
                    } else {
                        cabinetSyncDto.setSyncPin(false);
                    }
                    int remainderPasswordCountkey = cabinetPasswordService.getRemainderPasswordCount(cabinetMac);
                    String newLoginPasswordCountStr = SysConfigUtils.get(CommonSystemConfig.class).getUnusedCabientLoginPasswordCount();

                    if (remainderPasswordCountkey < Integer.valueOf(newLoginPasswordCountStr)) {
                        cabinetSyncDto.setSyncCabinetPassword(true);
                    } else {
                        cabinetSyncDto.setSyncCabinetPassword(false);
                    }
                    if ("true".equals(enableAckStrategy)) {
                        cabinetSyncDto.setAck_enable(true);
                    } else {
                        cabinetSyncDto.setAck_enable(false);
                    }
                    fromCabinetReportMsg.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                    fromCabinetReportMsg.setData(new Gson().toJson(cabinetSyncDto));
                    fromCabinetReportMsg.setTs(System.currentTimeMillis());

                    sendMessageToClient(ctx, fromCabinetReportMsg);
                    logger.info("柜子{}结束同步时间戳,同步pin码:{}，同步柜子密码:{}", cabinetDevice.getMac(), cabinetSyncDto.isSyncPin(), cabinetSyncDto.isSyncCabinetPassword());

                    break;

                case REPORT_ORDER_QRCODE:
                    orderBaseService.qrCodeOrderReport(cabinetDevice, fromCabinetReportMsg);

                    break;
                case REPORT_DOOR_VER:
                    deviceExtCabinetDoorService.reportCabinetDoorVer(cabinetDevice, fromCabinetReportMsg);

                    break;
                case CABINET_SIMCARD_ICCID:
                    JSONObject jsonObjectForSimInfo = (JSONObject) JSONObject.parse(fromCabinetReportMsg.getData());
                    CabinetSimCardInfoDto simCardInfoDto = JSONObject.toJavaObject(jsonObjectForSimInfo, CabinetSimCardInfoDto.class);
                    String simIccidStr = simCardInfoDto.getIccid();
                    if (StringUtils.isNotEmpty(simIccidStr)) {
                        if (!simIccidStr.equals(cabinetDevice.getSimIccid())) {
                            cabinetDevice.setSimIccid(simIccidStr);
                            deviceService.updateById(cabinetDevice);
                        }
                    }

                    break;
                case SYNC_CABINET_DOOR_DISABLELIST:
                    List<DeviceExtCabinetDoor> deviceExtCabinetDoorList = deviceExtCabinetDoorService.getDeviceExtCabinetDoorList(cabinetMac);
                    List<CabinetDoorConfig> doorConfigs = new ArrayList<>();
                    for (DeviceExtCabinetDoor deviceExtCabinetDoor : deviceExtCabinetDoorList) {
                        CabinetDoorConfig doorConfigconfig = new CabinetDoorConfig();
                        doorConfigconfig.setDoor_no(deviceExtCabinetDoor.getSerial());
                        if (DeviceCabinetDoorEnableStatus.DISABLE.getCode().equals(deviceExtCabinetDoor.getDoorEnable())) {
                            doorConfigconfig.setForbidden_door(false);
                        }
                        doorConfigs.add(doorConfigconfig);
                    }
                    fromCabinetReportMsg.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
                    fromCabinetReportMsg.setTs(System.currentTimeMillis());
                    fromCabinetReportMsg.setData(JSON.toJSONString(doorConfigs));

                    sendMessageToClient(ctx, fromCabinetReportMsg);
                    break;
                case CABINET_WARNING:
                    CabinetWarningDto cabinetWarningDto = JSONObject.parseObject(fromCabinetReportMsg.getData(), CabinetWarningDto.class);
                    cabinetWarningDto.setCabinet_mac(fromCabinetReportMsg.getMac());
                    cabinet2WarningService.saveCabinetWaningReport(cabinetWarningDto);

                    break;
                case CABINET_EXIST_BACKEND:
                    CabinetExistDto cabinetExistDto = new CabinetExistDto();
                    cabinetExistDto.setExist_backend(true);
                    cabinetExistDto.setShow_in_client(cabinetDevice.getShowInClient());
                    fromCabinetReportMsg.setData(new Gson().toJson(cabinetExistDto));
                    fromCabinetReportMsg.setTs(System.currentTimeMillis());
                    fromCabinetReportMsg.setFrom(CabinetAndrProtocolFrom.SERVER.getType());

                    sendMessageToClient(ctx, fromCabinetReportMsg);
                    break;
                case CABINET_REPORT_EXCEPTION:
                    SimpleDateFormat simpleFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String currentTime = simpleFormat.format(new Date());
                    String exceptionData = "站点:" + cabinetDevice.getName() + "\n"
                            + "时间:" + currentTime + "\n"
                            + "异常上报===>" + fromCabinetReportMsg.getData();
                    String targetUsers = SysConfigUtils.get(CommonSystemConfig.class).getNoticeCabinet2ReportExceptionUserList();
                    sendWxMsgService.sendWxNoticeByUser(targetUsers, exceptionData);

                    break;
                case MANAGER_OPEN_DOOR:  //运营助手操作，柜子上报ack 指令，操作结果通过http 接口上报
                    redisService.cacheCommandAck(fromCabinetReportMsg.getMac(), String.valueOf(fromCabinetReportMsg.getTs()), String.valueOf(fromCabinetReportMsg.getType()), "" + fromCabinetReportMsg.isAck());

                    break;

                case OUT_BATTERY_THRESHOLD:
                    CabinetInfoConfig cabinetInfoConfig = JSONObject.parseObject(fromCabinetReportMsg.getData().toString(), CabinetInfoConfig.class);
                    if (Objects.nonNull(cabinetInfoConfig)) {
                        if (cabinetInfoConfig.isOpt_result_ok()) {//柜子设置单元仓的值是否成功
                            if (cabinetInfoConfig.isIs_config_out_bar_value()) {
                                Integer out_bar_values = cabinetInfoConfig.getOut_battery_threshold();
                                if (!out_bar_values.equals(cabinetDevice.getBorrowBarValue())) {
                                    Device forUpdate = new Device();
                                    forUpdate.setSno(cabinetDevice.getSno());
                                    forUpdate.setBorrowBarValue(out_bar_values);
                                    boolean updateresult = deviceService.updateById(forUpdate);
                                    logger.info("柜子:{}更新出电池的阀值:{}结果:{}", cabinetDevice.getName(), out_bar_values, updateresult);
                                }
                            } else {//柜子设置登录密码
                                String cabinetLoginPassword = cabinetInfoConfig.getCabinet_login_password();
                                logger.info("柜子设置登录密码，返回并缓存：{}", JSONObject.toJSONString(cabinetLoginPassword));
                                if (Objects.nonNull(cabinetLoginPassword)) {
                                    //后台下发设置密码，Redis缓存密码
                                    redisService.cacheCabinetLoginPassword(cabinetDevice.getMac(), cabinetLoginPassword, 10l);
                                } else {
                                    logger.error("柜子设置登录密码，转换上报密码为空");
                                }

                            }
                        } else {
                            logger.error("柜子设置单元仓失败，{}", fromCabinetReportMsg.getData());
                        }
                    }

                    break;

                case CABINET_DOOR_CAPTURE_SHOT:
                    Cabinet2DoorCaptureShot cabinet2DoorCaptureShot = JSONObject.parseObject(fromCabinetReportMsg.getData(), Cabinet2DoorCaptureShot.class);
                    deviceExtCabinetDoorService.updateCabinet2DoorCaptureShot(cabinetDevice, cabinet2DoorCaptureShot);

                    break;

                case CABINET_PULL_OTA:

                    logger.info("---接收到柜子获取新版本请求---");
                    Map<String, String> params = new HashMap<>();
                    OtaPackage otaPackage = otaPackageDao.getLatestApp();
                    logger.info("otaPackage : {}", otaPackage);
                    if (Objects.nonNull(otaPackage)) {
                        params.put("url", otaPackage.getDownLoadUrl());
                        params.put("access_token", SysConfigUtils.get(CommonSystemConfig.class).getOtaPackageDownloadAccessToken());
                        params.put("ota_type", "0");
                        params.put("checksum", otaPackage.getCheckSum());
                        params.put("version", otaPackage.getVersion());
                    }

                    CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
                    cabinetAndrProtocol.setType(CabinetAndrProtocolType.CABINET_PULL_OTA.getType());
                    cabinetAndrProtocol.setTs(System.currentTimeMillis());
                    cabinetAndrProtocol.setFrom(1);
                    cabinetAndrProtocol.setMac(cabinetMac);
                    cabinetAndrProtocol.setData(JSON.toJSONString(params));

                    ctx.writeAndFlush(cabinetAndrProtocol);

                    applicationEventPublisher.publishEvent(new Cabinet2LogEvent(cabinetAndrProtocol));

                    break;

            }

        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        } finally {
            ReferenceCountUtil.release(fromCabinetEvent);
        }

    }

    @Async
    @EventListener
    public void cabinetOffLineEventListener(CabinetOffLineEvent cabinetOffLineEvent) {

        String cabinetMac = cabinetOffLineEvent.getCabinetMac();
        Device cabinetDevice = deviceService.getDeviceByMac(cabinetMac);
        if (cabinetDevice == null) {
            return;
        }
        Device forUpdate = new Device();
        forUpdate.setSno(cabinetDevice.getSno());
        Date nowDate = new Date();
        if (cabinetOffLineEvent.isOnLine()) {
            Cabinet2Log cabinet2Log = new Cabinet2Log();
            cabinet2Log.setType(Cabinet2LogType.ONLINE_LOG.getType());
            cabinet2Log.setCtime(nowDate);
            cabinet2Log.setFromType(Cabinet2LogFrom.FROM_CABINET.getFrom());
            cabinet2Log.setCabinetMac(cabinetMac);
            cabinet2Log.setCtx(cabinetOffLineEvent.getOffLineDesc() + "---> from : " + CommandParam.getHostIp());
            cabinet2LogService.insert(cabinet2Log);

            forUpdate.setOnlineStatus(DeviceOnlineStatus.ONLINE.getCode());
            forUpdate.setLastOnlineTime(nowDate);
            forUpdate.setUtime(nowDate);
            deviceService.updateById(forUpdate);
        } else {

            forUpdate.setOnlineStatus(DeviceOnlineStatus.OFFLINE.getCode());
            forUpdate.setOfflineTime(nowDate);
            forUpdate.setUtime(nowDate);
            deviceService.updateById(forUpdate);

            Cabinet2Log cabinet2Log = new Cabinet2Log();
            cabinet2Log.setType(Cabinet2LogType.OFFLINE_LOG.getType());
            cabinet2Log.setCtime(new Date());
            cabinet2Log.setFromType(Cabinet2LogFrom.FROM_CABINET.getFrom());
            cabinet2Log.setCabinetMac(cabinetMac);
            cabinet2Log.setCtx(cabinetOffLineEvent.getOffLineDesc() + "---> from : " + CommandParam.getHostIp());
            boolean result = cabinet2LogService.insert(cabinet2Log);
            if (result) {
                //只有激活的机器才推送钉钉预警消息
                Device device = deviceService.getDeviceByMac(cabinetDevice.getMac());
                //激活状态：1未激活 2激活 3 丢失
                if (device != null && device.getActivateStatus() == 2) {
//                    pushToDingDingService.pushDDWarningCabinetHighofflineFrequency(cabinetDevice);
                } else {
                    logger.info("###handleHeartBeat 柜子心跳上报-->  设备当前是未激活状态  不进行断电提醒  msc={}", cabinetDevice.getMac());
                }
            }

        }
    }

    @EventListener
    public void otaPackageUpgread(OtaPackageUpgreadEvent otaPackageUpgreadEvent) {

        CabinetAndrProtocol cabinetAndrProtocol = otaPackageUpgreadEvent.getCabinetAndrProtocol();
        OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto = JSON.parseObject(cabinetAndrProtocol.getData(), OtaPackageUpgradeNoticeDto.class);
        if (OtaPackageUpgradeNoticeDto.TYPE_CHECK_OTAPACKAGE.equals(otaPackageUpgradeNoticeDto.getOta_type())) {

            String cabinetMac = cabinetAndrProtocol.getMac();
            ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(cabinetMac);
            if (Objects.isNull(ctx)) {
                logger.error("ctx is null");
                return;
            }

            Device cabinetDevice = deviceService.getDeviceByMac(cabinetMac);
            if (Objects.isNull(cabinetDevice)) {
                logger.error("device is null");
                return;
            }

            OtaPackage otaPackage = otaPackageService.getOtaPackageById(otaPackageUpgradeNoticeDto.getOtaPackageId());
            if (Objects.isNull(otaPackage)) {
                logger.error("找不到升级包id:" + otaPackageUpgradeNoticeDto.getOtaPackageId());
                return;
            }

            sendMessageToClient(ctx, buildOtaPackageUpgreadNotice(cabinetMac, otaPackage, otaPackageUpgradeNoticeDto.getRuleSno()));
        }

    }

    private CabinetAndrProtocol buildOtaPackageUpgreadNotice(String cabinetMac, OtaPackage otaPackage, String ruleSno) {

        String downloadAccessToken = SysConfigUtils.get(CommonSystemConfig.class).getOtaPackageDownloadAccessToken();

        OtaPackageProtocolDto otaPackageProtocolDto = new OtaPackageProtocolDto();
        otaPackageProtocolDto.setUrl(otaPackage.getDownLoadUrl());
        otaPackageProtocolDto.setVersion(otaPackage.getVersion());
        otaPackageProtocolDto.setOta_type(otaPackage.getType());
        otaPackageProtocolDto.setChecksum(otaPackage.getCheckSum());
        otaPackageProtocolDto.setRule_sno(ruleSno);
        otaPackageProtocolDto.setAccess_token(downloadAccessToken);

        CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
        cabinetAndrProtocol.setFrom(CabinetAndrProtocolFrom.SERVER.getType());
        cabinetAndrProtocol.setTs(System.currentTimeMillis());
        cabinetAndrProtocol.setType(CabinetAndrProtocolType.PUSH_OTA.getType());
        cabinetAndrProtocol.setData(JSON.toJSONString(otaPackageProtocolDto));
        cabinetAndrProtocol.setMac(cabinetMac);

        return cabinetAndrProtocol;
    }

    /**
     * 当柜子再次上线的时候先检查是否有高于当前柜子且已经验证ok 的软件版本
     */
    private void onLineCheckCabinetVersionForUpdate(Device cabinetDevice) {

        OtaPackage otaPackage = otaPackageService.getLastOneVerifyOtaPackage();

        if (Objects.nonNull(otaPackage)) {
            Integer otaPackageVersion = -1;
            Integer cabinetCurrentVersion = -1;
            if (OtapackageType.CABINET_APK.getType().equals(otaPackage.getType())) {
                String otaPackageVersionStr = otaPackage.getVersion();
                otaPackageVersion = Integer.valueOf(otaPackageVersionStr);
                cabinetCurrentVersion = CabinetVersionUtils.getAndroidDevCodeVer(cabinetDevice.getVersion());

            } else if (OtapackageType.DOOR_FIRMWARE.getType().equals(otaPackage.getType())) {

            } else if (OtapackageType.FIRE_SYS_FIRMWARE.getType().equals(otaPackage.getType())) {
                otaPackageVersion = Integer.valueOf(otaPackage.getVersion());
                cabinetCurrentVersion = cabinetDevice.getFireDeviceVer();
            } else if (OtapackageType.CABINET_PUMP_FIRMWARE.getType().equals(otaPackage.getType())) {
                otaPackageVersion = Integer.valueOf(otaPackage.getVersion());
                cabinetCurrentVersion = cabinetDevice.getPumpDeviceVersion();
            }

            if (otaPackageVersion > cabinetCurrentVersion) {

                ChannelHandlerContext ctx = ConnectionPoolUtils.connectionCabinetPool.get(cabinetDevice.getMac());
                sendMessageToClient(ctx, buildOtaPackageUpgreadNotice(cabinetDevice.getMac(), otaPackage, null));
            }
        }
    }

    private void sendMessageToClient(ChannelHandlerContext ctx, CabinetAndrProtocol cabinetAndrProtocol) {

        Channel channel = ctx.channel();
        if (channel.isActive() && channel.isOpen() && channel.isWritable()) {
            logger.info("最后发送到柜子端数据：{}", cabinetAndrProtocol);
            channel.writeAndFlush(cabinetAndrProtocol);
            applicationEventPublisher.publishEvent(new Cabinet2LogEvent(cabinetAndrProtocol));
        } else {
            ConnectionPoolUtils.releaseChannelHandler(ctx, "连接失效|connection=" + channel.remoteAddress().toString() + "|mac=" + cabinetAndrProtocol.getMac(), false, redisService, applicationEventPublisher);
            ctx.close();
        }

    }

    /**
     * 柜子心跳上报
     */
    private void handleHeartBeat(Device cabinetDevice, CabinetAndrProtocol cabinetAndrProtocol) {

        String heartDataStr = cabinetAndrProtocol.getData().trim();
        HeartData heartData = JSONObject.parseObject(heartDataStr, HeartData.class);

        if (heartData.getStatus() == 0) {
            Map<String, Object> params = new HashMap<>();
            params.put("sno", cabinetDevice.getSno());
            params.put("mac", cabinetDevice.getMac());
            params.put("br_ele", "");//当前取电池电量阈值
            params.put("bat_sum", heartData.getBat_sum());//当前电池总数
            params.put("door_sum", heartData.getDoor_sum());//当前柜门总数
            params.put("borrow_avail", heartData.getBorrow_avail());//可借用数量
            params.put("remand_avail", heartData.getRemand_avail());//可还数量
            params.put("energy", heartData.getEnergy());//总电量

            try {
                Date now = new Date();
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
                SimpleDateFormat mmFormat = new SimpleDateFormat("mm");
                if ("00".equals(mmFormat.format(now)) || "20".equals(mmFormat.format(now)) || "40".equals(mmFormat.format(now))) {
                    if (!redisService.existCabinetHeart(cabinetDevice.getSno())) {
                        params.put("collectTime", dateFormat.format(now));
                        cabinetHeartProducer.send(JSON.toJSONString(params));
                        redisService.signCabinetHeart(cabinetDevice.getSno());
                    }
                }
            } catch (Exception e) {
                logger.error("HeartBeat解析异常|errorMsg={}", e.getMessage(), e);
            }
        }

        BoliweiHeartAParam boliweiHeartAParam = new BoliweiHeartAParam();
        boliweiHeartAParam.setBat_sum(heartData.getBat_sum());
        boliweiHeartAParam.setBorrow_avail(heartData.getBorrow_avail());
        boliweiHeartAParam.setDoor_sum(heartData.getDoor_sum());
        boliweiHeartAParam.setEnergy(new BigDecimal(heartData.getEnergy()));
        boliweiHeartAParam.setExchange_avail(heartData.getExchange_avail());
        boliweiHeartAParam.setRemand_avail(heartData.getRemand_avail());
        if (0 == heartData.getStatus()) {
            boliweiHeartAParam.setStatus("normal");
        } else if (1 == heartData.getStatus()) {
            boliweiHeartAParam.setStatus("err");
        } else if (2 == heartData.getStatus()) {
            boliweiHeartAParam.setStatus("disable");
        } else if (CabinetStatus.BUSY.getCode() == heartData.getStatus()) {
            boliweiHeartAParam.setStatus("busy");
        } else if (CabinetStatus.OUTAGE.getCode() == heartData.getStatus()) {
            boliweiHeartAParam.setStatus("outage");
        }

        if (heartData.getIf_ap_on()) {
            redisService.setCabinetHotspotStatus(cabinetAndrProtocol.getMac(), 1);
        } else {
            redisService.setCabinetHotspotStatus(cabinetAndrProtocol.getMac(), 0);
        }

        //0 未编码 1 编码  DoorCodingStatus.java
        redisService.cacheCabinet2DoorCodingStatus(cabinetDevice.getMac(), heartData.getDoor_coding_status());
        redisService.cacheCabinetRssi(cabinetDevice.getMac(), heartData.getRssi());
        redisService.cacheDeviceCurrentStatus(SpecialProduct.BOLIWEI_CABINET_PK, cabinetDevice.getMac(), JSONObject.parseObject(heartDataStr));
        DeviceWorkStatus deviceWorkStatus;
        CabinetStatus cabinetStatus = CabinetStatus.valueOf(boliweiHeartAParam.getStatus().toUpperCase());
        switch (cabinetStatus) {
            case ERR:
                deviceWorkStatus = DeviceWorkStatus.FAULT;
                break;
            case DISABLE:
                deviceWorkStatus = DeviceWorkStatus.STOP;
                break;
            case NORMAL:
                deviceWorkStatus = DeviceWorkStatus.FREE;
                break;
            case BUSY:
                deviceWorkStatus = DeviceWorkStatus.USING;
                break;
            case OUTAGE:
                deviceWorkStatus = DeviceWorkStatus.OUTAGE;
                break;
            default:
                deviceWorkStatus = DeviceWorkStatus.FREE;
                break;
        }

        if (!deviceWorkStatus.getCode().equals(cabinetDevice.getWorkStatus())
                || !heartData.getDoor_sum().equals(cabinetDevice.getDoors())) {

            logger.info("站点{}的信息产生了变化，状态从{}到{}，柜门数从{}到{}",
                    cabinetDevice.getMac(),
                    cabinetDevice.getWorkStatus(),
                    deviceWorkStatus.getCode(),
                    cabinetDevice.getDoors(),
                    heartData.getDoor_sum());

            Device deviceForUpdate = new Device();
            deviceForUpdate.setSno(cabinetDevice.getSno());
            deviceForUpdate.setWorkStatus(deviceWorkStatus.getCode());
            if (deviceWorkStatus == DeviceWorkStatus.FAULT || deviceWorkStatus == DeviceWorkStatus.OUTAGE) {
                deviceForUpdate.setFaultStatus(DeviceWorkStatus.FAULT.getCode());
            }
            deviceForUpdate.setDoors(heartData.getDoor_sum());
            deviceForUpdate.setUtime(new Date());
            deviceService.updateById(deviceForUpdate);

            //柜子电池数少于三的时候推送通知给运维人员补充电池数据
            pushToDingDingService.lowBatteryWarring(cabinetDevice, boliweiHeartAParam);
        }

        if (deviceWorkStatus.equals(DeviceWorkStatus.OUTAGE)) {
            //只有激活的机器才推送钉钉预警消息
            Device device = deviceService.getDeviceByMac(cabinetDevice.getMac());
            //激活状态：1未激活 2激活 3 丢失
            if (device != null && device.getActivateStatus() == 2) {
                if (!redisService.isExistCabinetOffWarning(cabinetDevice.getMac())) {
                    pushToDingDingService.pushDDWarningCabinetPowerFailure(cabinetDevice);
                    redisService.setCabinetOffWarning(cabinetDevice.getMac());
                }

            } else {
                logger.info("柜子心跳上报|设备当前是未激活状态,不进行断电提醒|mac={}", cabinetDevice.getMac());
            }
        }

    }

    /**
     * 订单结果上报，借订单结果和还订单结果上报
     *
     * @param isBorrow
     * @param cabinetDevice
     * @param cabinetAndrProtocol
     */
    private void handleOrderReport(boolean isBorrow, Device cabinetDevice, CabinetAndrProtocol cabinetAndrProtocol) throws IOException {

        OrderCtrlResultData orderCtrlResultData = JSONObject.parseObject(cabinetAndrProtocol.getData(), OrderCtrlResultData.class);
        if (isBorrow) {
            orderBaseService.borrowOrderReport(cabinetDevice, orderCtrlResultData);
        } else {
            orderBaseService.remandOrderReport(cabinetDevice, orderCtrlResultData);
            String ctrlNumber = orderCtrlResultData.getOrder_no();
            companyUserService.preDeleteUser(ctrlNumber);//归还成功后，预删除企业用户处理

        }
    }

    /**
     * 订单流程上报，主要缓存到redis 用于小程序弹框提示订单流程中的仓门状态
     *
     * @param cabinetAndrProtocol
     */
    private void reportOrderProgress(CabinetAndrProtocol cabinetAndrProtocol, boolean isProgress) {

        BoliweiCabinetProtocol boliweiCabinetProtocol = new BoliweiCabinetProtocol();
        BoliweiCtrlResponseParam boliweiCtrlResponseParam = new BoliweiCtrlResponseParam();
        OrderCtrlResultData orderCtrlResultData = JSONObject.parseObject(cabinetAndrProtocol.getData(), OrderCtrlResultData.class);
        if (Objects.isNull(orderCtrlResultData)) {
            logger.error("=========柜子上报为null========orderCtrlResultData=" + orderCtrlResultData);
            return;
        } else if (Objects.isNull(orderCtrlResultData.getOrder_result_type())) {
            logger.error("=========柜子上报为null============orderCtrlResultData=" + orderCtrlResultData.toString());
            orderCtrlResultData.setOrder_result_type(Integer.valueOf(BoliweiCtrlStateType.UNKNOWN.getType()));
        } else if (Objects.isNull(BoliweiCtrlStateType.getByType(orderCtrlResultData.getOrder_result_type() + ""))) {
            logger.error("========柜子未按照约定协议进行上报上报==========orderCtrlResultData=" + orderCtrlResultData.toString());
            orderCtrlResultData.setOrder_result_type(Integer.valueOf(BoliweiCtrlStateType.UNKNOWN.getType()));
        }

        boliweiCtrlResponseParam.setType(String.valueOf(orderCtrlResultData.getOrder_result_type()));
        boliweiCtrlResponseParam.setIndex(orderCtrlResultData.getDoor_no());
        boliweiCtrlResponseParam.setSn(orderCtrlResultData.getSn());
        boliweiCtrlResponseParam.setBatSoc(String.valueOf(orderCtrlResultData.getBatSoc()));
        if (isProgress) {
            boliweiCtrlResponseParam.setResult("process");
            if (orderCtrlResultData.getOrder_result_type().equals(OrderAbnormalReason.SUCCESS_BORROW) ||
                    orderCtrlResultData.getOrder_result_type().equals(OrderAbnormalReason.ERROR_BORROW_NOT_CLOSE_DOOR) ||
                    orderCtrlResultData.getOrder_result_type().equals(OrderAbnormalReason.SUCCESS_REMAND)
            ) {
                boliweiCtrlResponseParam.setResult("end");
            }
        } else {
            boliweiCtrlResponseParam.setResult("end");
        }

        String param = JSONObject.toJSON(boliweiCtrlResponseParam).toString();
        boliweiCabinetProtocol.setOp(BoliweiCabinetProtocol.OP_CTRL_RROCESS_A);
        boliweiCabinetProtocol.setParam(param);
        boliweiCabinetProtocol.setCtrl_number(orderCtrlResultData.getOrder_no());
        boliweiCtrlService.cacheCtrlStateForNewOrder(boliweiCabinetProtocol);

    }

    /**
     * 运营管理后台整柜查询，柜子上报之后缓存整柜状态信息到redis
     */
    private void reportCabinetAllStatus(Device cabinetDevie, CabinetAndrProtocol cabinetAndrProtocol) {

        JSONObject paramJson = (JSONObject) JSONObject.parse(cabinetAndrProtocol.getData());
        FullCabinetData fullCabinetData = JSONObject.toJavaObject(paramJson, FullCabinetData.class);

        BoliweiStateRParam boliweiStateRParam = new BoliweiStateRParam();
        boliweiStateRParam.setBorrow_avail(fullCabinetData.getBorrow_avail());
        boliweiStateRParam.setRepay_avail(fullCabinetData.getRemand_avail());
        boliweiStateRParam.setEnergy(new BigDecimal(fullCabinetData.getEnergy()));
        String cabinetStatusStr = "";
        switch (fullCabinetData.getStatus()) {
            case 0:
                cabinetStatusStr = "normal";
                break;
            case 1:
                cabinetStatusStr = "err";
                break;
            case 2:
                cabinetStatusStr = "disable";
                break;
        }
        boliweiStateRParam.setStatus(cabinetStatusStr);
        List<BoliweiStateRParam.Door> doors = new ArrayList<>();

        List<FullCabinetDoorData> doorList = fullCabinetData.getDoors();
        List<Integer> checkDoorNoList = new ArrayList<>();
        for (int i = 0; i < doorList.size(); i++) {
            FullCabinetDoorData cabinetDoorData = doorList.get(i);
            BoliweiStateRParam.Door door = new BoliweiStateRParam.Door();
            door.setSn(cabinetDoorData.getSn());
            door.setBanstat(cabinetDoorData.getBanstat());//禁用状态 0 = 启用 1 = 禁用
            redisService.cacheFaultDoorOpConfigRCommand(cabinetDevie.getMac(), cabinetDoorData.getDoor_no(), cabinetDoorData.getBanstat());
            door.setIndex(cabinetDoorData.getDoor_no());
            door.setEnergy_left(new BigDecimal(cabinetDoorData.getEnergy_left()));
            if (0 == cabinetDoorData.getStatus()) {
                door.setStatus("normal");
            } else if (1 == cabinetDoorData.getStatus()) {
                door.setStatus("err");
            } else if (2 == cabinetDoorData.getStatus()) {
                door.setStatus("disable");
            }
            //电池锁
            door.setBattery_lock(cabinetDoorData.getIf_battery_lock() ? 0 : 1);
            //仓门锁
            door.setDoor_lock(cabinetDoorData.getIf_door_lock() ? 0 : 1);
            //行程开关
            door.setStroke_lock(cabinetDoorData.getIf_switch_close() ? 0 : 1);
            door.setIf_active(cabinetDoorData.getIf_active());
            door.setIf_switch_close(cabinetDoorData.getIf_switch_close());
            door.setVolume_diff(cabinetDoorData.getVolume_diff());
            door.setIf_sudden_change(cabinetDoorData.getIf_sudden_change());
            doors.add(door);
            deviceExtCabinetDoorService.updateCabinetDoorBatteryTempture(cabinetDevie, cabinetDoorData);
            checkDoorNoList.add(cabinetDoorData.getDoor_no());
        }
        boliweiStateRParam.setDoors(doors);
        paramJson = JSONObject.parseObject(JSON.toJSONString(boliweiStateRParam));
        logger.info("【骑士换电】柜门管理--> 缓存整柜信息  paramJson = {}", paramJson);
        redisService.cacheDoors(cabinetAndrProtocol.getMac(), paramJson);
        deviceExtCabinetDoorService.checkRemoveDontUseCabinetDoor(cabinetDevie, checkDoorNoList);

    }

    /**
     * 柜子上报仓门禁用启用的状态
     * 如果柜子仓门列表如果无此仓门数据则插入数据，如果存在则更新仓门的禁用状态信息
     *
     * @param cabinetDevice
     * @param cabinetDoorConfig
     */
    private void dispatchCabinetDoorEnableEvent(Device cabinetDevice, CabinetDoorConfig cabinetDoorConfig) {

        logger.info("柜门信息：{}", cabinetDoorConfig);
        String cabinetMac = cabinetDevice.getMac();
        String cabinetName = cabinetDevice.getName();
        Integer doorNo = cabinetDoorConfig.getDoor_no();
        Integer ctrlFrom = cabinetDoorConfig.getCtrlFrom();
        logger.info("ctrlFrom={}|FROM_CABINET={}", ctrlFrom, CabinetDoorConfigCtrlFrom.FROM_CABINET.getType());
        String reason = cabinetDoorConfig.getReason();
        Date nowDate = new Date();
        DeviceExtCabinetDoor deviceExtCabinetDoor = deviceExtCabinetDoorService.getDeviceExtCabinetDoor(cabinetDevice.getMac(), doorNo);
        if (Objects.isNull(deviceExtCabinetDoor)) {
            deviceExtCabinetDoor = new DeviceExtCabinetDoor();
            if (cabinetDoorConfig.isForbidden_door()) {
                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            } else {
                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
            }
            deviceExtCabinetDoor.setReason(reason);
            deviceExtCabinetDoor.setSerial(doorNo);
            deviceExtCabinetDoor.setMac(cabinetMac);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setUtime(nowDate);

            deviceExtCabinetDoorService.insert(deviceExtCabinetDoor);
            logger.info("柜门不存在，新增柜门信息：{}", deviceExtCabinetDoor);
        } else {
            if (cabinetDoorConfig.isForbidden_door()) {
                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.DISABLE.getCode());
            } else {
                deviceExtCabinetDoor.setDoorEnable(DeviceCabinetDoorEnableStatus.ENABLE.getCode());
            }
            deviceExtCabinetDoor.setReason(reason);
            deviceExtCabinetDoor.setName(cabinetName);
            deviceExtCabinetDoor.setUtime(nowDate);
            deviceExtCabinetDoorService.updateDeviceExtCabinetDoor(deviceExtCabinetDoor);
            logger.info("柜门已存在，更新柜门信息：{}", deviceExtCabinetDoor);
        }

        if (CabinetDoorConfigCtrlFrom.FROM_CABINET.getType().equals(ctrlFrom)) {
            logger.info("电柜禁仓上报开始记录信息......");
            OperationRecord operationRecord = new OperationRecord();
            operationRecord.setCtime(nowDate);
            operationRecord.setMac(cabinetMac);
            operationRecord.setSno(cabinetDevice.getSno());
            operationRecord.setReason(reason);
            operationRecord.setName(cabinetName);
            operationRecord.setSerial(doorNo);
            operationRecord.setType(OperationRecordType.PROHIBIT.getCode());
            operationRecordService.insert(operationRecord);
            logger.info("电柜禁仓记录信息完成，结果为：{}", operationRecord);
        }

        redisService.cacheFaultDoorOpConfigRCommand(deviceExtCabinetDoor.getMac(), deviceExtCabinetDoor.getSerial(), deviceExtCabinetDoor.getDoorEnable());
    }

    private void releaseChannelHandlerByNotFindDevice(ChannelHandlerContext ctx, String offlineDesc) {

        Map<String, ChannelHandlerContext> map = ConnectionPoolUtils.connectionCabinetPool;

        for (Map.Entry<String, ChannelHandlerContext> entry : map.entrySet()) {
            logger.info("releaseChannelHandler mac:" + entry.getKey() + "  remoteAddress:" + entry.getValue().channel().remoteAddress().toString());
            if (entry.getValue().equals(ctx)) {
                String address = redisService.getCabinet2HostAddress(entry.getKey());
                String nettyTomcatHostAddress = CommandParam.getHostIp() + ":" + CommandParam.getHttpPort();
                if (nettyTomcatHostAddress.equals(address)) {
                    redisService.deleteCacheCabinet2HostAddress(entry.getKey());
                }
                redisService.deleteConnectCabinet2Ip(entry.getKey());
                ConnectionPoolUtils.connectionCabinetPool.remove(entry.getKey());
                logger.info("设备未导入到运营管理后台，释放掉此设备的连接");
            }
        }

    }

}
