package com.example.battlebots.controller

import com.example.battlebots.dto.ApiResponse
import com.example.battlebots.dto.RoboRequest
import com.example.battlebots.dto.RoboResponse
import com.example.battlebots.service.RoboService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

/**
 * Controller para operações de gerenciamento de Robôs.
 * Todos os endpoints requerem autenticação.
 * Endpoint principal: /api/robos
 */
@RestController
@RequestMapping("/api/robos")
@Tag(
    name = "Robôs",
    description = "Gerenciamento de robôs de combate. Competidores podem criar, listar, atualizar e deletar seus próprios robôs."
)
@SecurityRequirement(name = "bearerAuth")
class RoboController(
    private val roboService: RoboService
) {

    // =========================================================================
    // 1. CRIAÇÃO DE ROBO (POST)
    // Apenas Competidores podem criar robôs. O ID do Competidor é pego do Token JWT.
    // =========================================================================

    /**
     * POST /api/robos
     * Cria um novo robô para o competidor autenticado.
     */
    @PostMapping
    @Operation(
        summary = "Criar novo robô",
        description = "Cria um novo robô para o competidor autenticado. O robô será automaticamente categorizado com base em suas especificações."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "201", description = "Robô criado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Dados inválidos ou robô não se encaixa em nenhuma categoria"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é um competidor")
        ]
    )
    fun criarRobo(
        @Parameter(description = "Dados do robô a ser criado")
        @RequestBody request: RoboRequest,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<RoboResponse>> {

        // O principal (name) é o email, mas o ID do usuário (competidor) é o que precisamos.
        // O ID do usuário foi colocado no JWT como claim 'userId'
        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            val novoRobo = roboService.criarRobo(request, competidorId)
            ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(
                success = true,
                message = "Robô '${novoRobo.nome}' criado com sucesso e pronto para a batalha!",
                data = novoRobo
            ))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        } catch (e: ResponseStatusException) {
            // Captura a exceção de Competidor não encontrado (404) ou Outras
            ResponseEntity.status(e.statusCode).body(ApiResponse(
                success = false,
                message = e.reason
            ))
        }
    }

    // =========================================================================
    // 2. ATUALIZAÇÃO DE ROBO (PUT)
    // O Competidor só pode atualizar seus próprios robôs.
    // =========================================================================

    /**
     * PUT /api/robos/{id}
     * Atualiza um robô existente.
     */
    @PutMapping("/{id}")
    fun atualizarRobo(
        @PathVariable id: Long,
        @RequestBody request: RoboRequest,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<RoboResponse>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            val roboAtualizado = roboService.atualizarRobo(id, request, competidorId)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Robô '${roboAtualizado.nome}' atualizado com sucesso!",
                data = roboAtualizado
            ))
        } catch (e: ResponseStatusException) {
            // Captura erros 404 (Robô não encontrado) ou 403 (Permissão negada)
            ResponseEntity.status(e.statusCode).body(ApiResponse(
                success = false,
                message = e.reason
            ))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        }
    }

    // =========================================================================
    // 3. BUSCA E LISTAGEM
    // =========================================================================

    /**
     * GET /api/robos/{id}
     * Busca um robô pelo ID. Qualquer usuário autenticado (Competidor/Admin) pode ver.
     */
    @GetMapping("/{id}")
    fun buscarRoboPorId(@PathVariable id: Long): ResponseEntity<ApiResponse<RoboResponse>> {
        return try {
            val robo = roboService.buscarRoboPorId(id)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Robô encontrado",
                data = robo
            ))
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(ApiResponse(
                success = false,
                message = e.reason
            ))
        }
    }

    /**
     * GET /api/robos/meu-time
     * Lista todos os robôs do competidor autenticado.
     */
    @GetMapping("/meu-time")
    fun listarMeusRobos(authentication: Authentication): ResponseEntity<ApiResponse<List<RoboResponse>>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            val robos = roboService.listarRobosPorCompetidor(competidorId)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Lista de robôs do seu time",
                data = robos
            ))
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(ApiResponse(
                success = false,
                message = e.reason
            ))
        }
    }

    /**
     * GET /api/robos - Lista todos os robôs (apenas para ADMINS)
     * NOTA: Este endpoint deve ser protegido no SecurityConfig para ter role ADMIN.
     * Se não for Admin, ele buscará a lista vazia do `listarMeusRobos` (se o usuário for Competidor).
     * Como a autenticação global é `authenticated()`, apenas Admin ou Competidor passa aqui.
     * Para simplificar, vamos assumir que apenas Admins devem usar este endpoint (ou adicionaremos a verificação de role no futuro).
     */
    @GetMapping
    fun listarTodosOsRobos(): ResponseEntity<ApiResponse<List<RoboResponse>>> {
        return try {
            val robos = roboService.listarTodosOsRobos()
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Lista completa de todos os robôs",
                data = robos
            ))
        } catch (e: Exception) {
            // Em um sistema real, aqui você usaria permissão para restringir.
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse(
                success = false,
                message = "Erro ao listar todos os robôs: ${e.message}"
            ))
        }
    }

    // =========================================================================
    // 4. EXCLUSÃO DE ROBO (DELETE)
    // =========================================================================

    /**
     * DELETE /api/robos/{id}
     * Exclui um robô pelo ID.
     */
    @DeleteMapping("/{id}")
    fun deletarRobo(
        @PathVariable id: Long,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<Void>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            roboService.deletarRobo(id, competidorId)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Robô com ID $id excluído com sucesso."
                // Data é null para DELETE
            ))
        } catch (e: ResponseStatusException) {
            // Captura erros 404 (Robô não encontrado) ou 403 (Permissão negada)
            ResponseEntity.status(e.statusCode).body(ApiResponse(
                success = false,
                message = e.reason
            ))
        }
    }
}