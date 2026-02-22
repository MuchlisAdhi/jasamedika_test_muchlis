package com.jasamedika.hr_system.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private final String photoDir;

    public StaticResourceConfig(@Value("${app.upload.photo-dir:./uploads/photos}") String photoDir) {
        this.photoDir = photoDir;
    }

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        Path path = Paths.get(photoDir).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/photos/**").addResourceLocations(path.toUri().toString() + "/");
    }
}
