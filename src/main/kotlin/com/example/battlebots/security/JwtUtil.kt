package com.example.battlebots.security

import com.example.battlebots.model.TipoUsuario
import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*
import javax.crypto.SecretKey

/**
 * Utilitário para geração e validação de tokens JWT
 */
@Component
class JwtUtil(
    @Value("\${jwt.secret}") private val secret: String,
    @Value("\${jwt.expiration}") private val expiration: Long
) {

    private val key: SecretKey by lazy {
        Keys.hmacShaKeyFor(secret.toByteArray())
    }

    /**
     * Gera um token JWT para o usuário
     * 🔑 CORREÇÃO: Adicionado o parâmetro 'userId: Long'
     */
    fun generateToken(email: String, tipoUsuario: TipoUsuario, userId: Long): String {
        val now = Date()
        val expiryDate = Date(now.time + expiration)

        return Jwts.builder()
            .subject(email)
            // Adicionado o ID do usuário como uma claim
            .claim("userId", userId)
            .claim("tipo", tipoUsuario.name)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(key)
            .compact()
    }

    /**
     * Extrai o email do token
     */
    fun getEmailFromToken(token: String): String? {
        return try {
            getClaims(token)?.subject
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Extrai o ID do usuário do token
     */
    fun getUserIdFromToken(token: String): Long? {
        return try {
            // Obtém o claim "userId" e o converte para Long
            getClaims(token)?.get("userId", Long::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Extrai o tipo de usuário do token
     */
    fun getTipoUsuarioFromToken(token: String): TipoUsuario? {
        return try {
            val tipoStr = getClaims(token)?.get("tipo", String::class.java)
            tipoStr?.let { TipoUsuario.valueOf(it) }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Valida o token
     */
    fun validateToken(token: String): Boolean {
        return try {
            val claims = getClaims(token)
            claims != null && !isTokenExpired(claims)
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Verifica se o token expirou
     */
    private fun isTokenExpired(claims: Claims): Boolean {
        return claims.expiration.before(Date())
    }

    /**
     * Extrai os claims do token
     */
    private fun getClaims(token: String): Claims? {
        return try {
            Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
        } catch (e: Exception) {
            null
        }
    }
}