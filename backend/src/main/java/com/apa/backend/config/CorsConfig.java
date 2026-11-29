package com.apa.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** CORS: allow all origins by default (swap to the explicit list to lock down). */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/api/**")
                // Lock-down option — explicit local origins:
                // .allowedOrigins("http://localhost:5173", "http://localhost:4173")
                // Default — allow any origin. Must use allowedOriginPatterns (not
                // allowedOrigins("*")) because allowCredentials(true) forbids the "*" literal.
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
