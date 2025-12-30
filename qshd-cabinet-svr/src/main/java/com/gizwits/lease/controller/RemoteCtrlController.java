package com.gizwits.lease.controller;  // 定义当前类所在的包路径，便于项目结构管理和类导入。

// 引入 JSON 解析库 fastjson，用于解析请求体字符串为 Java 对象。
import com.alibaba.fastjson.JSONObject;
// 引入项目基础控制器类，用于统一响应格式。
import com.gizwits.boot.base.BaseController;
// 引入统一响应封装对象 ResponseObject，用于前后端通信时标准化返回结果。
import com.gizwits.boot.base.ResponseObject;
// 引入换电柜日志来源和类型的枚举定义，用于后续插入日志时标记来源。
import com.gizwits.lease.cabinet.enums.Cabinet2LogFrom;
import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
// 引入 Android 协议类型的枚举，用于识别指令类型（如OTA升级、开柜等）。
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
// 引入换电柜下线事件定义类，用于发布“设备离线”事件。
import com.gizwits.lease.cabinet2.log.dto.CabinetOffEvent;
// 引入换电柜日志实体类，用于记录后台操作日志。
import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
// 引入换电柜日志服务接口，用于操作数据库日志表。
import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
// 引入换电柜通信协议实体类，用于封装设备通信协议内容。
import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
// 引入 OTA 升级事件类，用于 OTA 下发时发布异步事件。
import com.gizwits.lease.device.cabinet2.protocol.OtaPackageUpgreadEvent;
// 引入“发送指令到柜子”的事件类，用于触发 Netty 通信下发。
import com.gizwits.lease.device.cabinet2.protocol.SendCabinetEvent;
// 引入连接池工具类，用于维护当前所有设备与服务器之间的 Netty TCP 连接。
import com.gizwits.lease.netty.ConnectionPoolUtils;
// 引入自定义的 Netty 通道处理器，用于管理设备状态（心跳、空闲等）。
import com.gizwits.lease.netty.ServerChannelHandlerAdapter;
// 引入 Redis 操作服务，用于缓存设备连接状态或消息数据。
import com.gizwits.lease.redis.RedisService;
// 引入 Netty 的 ChannelHandlerContext 类，用于操作指定的设备通道。
import io.netty.channel.ChannelHandlerContext;
// 引入日志框架，用于打印调试与运行日志。
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// 引入 Spring 的依赖注入与事件发布机制。
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
// 引入 Spring MVC 注解相关类。
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// 引入 Java 工具类，用于日期处理和空值判断。
import java.util.Date;
import java.util.Objects;

/**
 * @author : doctor.yang
 * @describe : 该类用于后台远程控制换电柜的操作接口，
 * 包括通过 HTTP POST 发送控制指令，以及通过 GET 主动断开设备连接。
 * @date : 2020/5/21 20:53
 */
@RestController  // 声明该类是一个 Spring REST 控制器，返回值会自动转换为 JSON。
@RequestMapping("/app/android")  // 定义该控制器的统一 URL 前缀。
public class RemoteCtrlController extends BaseController { // 继承 BaseController，获得统一响应封装方法。

    private static final Logger logger = LoggerFactory.getLogger(RemoteCtrlController.class);
    // 定义日志记录器，记录当前类的运行信息，方便排查和监控。

    @Autowired
    private RedisService redisService;
    // 注入 RedisService，用于在重置连接时删除设备缓存、更新状态等。

    @Autowired
    private Cabinet2LogService cabinet2LogService;
    // 注入换电柜日志服务，用于保存后台操作日志。

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    // 注入 Spring 事件发布器，用于发布异步事件（如 OTA 下发、设备下线等）。

