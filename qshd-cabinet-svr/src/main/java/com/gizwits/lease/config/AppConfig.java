package com.gizwits.lease.config;

import org.springframework.boot.SpringBootConfiguration;

/**
 * 应用程序的配置类（AppConfig）
 *
 * @author : doctor.yang
 * @describe : 用于定义应用级别的全局配置（可在此处添加 Bean、配置类、常量等）
 * @date : 2020-05-21 21:22:10
 */
@SpringBootConfiguration
public class AppConfig {

    /*
     * 当前类虽然是空的，但它的存在通常表示：
     * 1. 系统预留了一个统一的配置入口；
     * 2. 未来可以在这里添加一些 @Bean 方法或全局配置；
     * 3. 让 Spring Boot 自动识别这是一个“配置类”，并将其加载到应用上下文中；
     * 4. 可以在此定义项目启动时需要初始化的资源、拦截器、转换器、过滤器等。
     */

}
