package com.stackup.stackup.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // uploads 폴더 설정
        String uploadPath = Paths.get("uploads").toAbsolutePath().toUri().toString();

        // hireImages 경로 설정
        registry.addResourceHandler("/uploads/**","/hireImages/**")
                .addResourceLocations(uploadPath)
                .addResourceLocations("classpath:/static/hireImages/");

        // images 경로 설정
        registry.addResourceHandler("/lectureimg/**")
                .addResourceLocations(uploadPath + "lectureimg/");

        registry.addResourceHandler("/video/**")
                .addResourceLocations(uploadPath + "video/");
    }
}
