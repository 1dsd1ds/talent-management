package cn.edu.zjut.security.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * JWT密钥
     * 注意：生产环境应该使用安全的随机字符串，不要使用默认值
     */
    private String secret = "talent-management-secret-key-2024-change-this-in-production";

    /**
     * JWT过期时间（毫秒）
     * 默认24小时：24 * 60 * 60 * 1000 = 86400000
     */
    private Long expiration = 86400000L;

    /**
     * Token在HTTP头中的字段名
     */
    private String tokenHeader = "Authorization";

    /**
     * Token前缀
     */
    private String tokenPrefix = "Bearer ";

    /**
     * 刷新Token的过期时间（毫秒）
     * 默认7天：7 * 24 * 60 * 60 * 1000 = 604800000
     */
    private Long refreshExpiration = 604800000L;

    /**
     * 是否开启Token刷新功能
     */
    private Boolean enableRefreshToken = true;

    /**
     * 是否允许多设备同时登录
     */
    private Boolean allowMultiDeviceLogin = true;

    /**
     * Token颁发者
     */
    private String issuer = "talent-management-system";

    /**
     * Token接收者
     */
    private String audience = "talent-management-client";
}