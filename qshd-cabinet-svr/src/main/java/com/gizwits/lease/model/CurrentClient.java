package com.gizwits.lease.model;
// 声明当前类所在的包路径。包（package）是 Java 中用于组织类文件的机制。
// “com.gizwits.lease.model” 表示这个类属于 “设备租赁系统（lease）” 模块中的 “model（模型层）”。
// 一般来说，model 层用于放置数据模型（即 JavaBean 或 POJO 类），用于封装业务数据。


/**
 * 当前客户端连接信息模型类
 * --------------------------------------------------
 * @author : doctor.yang
 * @describe :
 *    用于表示当前连接的客户端（比如一个换电柜或设备）信息。
 *    主要包含两个核心属性：
 *        1. mac（设备唯一标识）
 *        2. client（客户端标识或通道信息）
 * @date : 2020-06-08 21:00:51
 *
 * 【设计背景】
 * 在物联网系统中，服务器通常会与多个设备保持 TCP 连接，
 * 每个设备会通过 MAC 地址或唯一标识区分不同的连接。
 * 此类用于封装某个当前在线设备的连接信息，
 * 并在控制器或服务层中统一管理。
 */
public class CurrentClient {  // 定义一个公共类（public class），类名为 CurrentClient。

    // -------------------------------
    // 一、字段定义（成员变量）
    // -------------------------------

    private String mac;
    // 字段1：mac
    // 作用：表示当前客户端（设备）的唯一物理地址（MAC 地址）。
    // 通常形如 "A4:B8:05:1C:2F:3D"，在物联网设备中用于唯一标识设备身份。
    // 在服务器端，这个字段用于与设备的 TCP 通道（Channel）进行绑定。

    private String client;
    // 字段2：client
    // 作用：表示客户端连接的标识信息（可以是 Netty 的 Channel ID、客户端 IP 地址或 Session ID 等）。
    // 在某些实现中，它代表当前设备在服务器端的连接通道字符串形式。
    // 比如 “/192.168.0.10:60012” 表示该设备的 TCP 连接来源。

    // -------------------------------
    // 二、Getter 与 Setter 方法
    // -------------------------------

    /**
     * 获取当前客户端的 MAC 地址
     * @return String 当前客户端的唯一标识（MAC）
     */
    public String getMac() {
        // Getter 方法：返回成员变量 mac 的值
        // 调用此方法可以获取该对象中存储的设备 MAC 地址。
        return mac;
    }

    /**
     * 设置当前客户端的 MAC 地址
     * @param mac 设备的唯一物理地址（如 A4:B8:05:1C:2F:3D）
     */
    public void setMac(String mac) {
        // Setter 方法：将外部传入的 MAC 地址赋值给当前对象的 mac 字段。
        // 一般用于数据反序列化或从数据库读取后封装。
        this.mac = mac;
    }

    /**
     * 获取客户端连接信息
     * @return String 客户端连接标识，如 IP 或通道ID
     */
    public String getClient() {
        // Getter 方法：返回 client 属性。
        // 可以在业务逻辑中用于查询或显示设备当前连接的通道信息。
        return client;
    }

    /**
     * 设置客户端连接信息
     * @param client 客户端连接标识（可为 IP 地址、通道ID等）
     */
    public void setClient(String client) {
        // Setter 方法：为当前对象设置连接标识信息。
        // 比如在 Netty 服务器初始化时，会将 Channel 信息封装到该字段。
        this.client = client;
    }
}
