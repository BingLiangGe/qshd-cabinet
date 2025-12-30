package com.gizwits.lease.netty;
// 包路径：换电柜项目中 Netty 通信模块的核心服务器启动类。
// 本类负责启动 Netty TCP 服务端、维护设备在线状态、检查 OTA 升级任务等。

import com.gizwits.lease.device.cabinet2.ota.dto.OtaPackageUpgradeNoticeDto;
import com.gizwits.lease.device.cabinet2.ota.entity.OtaRule;
import com.gizwits.lease.device.cabinet2.ota.service.OtaRuleService;
// OTA 升级模块相关类，用于在服务启动后检查是否存在定时升级任务。

import com.gizwits.lease.device.cabinet2.protocol.CabinetAndrProtocol;
import com.gizwits.lease.device.cabinet2.protocol.CabinetOffLineEvent;
import com.gizwits.lease.device.cabinet2.protocol.OtaPackageUpgreadEvent;
// 与换电柜通信相关的协议类与事件类：包括 OTA 升级事件、设备离线事件。

import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.service.DeviceService;
// 设备服务层类，用于查询设备信息、更新在线状态。

import com.gizwits.lease.redis.RedisService;
// Redis 服务类，用于缓存设备连接、在线状态等。

import com.gizwits.lease.util.CommandParam;
// 通用工具类，用于获取系统运行时参数，如主机IP、HTTP端口、TCP端口等。

import com.google.gson.Gson;
// Gson 库，用于将 Java 对象序列化为 JSON 字符串。

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
// Netty 核心组件：ServerBootstrap（服务器引导类）、EventLoopGroup（线程组）等。

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// 日志工具类，用于输出日志。

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
// Spring 依赖注入和事件系统相关注解。
// @Component 使该类随 Spring 容器启动时被加载。
// InitializingBean 接口可在 Bean 初始化完成后自动执行自定义逻辑。

import java.util.List;
import java.util.Objects;
// Java 工具包类，用于集合与空值判断。

/**
 * NettyServer —— Netty TCP 服务启动类
 * ------------------------------------------------------------------
 * 功能说明：
 *   1. 启动 Netty 服务端监听端口（默认9000等）
 *   2. 配置线程组、TCP参数、ChannelInitializer（处理器初始化）
 *   3. 检查 OTA 升级规则
 *   4. 检查并重置换电柜在线状态
 *
 * 生命周期：
 *   本类实现了 InitializingBean 接口，因此在 Spring 启动时，
 *   它的 afterPropertiesSet() 会自动执行，进而启动 Netty 线程。
 */
@Component
public class NettyServer implements InitializingBean {

    private static final Logger logger = LoggerFactory.getLogger(NettyServer.class);
    // 日志记录器，用于打印 Netty 启动状态、异常、设备连接等信息。


    // ------------------------- Spring 依赖注入 -------------------------

    @Autowired
    private DeviceService deviceService;
    // 设备业务逻辑层服务，用于查询在线换电柜、更新离线状态等。

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
    // Spring 事件发布器，用于向系统广播设备上线、下线、OTA 等事件。

    @Autowired
    private RedisService redisService;
    // Redis 操作类，用于存储连接池数据、缓存设备心跳状态等。

    @Autowired
    private OtaRuleService otaRuleService;
    // OTA 规则服务类，用于获取待运行的 OTA 升级任务。


    // ----------------------------------------------------------------
    // 一、核心启动方法：runNettyServer()
    // ----------------------------------------------------------------
    private void runNettyServer() {

        // 1️⃣ 创建两个事件循环线程组（Netty Reactor 模型）
        EventLoopGroup boss = new NioEventLoopGroup();
        // bossGroup：负责接收客户端连接请求（只监听 accept 事件）。

        EventLoopGroup work = new NioEventLoopGroup();
        // workerGroup：负责处理已连接客户端的 I/O 读写事件。

        // 2️⃣ 创建 Netty 启动引导器（ServerBootstrap）
        ServerBootstrap b = new ServerBootstrap();

        try {
            // 3️⃣ 绑定线程组
            b.group(boss, work);

            // 4️⃣ 指定服务端通道类型：NIO 模式的 ServerSocketChannel
            b.channel(NioServerSocketChannel.class);

            // 5️⃣ 组装 Netty 管道初始化器（定义每个新连接的 pipeline）
            String nettyTomcatHostAddress = CommandParam.getHostIp() + ":" + CommandParam.getHttpPort();
            // 获取当前主机地址（如192.168.1.10:9000），用于多节点部署标识。

            b.childHandler(new ServerChannelInitializer(applicationEventPublisher, redisService, nettyTomcatHostAddress));
            // 每当有新的客户端连接上来，都会调用 ServerChannelInitializer 来初始化 pipeline，
            // 加载 IdleStateHandler（心跳检测）、ObjectDecoder/ObjectEncoder（对象编解码）、
            // 以及 ServerChannelHandlerAdapter（业务处理逻辑）。

            // 6️⃣ TCP 参数调优配置
            b.option(ChannelOption.SO_BACKLOG, 32 * 1024);
            // 设置服务端可连接队列大小（连接请求缓存区大小）。

            b.childOption(ChannelOption.SO_SNDBUF, 32 * 1024);
            // 设置发送缓冲区大小（默认是8KB，这里扩展到32KB，提升吞吐）。

            b.childOption(ChannelOption.SO_RCVBUF, 32 * 1024);
            // 设置接收缓冲区大小（提高收包能力）。

            b.childOption(ChannelOption.TCP_NODELAY, true);
            // 关闭 Nagle 算法，避免延迟发送（实时通信必开）。

            b.childOption(ChannelOption.SO_KEEPALIVE, true);
            // 启用 TCP 长连接，系统会定期发送探测包维持连接。

            // 7️⃣ 获取 TCP 监听端口
            Integer nettyTcpPort = CommandParam.getTcpPort();

            // 8️⃣ 绑定端口并启动监听
            ChannelFuture f = b.bind(nettyTcpPort).sync();
            // sync() 阻塞等待绑定完成，确保服务成功启动。
            logger.info("服务端启动成功,端口是:" + nettyTcpPort);

            // 9️⃣ 阻塞主线程直到服务关闭（channel close）
            // f.channel().closeFuture().sync() 会在 Netty 服务关闭时触发。
            f.channel().closeFuture().sync();

        } catch (InterruptedException e) {
            // 捕获异常并打印
            e.printStackTrace();
        } finally {
            // 10️⃣ 优雅关闭线程组
            work.shutdownGracefully();
            boss.shutdownGracefully();
        }

    }


