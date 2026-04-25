package com.kgi.account.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS 配置
 * 對應 .NET Core 的 CORS 政策設定
 * 允許所有來源、方法和標頭的跨域請求
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")           // 允許所有來源
                .allowedMethods("*")           // 允許所有 HTTP 方法
                .allowedHeaders("*");          // 允許所有標頭
    }
}
