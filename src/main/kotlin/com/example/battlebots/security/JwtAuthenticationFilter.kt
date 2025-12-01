package com.example.battlebots.security

import com.example.battlebots.security.JwtUtil
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Lazy
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.UserDetailsService // <<< NOVO IMPORT AQUI!
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtUtil: JwtUtil,
    // CORREÇÃO: Injetar a INTERFACE padrão do Spring Security (UserDetailsService).
    // O Spring irá injetar o bean UserDetailsServiceImpl automaticamente.
    private val userDetailsService: UserDetailsService
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        // Lista de endpoints públicos que NÃO precisam de autenticação
        val publicEndpoints = listOf(
            "/api/auth/login",
            "/api/auth/register-competidor",
            "/api/auth/register-administrador",
            "/swagger-ui",
            "/v3/api-docs",
            "/api/publico/",
            "/api/eventos",
            "/api/lutas",
            "/api/ingressos/codigo/",
            "/api/ingressos/email/"
        )

        // Se a requisição é para um endpoint público, pula o filtro JWT
        val requestPath = request.requestURI
        if (publicEndpoints.any { requestPath.startsWith(it) }) {
            filterChain.doFilter(request, response)
            return
        }

        val header = request.getHeader("Authorization")

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response)
            return
        }

        val token = header.substring(7)

        if (!jwtUtil.validateToken(token)) {
            filterChain.doFilter(request, response)
            return
        }

        val email = jwtUtil.getEmailFromToken(token)

        if (email != null && SecurityContextHolder.getContext().authentication == null) {

            // O método loadUserByUsername é definido na interface UserDetailsService.
            val userDetails = userDetailsService.loadUserByUsername(email)

            val authToken = UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.authorities
            )

            authToken.details = WebAuthenticationDetailsSource().buildDetails(request)

            SecurityContextHolder.getContext().authentication = authToken
        }

        filterChain.doFilter(request, response)
    }
}