    // ----------------------------------------------------------------
    // 二、Spring 初始化回调（实现 InitializingBean 接口）
    // ----------------------------------------------------------------

    @Override
    public void afterPropertiesSet() {
        // afterPropertiesSet()：在 Spring 完成依赖注入后自动执行。

        // 启动一个新的后台线程执行 Netty 服务，避免阻塞主线程。
        new Thread(() -> {
            // 先重置柜子在线状态（确保上次异常退出的设备标记离线）
            resetCabinetOnOffLineStatus();

            // 然后启动 Netty 服务
            runNettyServer();
        }).start();
    }


    // ----------------------------------------------------------------
    // 三、启动时检查 OTA 升级计划任务（延时执行）
    // ----------------------------------------------------------------

    /**
     * 当 Netty 重启时，检查是否存在正在运行的定时 OTA 升级任务，
     * 若存在则重新触发升级广播。
     */
    private void checkOtaRuleRun() {

        new Thread(() -> {
            try {
                // 延迟90秒执行，确保 Netty 与 Redis 启动完成
                Thread.sleep(90 * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            logger.info("开始检查是否存在定时的升级计划");

            // 查询状态为“运行中”的 OTA 升级任务
            List<OtaRule> otaRuleList = otaRuleService.getOtaRuleListForStatusRuning();

            if (Objects.nonNull(otaRuleList) && otaRuleList.size() > 0) {
                // 获取第一个正在运行的任务
                OtaRule otaRule = otaRuleList.get(0);

                // 封装升级通知 DTO
                OtaPackageUpgradeNoticeDto otaPackageUpgradeNoticeDto = new OtaPackageUpgradeNoticeDto();
                otaPackageUpgradeNoticeDto.setOta_type(OtaPackageUpgradeNoticeDto.TYPE_UPGRADENOTICE);
                otaPackageUpgradeNoticeDto.setOtaPackageId(otaRule.getOtaPackageId());
                otaPackageUpgradeNoticeDto.setOtaRuleBeginTime(otaRule.getBeginTime());

                // 封装为协议对象
                CabinetAndrProtocol cabinetAndrProtocol = new CabinetAndrProtocol();
                cabinetAndrProtocol.setData(new Gson().toJson(otaPackageUpgradeNoticeDto));

                // 构造 OTA 升级事件并发布
                OtaPackageUpgreadEvent otaPackageUpgreadEvent = new OtaPackageUpgreadEvent(cabinetAndrProtocol);
                applicationEventPublisher.publishEvent(otaPackageUpgreadEvent);
            }
        }).start();
    }


    // ----------------------------------------------------------------
    // 四、重置换电柜在线状态（防止异常重启导致状态错误）
    // ----------------------------------------------------------------

    /**
     * resetCabinetOnOffLineStatus()
     * -------------------------------------------------------------
     * 说明：
     *   系统每次启动时，检查数据库中标记为“在线”的换电柜，
     *   若当前连接池中不存在对应 MAC（说明没有实际 TCP 连接），
     *   则将其标记为“离线”，并发布离线事件。
     */
    public void resetCabinetOnOffLineStatus() {

        new Thread(() -> {
            try {
                // 延迟10秒执行，确保 Redis、Netty 初始化完毕
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                logger.error(e.getMessage(), e);
            }

            // 查询数据库中状态为“在线”的 Android 换电柜设备
            List<Device> list = deviceService.getAllOnLineAndroidCabinetDevice();

            for (Device device : list) {
                String cabinetMac = device.getMac();

                // 若连接池中不存在该 MAC，说明实际上已离线
                if (Objects.isNull(ConnectionPoolUtils.connectionCabinetPool.get(cabinetMac))) {
                    // 更新数据库，将该设备标记为离线
                    deviceService.updateAndroidCabinetOnOffLineStatusByMac(cabinetMac, false);

                    // 构建并发布离线事件
                    CabinetOffLineEvent cabinetOffLineEvent = new CabinetOffLineEvent(cabinetMac);
                    cabinetOffLineEvent.setOffLineDesc("server update reset");
                    cabinetOffLineEvent.setOnLine(false);
                    applicationEventPublisher.publishEvent(cabinetOffLineEvent);
                }
            }
        }).start();
    }

}
