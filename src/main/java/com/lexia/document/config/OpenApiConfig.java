package com.lexia.document.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3.1 configuration for LexIA Document Management Service.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LexIA - Legal Document Service API")
                        .description("Microservice responsible for registering, cataloging, managing, and tracking legal documents within the LexIA AI platform.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("LexIA Development Team")
                                .email("engineering@lexia.com")
                                .url("https://lexia.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
