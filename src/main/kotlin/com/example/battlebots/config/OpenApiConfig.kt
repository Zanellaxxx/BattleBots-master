package com.example.battlebots.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.servers.Server
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Configuracao do OpenAPI/Swagger para documentacao automatica da API.
 *
 * Acesse a documentacao em:
 * - Swagger UI: http://localhost:8080/swagger-ui.html
 * - OpenAPI JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
class OpenApiConfig {

    @Bean
    fun customOpenAPI(): OpenAPI {
        // Define o esquema de seguranca JWT
        val securitySchemeName = "bearerAuth"

        return OpenAPI()
            .info(
                Info()
                    .title("BattleBots API")
                    .description("""
                        API para gerenciamento de competicoes de robos de combate.

                        ## Funcionalidades:
                        - Gerenciamento de robos e categorias
                        - Eventos e inscricoes de competidores
                        - Sistema de lutas e placares
                        - Venda de ingressos
                        - Autenticacao JWT

                        ## Autenticacao:
                        Para usar endpoints protegidos:
                        1. Faca login em `/api/auth/login`
                        2. Copie o token JWT retornado
                        3. Clique em "Authorize" e cole: `Bearer <seu-token>`

                        ## Tipos de Usuario:
                        - **Competidor**: Pode gerenciar seus proprios robos e inscricoes
                        - **Administrador**: Acesso total ao sistema
                    """.trimIndent())
                    .version("1.0.0")
                    .contact(
                        Contact()
                            .name("Equipe BattleBots")
                            .email("contato@battlebots.com")
                    )
                    .license(
                        License()
                            .name("MIT License")
                            .url("https://opensource.org/licenses/MIT")
                    )
            )
            .servers(
                listOf(
                    Server()
                        .url("http://localhost:8080")
                        .description("Servidor Local"),
                    Server()
                        .url("https://api.battlebots.com")
                        .description("Servidor de Producao")
                )
            )
            .components(
                Components()
                    .addSecuritySchemes(
                        securitySchemeName,
                        SecurityScheme()
                            .name(securitySchemeName)
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("bearer")
                            .bearerFormat("JWT")
                            .description("Token JWT obtido no endpoint de login")
                    )
            )
            .addSecurityItem(
                SecurityRequirement().addList(securitySchemeName)
            )
    }
}
