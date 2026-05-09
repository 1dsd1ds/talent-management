package cn.edu.zjut.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ai.qwen")
public class QwenConfig {
    private boolean enabled;
    private String apiKey;
    private String model;
    private String apiUrl;
    private double temperature;
    private int maxTokens;
}