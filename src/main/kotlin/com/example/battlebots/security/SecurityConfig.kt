package com.example.battlebots.security

import com.example.battlebots.service.UserDetailsServiceImpl
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity
import org.springframework.security.authentication.dao.DaoAuthenticationProvider
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@Configuration
@EnableMethodSecurity
class SecurityConfig(
    private val jwtFilter: JwtAuthenticationFilter,
    private val userDetailsService: UserDetailsServiceImpl
) {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {

        http.csrf { it.disable() }

        http.cors { cors ->
            cors.configurationSource(corsConfigurationSource())
        }

        http.sessionManagement {
            it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        }

        http.authorizeHttpRequests {
            it
                // 🔑 CORREÇÃO CRÍTICA: Permite acesso a todos os endpoints sob /api/auth/
                // O uso de `/**` garante que /login, /register-competidor e /register-administrador
                // sejam acessíveis por usuários anônimos, resolvendo o 403.
                .requestMatchers("/api/auth/**").permitAll()

                // 📚 Swagger/OpenAPI - Documentação pública da API
                .requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-ui.html"
                ).permitAll()

                // 🏆 Endpoints públicos do placar (scoreboard)
                .requestMatchers("/api/publico/**").permitAll()

                // TUDO o resto precisa de token
                .anyRequest().authenticated()
        }

        // Adicionar o AuthenticationProvider aqui (implícito) ou explicitamente no authenticationManager
        http.authenticationProvider(authenticationProvider())

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }

    @Bean
    fun passwordEncoder(): PasswordEncoder = BCryptPasswordEncoder()

    // NOVO BEAN: Define o provedor de autenticação com o UserDetailsService
    @Bean
    fun authenticationProvider(): DaoAuthenticationProvider {
        val authProvider = DaoAuthenticationProvider()
        authProvider.setUserDetailsService(userDetailsService)
        authProvider.setPasswordEncoder(passwordEncoder())
        return authProvider
    }

    @Bean
    fun authenticationManager(config: AuthenticationConfiguration): AuthenticationManager {
        // O Spring Security irá automaticamente usar o AuthenticationProvider que definimos
        return config.authenticationManager
    }

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val configuration = CorsConfiguration()

        // Permite requisições do frontend (localhost e produção)
        // Usando allowedOriginPatterns para suportar wildcards com credentials
        configuration.allowedOriginPatterns = listOf(
            "http://localhost:*",
            "https://localhost:*",
            "http://*.railway.app",
            "https://*.railway.app",
            "https://battlebotsapi-production.up.railway.app",
            "http://*:3000",  // Qualquer domínio na porta 3000
            "https://*:3000"
        )

        // Permite todos os métodos HTTP
        configuration.allowedMethods = listOf(
            "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        )

        // Permite todos os headers necessários
        configuration.allowedHeaders = listOf(
            "*"  // Permite todos os headers
        )

        // Permite envio de credenciais (cookies, authorization headers)
        configuration.allowCredentials = true

        // Expõe o header Authorization nas respostas
        configuration.exposedHeaders = listOf("Authorization")

        // Tempo de cache da configuração CORS (1 hora)
        configuration.maxAge = 3600L

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", configuration)

        return source
    }
}