    /**
     * 远程控制接口
     * 用于接收前端传入的控制指令 JSON，并根据协议类型触发不同事件。
     */
    @PostMapping(value = "/remoteCtrl")
    public ResponseObject remoteCtrlCabinet(@RequestBody String bodyStr) {
        // @RequestBody 表示从 HTTP 请求体中接收 JSON 字符串参数。

        logger.info("远程控制|bodyStr={}", bodyStr);
        // 打印接收到的请求体内容，方便调试与日志追踪。

        JSONObject obj = JSONObject.parseObject(bodyStr);
        // 使用 fastjson 解析请求体为 JSONObject。

        String data = obj.getString("data");
        // 从 JSON 中提取 "data" 字段内容，里面是设备协议报文的 JSON 字符串。

        CabinetAndrProtocol cabinetAndrProtocol = JSONObject.parseObject(data, CabinetAndrProtocol.class);
        // 将 data 转换为 Java 对象 CabinetAndrProtocol，代表与设备通信的协议内容。

        logger.info("远程控制|{}", cabinetAndrProtocol);
        // 打印解析后的协议内容。

        // 判断协议类型是否为 OTA 升级类型
        if (CabinetAndrProtocolType.PUSH_OTA.getType().equals(cabinetAndrProtocol.getType())) {
            // 如果类型为 PUSH_OTA（即后台要推送 OTA 升级包给设备）

            OtaPackageUpgreadEvent otaPackageUpgreadEvent = new OtaPackageUpgreadEvent(cabinetAndrProtocol);
            // 创建一个 OTA 升级事件对象，封装升级包信息。

            applicationEventPublisher.publishEvent(otaPackageUpgreadEvent);
            // 通过 Spring 事件机制异步发布该事件，后续有监听器监听后执行 OTA 下发逻辑。
        } else {
            // 如果不是 OTA 类型，则认为是普通控制指令（如开柜、重启、设置参数等）

            SendCabinetEvent sendCabinetEvent = new SendCabinetEvent(this);
            // 创建一个“发送指令事件”，事件源为当前控制器。

            sendCabinetEvent.setCabinetAndrProtocol(cabinetAndrProtocol);
            // 将解析的协议对象注入事件中。

            applicationEventPublisher.publishEvent(sendCabinetEvent);
            // 通过事件发布器异步通知监听器（通常是 NettyHandler 或设备发送服务）去下发指令到设备。
        }

        return success();
        // 使用父类 BaseController 提供的 success() 方法，返回统一格式的成功响应。
    }

    /**
     * 强制重置设备连接接口
     * 后台可通过此接口主动断开指定 MAC 地址设备的 TCP 连接。
     */
    @GetMapping("/reset/{mac}")
    public String reset(@PathVariable("mac") String mac) {
        // @PathVariable 用于从 URL 路径中获取 mac 参数。

        ChannelHandlerContext ctx = ConnectionPoolUtils.getCabinetMacByChannel(mac);
        // 从连接池工具类中获取指定 MAC 地址对应的 Netty 通道上下文对象。

        if (Objects.nonNull(ctx)) {
            // 判断该设备当前是否在线（即通道对象存在）

            ConnectionPoolUtils.releaseChannelHandler(
                    ctx,
                    "强制关闭|connection=" + ctx.channel().remoteAddress().toString() + "|mac=" + mac,
                    false,
                    redisService,
                    applicationEventPublisher
            );
            // 调用连接池工具类释放当前连接：
            // - 参数1：通道上下文；
            // - 参数2：日志信息；
            // - 参数3：是否是正常关闭（false 表示异常关闭）；
            // - 参数4：Redis 服务；
            // - 参数5：事件发布器。
            // 此方法会移除设备缓存、更新在线状态并触发设备下线事件。

            ServerChannelHandlerAdapter.deviceIdleMap.remove(ctx);
            // 从设备空闲检测 Map 中移除该通道，防止后续再被误判为活跃。

            applicationEventPublisher.publishEvent(new CabinetOffEvent(mac));
            // 主动发布 CabinetOffEvent（设备下线事件），通知系统其他模块（如监控、日志记录）。

            ctx.close();
            // 最后关闭 Netty 通道连接，彻底断开设备 TCP 链接。

            // ---- 以下部分记录后台操作日志 ----
            Cabinet2Log cabinet2Log = new Cabinet2Log();
            cabinet2Log.setCabinetMac(mac);             // 设置柜子 MAC 地址
            cabinet2Log.setCtx("后台接口断开连接");         // 设置日志描述内容
            cabinet2Log.setCtime(new Date());           // 设置日志创建时间
            cabinet2Log.setMsgType(500);                // 自定义消息类型编号
            cabinet2Log.setType(Cabinet2LogType.OTHER_LOG.getType());  // 日志类型：其他日志
            cabinet2Log.setFromType(Cabinet2LogFrom.FROM_SERVER.getFrom()); // 来源类型：服务端
            cabinet2LogService.insert(cabinet2Log);     // 调用日志服务接口保存日志到数据库
        }

        // 返回响应结果，包含时间戳方便追踪
        return "success, " + System.currentTimeMillis();
    }

}
