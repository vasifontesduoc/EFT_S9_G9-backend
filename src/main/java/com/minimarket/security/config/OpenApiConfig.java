package com.minimarket.security.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                .info(new Info()

                        .title("MiniMarket Plus API")

                        .version("1.0")

                        .description("""
                                API REST desarrollada para la gestión del sistema MiniMarket Plus.

                                Permite administrar:
                                - Usuarios
                                - Productos
                                - Categorías
                                - Carrito
                                - Inventario
                                - Ventas
                                - Detalle de ventas
                                """)

                        .contact(new Contact()

                                .name("Equipo G9")

                                .email("grupo9@duocuc.cl"))

                        .license(new License()

                                .name("Duoc UC")
                                .url("https://www.duoc.cl")));
    }
}