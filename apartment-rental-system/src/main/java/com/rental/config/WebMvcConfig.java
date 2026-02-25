package com.rental.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 1. 获取 files 文件夹的绝对路径
        String path = Paths.get(System.getProperty("user.dir"), "files").toAbsolutePath().toString();

        // 2. 处理 Windows 下的反斜杠问题，并加上 file: 前缀
        // 最终效果类似：file:///E:/Projects/apartment-rental-system/files/
        String resourcePath = "file:///" + path.replace("\\", "/") + "/";

        // 3. 配置映射
        registry.addResourceHandler("/images/**")
                .addResourceLocations(resourcePath);

        System.out.println("静态资源映射路径: " + resourcePath); // 你可以在控制台看到这个打印
    }
}