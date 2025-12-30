package com.gizwits.lease.netty;
// 包路径：Netty 通信模块。该类是 Netty 服务器端的核心 Handler，负责处理设备连接和消息交互。

import com.alibaba.fastjson.JSONObject;
// 引入 fastjson 库，用于处理 JSON 数据序列化与反序列化。

import com.gizwits.boot.utils.StringKit;
// 工具类，用于生成唯一请求标识（tid）等。

import com.gizwits.lease.cabinet.enums.Cabinet2LogFrom;
import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.cabinet.enums.FromCabinetEventRouter;
// 导入枚举类，分别表示日志来源、日志类型、设备协议类型、事件路由来源。

import com.gizwits.lease.cabinet2.log.dto.Cabinet2ConnectLogEvent;
import com.gizwits.lease.cabinet2.log.dto.Cabinet2LogEvent;
import com.gizwits.lease.cabinet2.log.dto.CabinetOffEvent;
// 导入 Spring 事件 DTO，用于发布各种设备事件（连接、日志、离线等）。

import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
// 日志实体类，用于封装一条设备日志记录。

import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.FromCabinetEvent;
// 设备通信协议封装类 & 上行事件类。

import com.gizwits.lease.redis.RedisService;
// Redis 操作服务类，用于缓存设备连接信息、心跳状态、主机地址等。

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.ReferenceCountUtil;
// Netty 核心类，用于通道上下文管理、事件处理、空闲检测和内存释放。

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
// SLF4J 日志系统，MDC 用于给日志添加上下文信息（如唯一 Trace ID）。

import org.springframework.context.ApplicationEventPublisher;
// Spring 的事件发布器，用于广播事件到应用的其他模块（异步处理）。

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
// Java 工具包类，用于时间、集合和空值判断。


/**
 * ServerChannelHandlerAdapter —— Netty 设备连接处理器
 * --------------------------------------------------------------
 * 作用：
 *   1. 处理设备心跳（IdleState）
 *   2. 处理设备消息（channelRead）
 *   3. 检测掉线并触发离线事件
 *   4. 清理重复连接
 *   5. 发布设备上报事件
 */
public class ServerChannelHandlerAdapter extends ChannelInboundHandlerAdapter {
    // ChannelInboundHandlerAdapter：用于处理从设备上行的事件和消息。
    // 继承此类意味着它主要关注 “读事件（read）”、“异常事件（exception）”、“心跳事件（IdleStateEvent）” 等。


    private static final Logger logger = LoggerFactory.getLogger(ServerChannelHandlerAdapter.class);
    // 日志记录器，用于输出关键日志信息。


    // ------------------依赖注入对象------------------

    private ApplicationEventPublisher applicationEventPublisher;
    // Spring 事件发布器，用于广播设备上线、掉线、日志等事件。

    private RedisService redisService;
    // Redis 服务，用于缓存设备连接状态。

    private String nettyTomcatHostAddress;
    // 当前 Netty 服务节点的主机地址，用于多节点环境区分连接归属。


    /**
     * 构造函数 —— 初始化依赖
     * @param applicationEventPublisher 事件发布器
     * @param redisService              Redis 缓存服务
     * @param nettyTomcatHostAddress    当前服务器 IP:Port
     */
    public ServerChannelHandlerAdapter(ApplicationEventPublisher applicationEventPublisher,
                                       RedisService redisService,
                                       String nettyTomcatHostAddress) {
        this.applicationEventPublisher = applicationEventPublisher;
        this.redisService = redisService;
        this.nettyTomcatHostAddress = nettyTomcatHostAddress;
    }


    /**
     * 设备空闲计数 Map
     * --------------------------------------------------------------
     * key：ChannelHandlerContext（设备连接上下文）
     * value：空闲次数（每 30 秒累加一次）
     * 用于判断设备是否长时间未上报心跳数据。
     */
    public static final Map<ChannelHandlerContext, Integer> deviceIdleMap = new HashMap<>();


