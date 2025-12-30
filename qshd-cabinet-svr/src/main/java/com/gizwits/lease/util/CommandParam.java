package com.gizwits.lease.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2020-06-05 15:13:01
 */
public final class CommandParam {

    private static final Logger logger = LoggerFactory.getLogger(CommandParam.class);

    private static final String HOST_IP = "ip";

    private static final String HTTP_PORT = "server.port";

    private static final String TCP_PORT = "netty.port";

    public static String getHostIp() {

        String ip = System.getProperty(HOST_IP);
        logger.info("host ip = {}", ip);

        return ip;
    }

    public static Integer getHttpPort() {

        String httpPort = System.getProperty(HTTP_PORT);
        logger.info("http port = {}", httpPort);

        return Integer.valueOf(httpPort);
    }

    public static Integer getTcpPort() {

        String tcpPort = System.getProperty(TCP_PORT);
        logger.info("tcp port = {}", tcpPort);

        return Integer.valueOf(tcpPort);
    }
}
