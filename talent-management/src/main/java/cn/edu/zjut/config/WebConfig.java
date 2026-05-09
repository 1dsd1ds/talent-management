package cn.edu.zjut.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.file.upload.base-path:/tmp/uploads}")
    private String uploadBasePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //URL 映射到配置的Windows路径
        String resourceLocation = "file:" + uploadBasePath.replace("\\", "/") + "/";

        log.info("📁 配置文件上传路径映射:");
        log.info("   URL路径: /uploads/**");
        log.info("   文件系统: {}", resourceLocation);

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resourceLocation);
    }
}