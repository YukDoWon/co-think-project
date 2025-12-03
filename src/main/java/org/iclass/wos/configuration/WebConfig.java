package org.iclass.wos.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${file.upload.directory:uploads}")
    private String uploadDir;
    
    // Nonnull 어노테이션을 명시함으로써 
    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
    // 루트 경로(/)를 /main으로 리다이렉트하는 설정 추가
    @Override
    public void addViewControllers(@NonNull ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "main");
        registry.addViewController("/main").setViewName("main");
        registry.addViewController("/main/regist").setViewName("regist");
        registry.addViewController("/main/code").setViewName("compiler");
        registry.addViewController("/main/admin").setViewName("admin");

    }
    
}