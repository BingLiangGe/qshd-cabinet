package com.gizwits.lease.controller;

// ============================= 导入依赖包 =============================

import com.baomidou.mybatisplus.mapper.EntityWrapper;
// MyBatis-Plus 的查询条件封装器，用于动态拼接 SQL 条件

import com.gizwits.lease.cabinet.enums.Cabinet2LogFrom;
// 日志来源枚举（例如：来自柜子/来自服务器）

import com.gizwits.lease.cabinet.enums.Cabinet2LogType;
// 日志类型枚举（例如：状态日志、异常日志、其他日志）

import com.gizwits.lease.cabinet2.log.entity.Cabinet2Log;
// 柜子日志实体类（存储日志数据）

import com.gizwits.lease.cabinet2.log.entity.CabinetHost;
// 柜子主机信息实体类

import com.gizwits.lease.cabinet2.log.entity.CabinetOffLog;
// 柜子离线日志实体类（记录设备离线时间）

import com.gizwits.lease.cabinet2.log.service.Cabinet2LogService;
// 柜子日志表对应的 Service 服务，用于插入日志

import com.gizwits.lease.cabinet2log.dao.CabinetHostDao;
// 柜子主机表的 DAO 层，用于查询柜子信息

import com.gizwits.lease.cabinet2log.dao.CabinetOffLogDao;
// 柜子离线日志表 DAO 层，用于查询离线时间

import com.gizwits.lease.redis.RedisService;
// Redis 服务类，提供从缓存中获取柜子主机地址的功能

import com.gizwits.lease.util.HttpUtil;
// HTTP 工具类，用于发送 HTTP 请求

import com.gizwits.lease.util.Tools;
// 通用工具类（判空、字符串处理等）

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
// 日志记录框架

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
// Spring MVC 注解相关导入

import java.text.SimpleDateFormat;
import java.util.*;
// Java 基础工具类导入（时间、集合等）

/**
 * @author : doctor.yang
 * @describe : 柜子控制器（提供柜子相关接口：查询主机、上传日志、查询状态、远程关闭）
 * @date : 2020-07-07 16:28:40
 */
@RestController  // 声明该类为 REST 控制器，返回结果为 JSON
@RequestMapping("/cabinet")  // 控制器基础路径为 /cabinet
public class CabinetController {

    private static final Logger logger = LoggerFactory.getLogger(CabinetController.class);
    // 定义日志记录器，用于打印日志信息

    @Autowired
    private RedisService redisService;
    // 注入 RedisService，用于通过 MAC 地址获取柜子的主机 IP 地址

    @Autowired
    private Cabinet2LogService cabinet2LogService;
    // 注入柜子日志服务类，用于保存柜子日志记录

    @Autowired
    private CabinetOffLogDao cabinetOffLogDao;
    // 注入 DAO：用于查询柜子离线日志

    @Autowired
    private CabinetHostDao cabinetHostDao;
    // 注入 DAO：用于查询柜子主机信息

    // ============================= 1. 查询所有柜子主机 =============================
    @GetMapping("/host")
    public List<CabinetHost> getHosts() {

        // 创建 MyBatis-Plus 查询条件构造器
        EntityWrapper<CabinetHost> entityWrapper = new EntityWrapper<>();
        entityWrapper.eq("status", 0);       // 条件：状态字段 = 0（表示在线/启用）
        entityWrapper.orderBy("id", true);   // 按 ID 正序排序

        // 查询主机列表
        List<CabinetHost> hosts = cabinetHostDao.selectList(entityWrapper);

        // 返回结果（Spring Boot 会自动转换成 JSON）
        return hosts;
    }

