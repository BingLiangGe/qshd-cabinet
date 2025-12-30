package com.gizwits.lease.model;
// 定义包路径：com.gizwits.lease.model
// 该类属于“数据模型（Model）层”，用于封装换电柜或设备的历史连接信息。

import java.util.ArrayList;
import java.util.List;
// 引入 Java 集合类库：
// - ArrayList 用于存储历史客户端连接的列表；
// - List 是接口，用于定义客户端集合的类型规范。


/**
 * 历史客户端连接信息模型类
 * ---------------------------------------------------------
 * @author : doctor.yang
 * @describe :
 *    用于记录某个设备（通过 MAC 地址唯一标识）在系统中的
 *    “历史连接记录”，包括：
 *        - 当前设备的 MAC 地址；
 *        - 历史连接数量；
 *        - 历史连接的客户端列表（可能是 IP、通道ID等）。
 * @date : 2020-06-08 20:58:08
 *
 * 【背景说明】
 * 在基于 Netty 的物联网系统中，一个设备（如换电柜）可能会在不同时间点、
 * 通过不同的网络通道（Channel）连接到服务器。
 * 为了方便追踪该设备过去的所有连接记录，系统会在内存或数据库中维护一份
 * 历史连接对象（HistoryClient）。
 *
 * 例如：
 *    MAC = "A4:B8:05:1C:2F:3D"
 *    clients = ["/192.168.1.5:60012", "/192.168.1.8:60024"]
 * 表示该设备曾经通过这两个 TCP 通道连接过服务器。
 */
public class HistoryClient {

    // -------------------------------
    // 一、字段定义（成员变量）
    // -------------------------------

    private String mac;
    // 设备唯一标识（MAC 地址）。
    // 通常是设备的硬件地址，用于唯一标识一个物理设备。
    // 示例： "A4:B8:05:1C:2F:3D"
    // 服务器端通过此值可判断是哪个设备的连接历史。

    private Integer size;
    // 连接数量。
    // 表示该设备曾经连接过服务器的次数，或者当前 clients 列表的大小。
    // 在应用层一般与 clients.size() 一致，可用于快速统计。

    private List<String> clients = new ArrayList<>();
    // 历史客户端连接信息列表。
    // 每个元素通常代表一个客户端连接通道的字符串形式，
    // 比如：
    //    "/192.168.1.5:60012"
    //    "/192.168.1.8:60024"
    // 这些信息由 Netty Channel 的 remoteAddress() 转换而来。


    // -------------------------------
    // 二、Getter 与 Setter 方法
    // -------------------------------

    /**
     * 获取设备 MAC 地址
     * @return 设备唯一标识（MAC 地址）
     */
    public String getMac() {
        return mac;
    }

    /**
     * 设置设备 MAC 地址
     * @param mac 唯一标识（MAC 地址）
     */
    public void setMac(String mac) {
        this.mac = mac;
    }

    /**
     * 获取历史连接数量
     * @return Integer 历史连接数量
     */
    public Integer getSize() {
        return size;
    }

    /**
     * 设置历史连接数量
     * @param size 连接数量
     */
    public void setSize(Integer size) {
        this.size = size;
    }

    /**
     * 获取历史连接列表
     * @return List<String> 历史客户端列表
     */
    public List<String> getClients() {
        return clients;
    }

    /**
     * 设置历史连接列表
     * @param clients 历史客户端集合
     */
    public void setClients(List<String> clients) {
        this.clients = clients;
    }

    // -------------------------------
    // 三、辅助方法
    // -------------------------------

    /**
     * 向历史客户端列表中添加一个新客户端连接记录。
     * @param client 新的客户端连接标识（如 IP 或通道ID）
     */
    public void addClient(String client) {
        // 在调用该方法时，会把当前设备新产生的连接记录加入 clients 列表。
        // 示例：
        //   addClient("/192.168.1.8:60024");
        //   表示设备新连接上服务器后，保存此连接信息。
        this.clients.add(client);
    }
}
