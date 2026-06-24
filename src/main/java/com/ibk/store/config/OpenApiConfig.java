package com.ibk.store.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI storeOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Store Orders API")
                .version("v1")
                .description("API reactiva para administrar productos y confirmar pedidos con control de stock concurrente.")
                .license(new License().name("MIT")));
    }
}
