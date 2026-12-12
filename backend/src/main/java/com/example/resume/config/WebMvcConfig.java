package com.example.resume.config;

import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
   @Value("${app.upload.dir}")
   private String uploadDir;
   @Value("${app.upload.url-prefix}")
   private String urlPrefix;

   public void addResourceHandlers(ResourceHandlerRegistry registry) {
      String absolutePath = Paths.get(this.uploadDir).toAbsolutePath().normalize().toString();
      registry.addResourceHandler(new String[]{this.urlPrefix + "/**"}).addResourceLocations(new String[]{"file:" + absolutePath + "/"});
   }
}
