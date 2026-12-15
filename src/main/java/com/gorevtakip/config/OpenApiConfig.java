package com.gorevtakip.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger sayfasının başlığı ve açıklaması. */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gorevTakipOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Görev Takip API")
                .version("1.0.0")
                .description("Spring Boot ile geliştirilmiş basit görev takip sistemi (sadece backend)."));
    }
}
