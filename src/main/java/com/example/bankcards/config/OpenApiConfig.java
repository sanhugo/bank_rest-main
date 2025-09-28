package com.example.bankcards.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@OpenAPIDefinition(
        info = @Info(
                title = "Bank Card System API",
                description = "API системы обслуживания банковских карт",
                version = "1.0.0",
                contact = @Contact(
                        name = "Alexandr Cherentsov",
                        email = "sanhugo4u@hotmail.com"
                )
        ),
        security = @SecurityRequirement(name = "JWT")
)
@SecurityScheme(
        name = "JWT",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
@Configuration
public class OpenApiConfig {

    /**
     * Экспорт полного OpenAPI YAML через HTTP запрос к /v3/api-docs.yaml
     * Работает для springdoc v2.8.6 и Java 20+
     */
    @Bean
    public ApplicationRunner exportOpenApi() {
        return args -> {
            // URL локального эндпоинта springdoc
            String urlString = "http://localhost:8080/v3/api-docs.yaml";

            // Путь для сохранения файла
            Path output = Path.of("docs/openapi.yaml");
            Files.createDirectories(output.getParent());

            System.out.println("🌐 Fetching OpenAPI schema from " + urlString);

            // Используем URI + toURL() вместо deprecated конструктора URL(String)
            try (InputStream in = java.net.URI.create(urlString).toURL().openStream()) {
                Files.copy(in, output, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            System.out.println("✅ OpenAPI schema saved to " + output.toAbsolutePath());
        };
    }
}