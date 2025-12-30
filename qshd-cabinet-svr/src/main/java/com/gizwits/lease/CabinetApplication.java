package com.gizwits.lease;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 系统启动入口类
 *
 * 这是整个 Spring Boot 应用程序的主类。
 *
 * 主要作用：
 * 1. 启动 Spring Boot 内嵌的应用服务器（如 Tomcat）。
 * 2. 自动加载配置文件（application.yml / application.properties）。
 * 3. 自动扫描指定包路径下的组件（Controller、Service、Component、Configuration等）。
 * 4. 注册 MyBatis 的 Mapper 接口（通过 @MapperScan 指定扫描路径）。
 */
@SpringBootApplication(scanBasePackages = { "com.gizwits" })
@MapperScan(basePackages = { "com.gizwits.lease.*.dao" })
public class CabinetApplication {

    /**
     * 主方法（main），是 Java 应用程序的入口点。
     *
     * Spring Boot 应用启动时：
     * 1. 调用 SpringApplication.run() 启动整个 Spring Boot 环境；
     * 2. 自动创建 Spring 容器（ApplicationContext）；
     * 3. 加载所有被 @Component、@Service、@Repository、@Controller、@RestController
     *    标注的类；
     * 4. 初始化配置文件（application.yml / bootstrap.yml）；
     * 5. 启动内嵌的 Tomcat（默认端口 8080）；
     * 6. 输出启动日志（Spring、Tomcat、MyBatis 等）。
     */
    public static void main(String[] args) {
        // SpringApplication 是 Spring Boot 的启动引导类
        // run() 方法会启动整个 Spring Boot 容器与内嵌服务器
        SpringApplication.run(CabinetApplication.class, args);
    }

}
