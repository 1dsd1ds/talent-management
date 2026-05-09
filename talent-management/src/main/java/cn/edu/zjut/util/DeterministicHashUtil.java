package cn.edu.zjut.util;

import cn.edu.zjut.security.config.JwtConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * 确定性哈希工具：使用 HMAC-SHA256(pepper) 生成可重复的不可逆摘要
 * 用于员工档案的身份证号、手机号去重
 */
@Component
public class DeterministicHashUtil {

    private final JwtConfig jwtConfig;
    private byte[] pepperBytes;

    public DeterministicHashUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    @PostConstruct
    public void init() {
        // 直接复用 JWT secret 作为 pepper；生产中建议独立配置
        this.pepperBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
    }

    public String hmacSha256(String input) {
        if (input == null) return null;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(pepperBytes, "HmacSHA256"));
            byte[] out = mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
            // 转 hex
            StringBuilder sb = new StringBuilder(out.length * 2);
            for (byte b : out) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("生成哈希失败", e);
        }
    }

    public String hashIdCard(String idCard) { return hmacSha256(idCard); }
    public String hashPhone(String phone) { return hmacSha256(phone); }
}

