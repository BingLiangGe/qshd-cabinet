package com.gizwits.lease.netty;
// 定义包路径。该类位于 Netty 相关的工具包中，主要负责维护设备（换电柜）连接状态。

import com.gizwits.lease.device.cabinet2.protocol.CabinetOffLineEvent;
// 导入换电柜离线事件类，当设备断开连接时通过该事件通知系统。

import com.gizwits.lease.redis.RedisService;
// 导入 Redis 操作服务类，用于操作设备连接信息的缓存。

import com.gizwits.lease.util.CommandParam;
// 导入项目工具类，用于获取本机 IP、HTTP 端口等信息。

import com.gizwits.lease.util.Tools;
// 导入工具类，用于判断字符串是否为空或其他工具操作。

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
// 导入 Netty 的核心类，用于管理设备的网络通道及上下文信息。

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// 导入日志框架，用于打印调试和运行日志。

import org.springframework.context.ApplicationEventPublisher;
// 导入 Spring 的事件发布器，用于在连接释放时发布离线事件。

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
// 导入 Java 集合类，用于存储设备连接信息。

/**
 * ConnectionPoolUtils —— 连接池工具类
 * ---------------------------------------------------------
 * @description:
 *    该类用于维护换电柜与服务器之间的所有 Netty TCP 连接，
 *    包括：
 *      1. 当前在线连接（MAC → ChannelHandlerContext）
 *      2. 历史连接记录（MAC → Set<Channel>）
 *    同时提供：
 *      - 添加连接
 *      - 根据 MAC 查找连接
 *      - 根据 Channel 查找 MAC
 *      - 释放连接并清理缓存（触发离线事件）
 *
 * @author : doctor.yang
 * @date : 2020-06-08
 */
public final class ConnectionPoolUtils { // 使用 final 修饰，表示该类不能被继承。

    // 日志记录器，用于打印关键日志信息。
    private static final Logger logger = LoggerFactory.getLogger(ConnectionPoolUtils.class);

    /**
     * 当前连接信息池
     * ------------------------------------------------
     * Map<设备MAC, ChannelHandlerContext>
     * 保存所有当前在线的换电柜连接上下文。
     * ChannelHandlerContext 是 Netty 的上下文对象，用于操作设备的通信通道。
     */
    public static final Map<String, ChannelHandlerContext> connectionCabinetPool = new HashMap<>();

    /**
     * 历史连接信息池
     * ------------------------------------------------
     * Map<设备MAC, Set<Channel>>
     * 保存某设备曾经建立过的所有连接通道历史记录。
     * 用于排查设备多次连接的情况。
     */
    public static final Map<String, Set<Channel>> connections = new HashMap<>();


    /**
     * 添加新的连接记录到历史连接池中。
     * @param mac     设备的 MAC 地址
     * @param channel 当前设备对应的 Netty Channel 通道
     */
    public static void addConnect(String mac, Channel channel) {

        // 检查 mac 非空、channel 非空（防止异常数据）
        if (Tools.isNotEmpty(mac) && Objects.nonNull(channel)) {
            // 从历史连接 Map 中获取该 MAC 对应的 Set<Channel>
            Set<Channel> channels = connections.get(mac);

            // 如果该设备从未出现过，则新建一个集合
            if (Objects.isNull(channels)) {
                channels = new HashSet<>();
                connections.put(mac, channels);
            }

            // 将当前通道加入历史连接集合中
            channels.add(channel);
        }
    }


    /**
     * 根据 ChannelHandlerContext 查找对应的设备 MAC 地址。
     * @param ctx 当前设备对应的 Netty 上下文对象
     * @return String 对应的 MAC 地址，如果未找到则返回空字符串
     */
    public static String getCabinetMacByChannelHandlerContext(ChannelHandlerContext ctx) {

        String cabinetMac = "";  // 定义变量保存匹配到的 MAC

        // 遍历当前连接池中的所有条目
        for (Map.Entry<String, ChannelHandlerContext> entry : connectionCabinetPool.entrySet()) {
            // 如果找到匹配的 ChannelHandlerContext
            if (entry.getValue().equals(ctx)) {
                cabinetMac = entry.getKey(); // 获取对应的 MAC 地址
                break; // 终止循环
            }
        }

        return cabinetMac; // 返回结果
    }