    // ---------------------------------------------------------------
    // 一、心跳检测与空闲超时逻辑（userEventTriggered）
    // ---------------------------------------------------------------

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object obj) throws Exception {

        // 判断触发的事件类型是否为 Netty 的空闲检测事件
        if (obj instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) obj; // 强制类型转换
            logger.info("userEventTriggered|event={}", event.state());

            // 判断是否读写都空闲（ALL_IDLE）
            if (IdleState.ALL_IDLE.equals(event.state())) {
                // 获取当前通道的空闲计数
                Integer idle_count = deviceIdleMap.get(ctx);
                if (Objects.isNull(idle_count)) {
                    idle_count = 0; // 若第一次则初始化为 0
                }

                // 获取设备 MAC 地址
                String cabinetMac = ConnectionPoolUtils.getCabinetMacByChannelHandlerContext(ctx);

                // 记录空闲日志
                logger.error("第{}次30秒没有接收到柜子{}客户端{}的信息了",
                        idle_count, cabinetMac, ctx.channel().remoteAddress().toString());

                // 当空闲达到 3 次时，向设备发送离线预警通知
                if (idle_count == 3) {
                    // 构造一个“离线预告”协议包
                    CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
                    cabinetAndrProtocol.setType(CabinetAndrProtocolType.CABINET_OFFLINE_NOTICE.getType());
                    cabinetAndrProtocol.setFrom(1); // 来源：服务端
                    cabinetAndrProtocol.setTs(System.currentTimeMillis()); // 时间戳
                    cabinetAndrProtocol.setMac(cabinetMac);
                    cabinetAndrProtocol.setData(""); // 无内容

                    // 发送离线提醒包
                    ctx.writeAndFlush(cabinetAndrProtocol);

                    // 发布日志事件
                    applicationEventPublisher.publishEvent(new Cabinet2LogEvent(cabinetAndrProtocol));
                }

                // 当空闲超过 3 次（即 30*3=90秒无数据） -> 认为设备掉线
                if (idle_count > 3) {
                    logger.error("超时关闭这个不活跃的channel={}|mac={}",
                            ctx.channel().remoteAddress().toString(), cabinetMac);

                    // 记录服务端主动关闭日志
                    Cabinet2Log cabinet2Log = new Cabinet2Log();
                    cabinet2Log.setCabinetMac(cabinetMac);
                    cabinet2Log.setCtime(new Date());
                    cabinet2Log.setFromType(Cabinet2LogFrom.FROM_SERVER.getFrom());
                    cabinet2Log.setType(Cabinet2LogType.OTHER_LOG.getType());
                    cabinet2Log.setCtx("服务端关闭不活跃channel=" + ctx.channel().remoteAddress().toString());

                    // 发布连接日志事件
                    Cabinet2ConnectLogEvent cabinet2ConnectLogEvent = new Cabinet2ConnectLogEvent(cabinet2Log);
                    applicationEventPublisher.publishEvent(cabinet2ConnectLogEvent);

                    // 发布设备下线事件
                    applicationEventPublisher.publishEvent(new CabinetOffEvent(cabinetMac));

                    // 从连接池中移除设备，并清理 Redis 缓存
                    ConnectionPoolUtils.releaseChannelHandler(
                            ctx,
                            "无心跳数据|connection=" + ctx.channel().remoteAddress().toString() + "|mac=" + cabinetMac,
                            false,
                            redisService,
                            applicationEventPublisher);

                    // 移除空闲计数并关闭连接
                    deviceIdleMap.remove(ctx);
                    ctx.close();
                    return;
                }

                // 空闲计数 +1
                idle_count++;
                deviceIdleMap.put(ctx, idle_count);
            }
        } else {
            // 非 IdleStateEvent 事件则交给父类处理
            super.userEventTriggered(ctx, obj);
        }
    }


    // ---------------------------------------------------------------
    // 二、设备上行消息处理（channelRead）
    // ---------------------------------------------------------------

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        try {
            // 为日志系统设置唯一 trace id（便于链路追踪）
            MDC.put("tid", StringKit.getTid());

            // 打印设备上报数据
            logger.info("channelRead|柜子{}上报的消息{}", ctx.channel().remoteAddress().toString(), msg);

            // 将消息转换为设备协议对象
            CabinetAndrProtocol cabinetAndrProtocol = (CabinetAndrProtocol) msg;

            // 发布日志事件（记录该上行数据）
            applicationEventPublisher.publishEvent(new Cabinet2LogEvent(msg));

            if (Objects.nonNull(cabinetAndrProtocol)) {
                // 一旦有数据上报，将设备空闲计数重置为0（表示活跃）
                deviceIdleMap.put(ctx, 0);

                String cabinetMac = cabinetAndrProtocol.getMac(); // 获取设备 MAC

                // 若为心跳包类型，则更新设备当前状态缓存
                if (cabinetAndrProtocol.getType().equals(CabinetAndrProtocolType.HEART_BEAT.getType())) {
                    JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(cabinetAndrProtocol));
                    redisService.cacheCabinet2CurrentStatus(cabinetAndrProtocol.getMac(), jsonObject);
                }

                // 添加历史连接记录
                ConnectionPoolUtils.addConnect(cabinetMac, ctx.channel());

                // 检查该 MAC 是否已有其他旧连接（防止重复连接）
                ChannelHandlerContext channelHC = ConnectionPoolUtils.getCabinetMacByChannel(cabinetMac);
                if (channelHC != null) {
                    if (channelHC.channel() != ctx.channel()) {
                        // 出现重复连接（同一设备不同通道）
                        logger.info("客户端重复连接|mac={}|remote={}", cabinetMac, ctx.channel().remoteAddress().toString());
                        logger.error("关闭这个重复连接的早期客户端的channel{}", channelHC.name());

                        // 释放旧连接并清理
                        ConnectionPoolUtils.releaseChannelHandler(
                                channelHC,
                                "客户端重复连接|old=" + channelHC.channel().remoteAddress().toString()
                                        + "|new=" + ctx.channel().remoteAddress().toString(),
                                true,
                                redisService,
                                applicationEventPublisher);

                        deviceIdleMap.remove(channelHC);
                        channelHC.close();
                    }
                }

                // 将当前通道注册到连接池
                ConnectionPoolUtils.connectionCabinetPool.put(cabinetMac, ctx);

                // 缓存当前设备所在服务器地址
                redisService.cacheCabinet2HostAddress(cabinetMac, nettyTomcatHostAddress);

                // 缓存设备连接 IP 地址
                redisService.cacheConnectCabinet2Ip(cabinetMac, ctx.channel().remoteAddress().toString());

                // 构建上行事件（FromCabinetEvent）并发布
                FromCabinetEvent fromCabinetEvent = new FromCabinetEvent(this);
                fromCabinetEvent.setCabinetAndrProtocol(cabinetAndrProtocol);
                fromCabinetEvent.setRouter(FromCabinetEventRouter.NETTY.getType());
                applicationEventPublisher.publishEvent(fromCabinetEvent);
            }

        } catch (Exception cxception) {
            // 捕获异常并记录
            logger.error("channelRead Exception :{}", cxception.getMessage(), cxception);
        } finally {
            // 释放 ByteBuf / 引用计数对象，防止内存泄漏
            ReferenceCountUtil.release(msg);
            // 移除日志 trace id
            MDC.remove("tid");
        }
    }


    // ---------------------------------------------------------------
    // 三、异常捕获（exceptionCaught）
    // ---------------------------------------------------------------

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {

        // 打印异常日志
        logger.error("exceptionCaught:{}", cause.getMessage());

        // 释放连接并清理缓存
        ConnectionPoolUtils.releaseChannelHandler(ctx, cause.toString(), false, redisService, applicationEventPublisher);

        // 关闭通道
        ctx.close();
    }

}
