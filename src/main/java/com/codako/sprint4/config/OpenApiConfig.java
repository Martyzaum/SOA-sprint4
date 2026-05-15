package com.codako.sprint4.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI sprint4OpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sprint 4 — SOA & Web Services API")
                        .description("API REST com autenticação JWT stateless, BCrypt e arquitetura SOLID. "
                                + "Demonstra controllers, services, repositories e testes automatizados.")
                        .version("1.0.0")
                        .contact(new Contact().name("Codako").email("dev@codako.local"))
                        .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME,
                        new SecurityScheme()
                                .name(SECURITY_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Cole aqui apenas o JWT (sem o prefixo Bearer).")));
    }
}
