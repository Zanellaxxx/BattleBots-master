package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.service.AuthService
import com.example.battlebots.service.UsuarioService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

/**
 * Controller para autenticação e operações de usuários
 * Endpoints públicos (não requerem autenticação) e protegidos.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["http://localhost:5173"])
@Tag(
    name = "Autenticação",
    description = "Endpoints de autenticação, login e registro de usuários (Competidores e Administradores)"
)
class AuthController(
    private val authService: AuthService,
    private val usuarioService: UsuarioService
) {

    /**
     * POST /api/auth/login
     * Realiza login e retorna token JWT
     */
    @PostMapping("/login")
    @Operation(
        summary = "Login de usuário",
        description = "Autentica um usuário (Competidor ou Administrador) e retorna um token JWT válido por 1 hora."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            SwaggerApiResponse(responseCode = "401", description = "Email ou senha inválidos")
        ]
    )
    fun login(
        @Parameter(description = "Credenciais de login (email e senha)")
        @RequestBody request: LoginRequest
    ): ResponseEntity<ApiResponse<LoginResponse>> {
        return try {
            val response = authService.login(request)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Login realizado com sucesso",
                data = response
            ))
        } catch (e: IllegalArgumentException) {
            // Se o login falhar por email/senha inválidos
            ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse(
                success = false,
                message = e.message
            ))
        }
    }

    /**
     * POST /api/auth/register-competidor
     * Registra um novo competidor
     */
    @PostMapping("/register-competidor")
    fun registerCompetidor(@RequestBody request: RegisterCompetidorRequest): ResponseEntity<ApiResponse<CompetidorResponse>> {
        return try {
            val response = authService.registerCompetidor(request)
            ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(
                success = true,
                message = "Competidor registrado com sucesso",
                data = response
            ))
        } catch (e: IllegalArgumentException) {
            // Se o registro falhar por dados inválidos ou usuário já existente
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        }
    }

    /**
     * POST /api/auth/register-administrador
     * Registra um novo administrador
     */
    @PostMapping("/register-administrador")
    fun registerAdministrador(@RequestBody request: RegisterAdminRequest): ResponseEntity<ApiResponse<UsuarioResponse>> {
        return try {
            val response = authService.registerAdministrador(request)
            ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(
                success = true,
                message = "Administrador registrado com sucesso",
                data = response
            ))
        } catch (e: IllegalArgumentException) {
            // Se o registro falhar por dados inválidos ou usuário já existente
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        }
    }

    /**
     * GET /api/auth/me
     * Retorna os dados do usuário atualmente autenticado (requer JWT).
     * Esta função testa se o seu JWTFilter e SecurityContextHolder estão funcionando.
     */
    @GetMapping("/me")
    fun getUsuarioLogado(authentication: Authentication): ResponseEntity<ApiResponse<UsuarioResponse>> {
        // authentication.name é o Principal (o email) extraído do JWT
        val email = authentication.name

        return try {
            val usuarioResponse = usuarioService.getUsuarioByEmail(email)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Dados do usuário autenticado",
                data = usuarioResponse
            ))
        } catch (e: Exception) {
            // Captura qualquer erro na busca, embora o token seja válido
            ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse(
                success = false,
                message = "Erro interno ao buscar dados do usuário: ${e.message}"
            ))
        }
    }
}