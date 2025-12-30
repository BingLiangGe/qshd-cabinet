package com.gizwits.lease.controller;
// 声明包路径，该类位于 com.gizwits.lease.controller 包中


// ============================= 导入依赖 =============================

import com.gizwits.lease.model.CurrentClient;
// 当前连接客户端信息模型类（表示当前在线的柜子客户端）

import com.gizwits.lease.model.HistoryClient;
// 历史连接客户端信息模型类（表示历史上连接过的柜子客户端）

import com.gizwits.lease.netty.ConnectionPoolUtils;
// Netty 连接池工具类，用于管理当前连接与历史连接集合

import com.gizwits.lease.vo.ClientVO;
// 统一返回对象，包含当前与历史客户端信息的封装类

import io.netty.channel.Channel;
// Netty 的通道对象，代表一个 TCP 连接

import io.netty.channel.ChannelHandlerContext;
// Netty 的上下文对象，用于操作对应的 Channel

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// Spring Web 注解：用于定义 REST 控制器与请求路径

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
// Java 集合类库导入


/**
 * @author : doctor.yang
 * @describe : 柜子客户端信息控制器（用于展示当前在线柜子与历史连接柜子的状态）
 * @date : 2020-06-08 20:56:07
 */
@RestController  // 声明该类是一个 RESTful 控制器，方法返回对象会自动序列化为 JSON
@RequestMapping("/client")  // 统一请求前缀为 /client
public class ClientController {

    // ============================= 1. 查询柜子连接信息 =============================

    @GetMapping("/cabinet")  // GET 请求接口路径为 /client/cabinet
    public ClientVO getClientInfo() {
        // 定义返回给前端的客户端信息对象 ClientVO

        // 获取历史连接的柜子客户端列表
        List<HistoryClient> historyClients = history();

        // 获取当前在线的柜子客户端列表
        List<CurrentClient> currentClients = current();

        // 封装返回对象
        ClientVO clientVO = new ClientVO();
        clientVO.setHistoryClients(historyClients);                  // 设置历史连接列表
        clientVO.setHistoryClientCount(historyClients.size());       // 设置历史连接数量
        clientVO.setCurrentClients(currentClients);                  // 设置当前连接列表
        clientVO.setCurrentClientCount(currentClients.size());       // 设置当前连接数量

        // 返回最终结果（会自动序列化为 JSON）
        return clientVO;
    }

    // ============================= 2. 获取历史连接客户端 =============================

    private List<HistoryClient> history() {
        // 从 ConnectionPoolUtils 中获取所有历史连接的 Map 集合
        // Map<mac地址, Set<Channel>>，表示每个柜子的历史连接通道集合
        Map<String, Set<Channel>> clients = ConnectionPoolUtils.connections;

        // 创建返回结果列表
        List<HistoryClient> clientVOList = new ArrayList<>();

        // 遍历 Map（key=mac地址, value=该mac下的连接集合）
        clients.forEach((mac, channels) -> {
            // 创建一个历史客户端对象
            HistoryClient clientVO = new HistoryClient();
            clientVO.setMac(mac);                    // 设置柜子的 MAC 地址
            clientVO.setSize(channels.size());       // 设置该柜子历史连接数

            // 遍历所有连接通道，记录每个客户端远程地址
            channels.forEach(channel ->
                    clientVO.addClient(channel.remoteAddress().toString())
            );

            // 将结果对象加入列表
            clientVOList.add(clientVO);
        });

        // 返回封装好的历史客户端列表
        return clientVOList;
    }

    // ============================= 3. 获取当前在线客户端 =============================

    private List<CurrentClient> current() {
        // 从 ConnectionPoolUtils 获取当前连接的 Map 集合
        // Map<mac地址, ChannelHandlerContext>，表示当前每个柜子对应的连接上下文
        Map<String, ChannelHandlerContext> clients = ConnectionPoolUtils.connectionCabinetPool;

        // 创建返回结果列表
        List<CurrentClient> clientVOList = new ArrayList<>();

        // 遍历 Map（key=mac地址, value=ChannelHandlerContext）
        clients.forEach((mac, channelHandler) -> {
            // 创建一个当前客户端对象
            CurrentClient clientVO = new CurrentClient();
            clientVO.setMac(mac);  // 设置 MAC 地址

            // 从 ChannelHandlerContext 中获取 Channel，再取远程地址
            clientVO.setClient(channelHandler.channel().remoteAddress().toString());

            // 加入结果列表
            clientVOList.add(clientVO);
        });

        // 返回封装后的当前客户端列表
        return clientVOList;
    }
}
