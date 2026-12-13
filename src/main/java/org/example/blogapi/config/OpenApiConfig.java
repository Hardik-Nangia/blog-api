package org.example.blogapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI blogApiInfo() {
        return new OpenAPI().info(new Info()
                .title("Personal Blogging Platform API")
                .version("1.0.0")
                .description("REST API for managing blog articles and tags, "
                        + "with filtering, pagination and sorting.")
                .contact(new Contact().name("Your Name").email("you@example.com")));
    }
}