    /**
     * 根据 MAC 地址查找对应的 ChannelHandlerContext。
     * @param mac 设备的 MAC 地址
     * @return ChannelHandlerContext 对应的上下文对象，如果未找到则返回 null
     */
    public static ChannelHandlerContext getCabinetMacByChannel(String mac) {

        ChannelHandlerContext chx = null; // 定义返回对象

        // 遍历当前连接池中的所有条目
        for (Map.Entry<String, ChannelHandlerContext> entry : connectionCabinetPool.entrySet()) {
            if (entry.getKey().equals(mac)) {
                chx = entry.getValue(); // 找到对应通道
                break;
            }
        }

        return chx; // 返回通道上下文
    }


    /**
     * 释放连接处理器（即关闭连接、清理缓存、发布离线事件）
     *
     * @param ctx                        当前通道上下文对象
     * @param offlineDesc                离线描述信息（说明为何离线，如“心跳超时”或“强制断开”）
     * @param isHeart                    是否心跳触发（true=心跳检测触发下线）
     * @param redisService               Redis 操作服务（用于删除设备缓存）
     * @param applicationEventPublisher  Spring 事件发布器，用于发布离线事件
     */
    public static void releaseChannelHandler(
            ChannelHandlerContext ctx,
            String offlineDesc,
            boolean isHeart,
            RedisService redisService,
            ApplicationEventPublisher applicationEventPublisher
    ) {

        // 遍历当前在线连接池，查找对应的设备
        for (Map.Entry<String, ChannelHandlerContext> entry : connectionCabinetPool.entrySet()) {

            // 判断是否找到对应的上下文
            if (entry.getValue().equals(ctx)) {

                // 打印日志：显示设备 MAC 和连接来源 IP 地址
                logger.info("releaseChannelHandler mac:" + entry.getKey() +
                        "  remoteAddress:" + entry.getValue().channel().remoteAddress().toString());

                // 从 Redis 获取当前设备绑定的服务器地址（例如 192.168.1.10:8080）
                String address = redisService.getCabinet2HostAddress(entry.getKey());

                // 获取当前 Netty 服务所在的主机和端口
                String nettyTomcatHostAddress = CommandParam.getHostIp() + ":" + CommandParam.getHttpPort();

                // 如果 Redis 中存储的主机地址与当前服务器一致，说明该设备绑定在本节点上
                if (nettyTomcatHostAddress.equals(address)) {
                    // 删除 Redis 中记录的设备主机绑定信息
                    redisService.deleteCacheCabinet2HostAddress(entry.getKey());
                }

                // 清除设备与 IP 的绑定信息
                redisService.deleteConnectCabinet2Ip(entry.getKey());

                // 删除设备当前状态缓存（如在线状态、电量、舱门状态）
                redisService.deleteCabinet2CurrentStatus(entry.getKey());

                // 从内存连接池中移除该设备
                ConnectionPoolUtils.connectionCabinetPool.remove(entry.getKey());

                // 创建一个设备离线事件对象（用于通知系统设备已下线）
                CabinetOffLineEvent cabinetOffLineEvent = new CabinetOffLineEvent(entry.getKey());
                cabinetOffLineEvent.setOffLineDesc(offlineDesc); // 设置离线原因
                cabinetOffLineEvent.setOnLine(isHeart);           // 设置是否心跳触发标识

                // 通过 Spring 的事件机制发布该离线事件
                applicationEventPublisher.publishEvent(cabinetOffLineEvent);
            }
        }

    }

}