    // ============================= 2. 柜子上传日志 =============================
    @PostMapping("/upload/log/{mac}")
    public Map<String, String> uploadLog(@PathVariable("mac") String mac, @RequestBody String bodyStr) {

        // 打印日志信息，包含柜子的 MAC 和上传的日志内容
        logger.info("uplod log|mac={}|body={}", mac, bodyStr);

        // 创建日志对象
        Cabinet2Log cabinet2Log = new Cabinet2Log();
        cabinet2Log.setCabinetMac(mac);                            // 设置柜子 MAC
        cabinet2Log.setCtx(bodyStr);                               // 设置日志内容
        cabinet2Log.setCtime(new Date());                          // 设置创建时间
        cabinet2Log.setMsgType(700);                               // 自定义消息类型（700表示上传日志）
        cabinet2Log.setType(Cabinet2LogType.OTHER_LOG.getType());  // 设置日志类型为“其他日志”
        cabinet2Log.setFromType(Cabinet2LogFrom.FROM_CABINET.getFrom()); // 来源：柜子端

        // 插入日志到数据库
        cabinet2LogService.insert(cabinet2Log);

        // 构造响应结果
        Map<String, String> result = new HashMap<>();
        result.put("code", "successful");

        // 返回响应
        return result;
    }

    // ============================= 3. 查询柜子状态 =============================
    @GetMapping("/status/{mac}")
    public Map<String, String> getStatus(@PathVariable("mac") String mac) {

        logger.info("status|mac={}", mac);

        Map<String, String> result = new HashMap<>();
        try {
            Cabinet2Log cabinet2Log = new Cabinet2Log(); // 新建日志对象，用于记录本次状态查询
            String hostAddress = redisService.getCabinet2HostAddress(mac); // 从 Redis 获取柜子主机地址

            if (Objects.nonNull(hostAddress)) {
                // 若 Redis 中存在主机地址，则柜子在线
                result.put("status", "on");
                cabinet2Log.setCtx("查询柜子状态信息|status=在线");
            } else {
                // 若 Redis 无记录，则柜子离线
                result.put("status", "off");
                cabinet2Log.setCtx("查询柜子状态信息|status=离线");

                // 查询最近一次离线记录（按时间倒序取 1 条）
                EntityWrapper<CabinetOffLog> entityWrapper = new EntityWrapper<>();
                entityWrapper.eq("mac", mac);
                entityWrapper.orderBy("create_time", false);
                entityWrapper.last("limit 1");

                List<CabinetOffLog> cabinetOffLogList = cabinetOffLogDao.selectList(entityWrapper);

                if (Objects.nonNull(cabinetOffLogList) && !cabinetOffLogList.isEmpty()) {
                    // 格式化时间
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    CabinetOffLog cabinetOffLog = cabinetOffLogList.get(0);
                    // 将离线时间写入返回结果
                    result.put("off_time", simpleDateFormat.format(cabinetOffLog.getCreateTime()));
                    result.put("off_time_long", String.valueOf(cabinetOffLog.getCreateTime().getTime()));
                }
            }

            // 写入日志表（记录查询行为）
            cabinet2Log.setCabinetMac(mac);
            cabinet2Log.setCtime(new Date());
            cabinet2Log.setMsgType(600);
            cabinet2Log.setType(Cabinet2LogType.OTHER_LOG.getType());
            cabinet2Log.setFromType(Cabinet2LogFrom.FROM_SERVER.getFrom()); // 来源为服务端
            cabinet2LogService.insert(cabinet2Log);

        } catch (Exception e) {
            // 异常捕获与日志记录
            logger.error(e.getMessage(), e);
            result.put("status", "error");
            result.put("error", e.getMessage());
        }

        return result;
    }

    // ============================= 4. 远程关闭柜子 =============================
    @GetMapping("/close/{mac}")
    public Map<String, String> close(@PathVariable("mac") String mac) {

        logger.info("close|mac={}", mac);

        Map<String, String> result = new HashMap<>();
        try {
            // 从 Redis 获取柜子的主机地址
            String hostAddress = redisService.getCabinet2HostAddress(mac);

            // 若地址不为空，拼接远程关闭接口
            if (Tools.isNotEmpty(hostAddress)) {
                hostAddress = "http://" + hostAddress + "/app/android/reset/" + mac;
                logger.info("close|url={}", hostAddress);

                // 调用 HTTP GET 请求通知主机关闭柜子
                String resp = HttpUtil.get(hostAddress);
                logger.info("result={}", resp);
            }

            // 返回成功结果
            result.put("code", "successful");

        } catch (Exception e) {
            // 捕获异常
            logger.error(e.getMessage(), e);
            result.put("code", "fail");
            result.put("error", e.getMessage());
        }

        return result;
    }
}
