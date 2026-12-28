package org.jeecg.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * ThingsBoard 连接配置类
 *
 * 【原理解释】
 * 本类通过 Spring Boot 的 @ConfigurationProperties 注解，
 * 自动将 application-dev.yml 中 "thingsboard" 前缀的配置项绑定到 Java 对象属性。
 *
 * 配置项说明：
 * - host: ThingsBoard 服务的 HTTP 地址
 * - username/password: TB 租户管理员账号，用于登录获取 JWT Token
 * - tokenExpire: Token 缓存有效期（秒），过期后自动重新登录
 * - connectTimeout/readTimeout: HTTP 请求超时设置
 *
 * 【使用方式】
 * 在其他 Spring Bean 中通过 @Autowired 注入本类即可读取配置。
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "thingsboard")
public class ThingsBoardConfig {

    /** ThingsBoard 服务地址，例如 http://localhost:9090 */
    private String host;

    /** ThingsBoard 管理员用户名（租户管理员） */
    private String username;

    /** ThingsBoard 管理员密码 */
    private String password;

    /** JWT Token 缓存过期时间（秒），默认 3600 秒 */
    private Integer tokenExpire = 3600;

    /** HTTP 连接超时时间（毫秒） */
    private Integer connectTimeout = 5000;

    /** HTTP 读取超时时间（毫秒） */
    private Integer readTimeout = 10000;
}
