package com.atlas.atlas.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI atlasOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Atlas API")
                        .description("API REST para controle de estoque: produtos, categorias, "
                                + "movimentações de estoque e alerta de estoque baixo.")
                        .version("1.0.0"));
    }
}
