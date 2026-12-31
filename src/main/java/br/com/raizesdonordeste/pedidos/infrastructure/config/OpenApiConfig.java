package br.com.raizesdonordeste.pedidos.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Raízes do Nordeste - Pedidos API")
                        .version("v1")
                        .description("API de pedidos multicanal, transições de status e pagamento (Mock)"));
    }
}