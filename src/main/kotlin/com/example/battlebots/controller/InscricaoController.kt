package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.service.InscricaoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException

/**
 * Controller para gerenciamento de Inscrições de competidores em eventos.
 *
 * Endpoints Competidor: Criar inscrição, listar minhas inscrições, cancelar inscrição
 * Endpoints Admin: Avaliar inscrições, listar todas por evento
 */
@RestController
@RequestMapping("/api/inscricoes")
@Tag(
    name = "Inscrições",
    description = "Gerenciamento de inscrições de competidores em eventos. Competidores podem inscrever seus robôs, administradores avaliam e aprovam."
)
@SecurityRequirement(name = "bearerAuth")
class InscricaoController(
    private val inscricaoService: InscricaoService
) {

    // =========================================================================
    // ENDPOINTS DE COMPETIDOR
    // =========================================================================

    /**
     * POST /api/inscricoes
     * Cria uma nova inscrição para um evento (COMPETIDOR)
     */
    @PostMapping
    @Operation(
        summary = "Criar inscrição em evento",
        description = "Permite que um competidor autenticado inscreva um de seus robôs em um evento. A inscrição ficará pendente até aprovação administrativa."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "201", description = "Inscrição criada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Dados inválidos, evento não aceita inscrições, robô já inscrito ou período encerrado"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Robô não pertence ao competidor"),
            SwaggerApiResponse(responseCode = "404", description = "Robô ou evento não encontrado")
        ]
    )
    fun criarInscricao(
        @Parameter(description = "Dados da inscrição")
        @RequestBody request: InscricaoRequest,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<InscricaoResponse>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            val inscricao = inscricaoService.criarInscricao(request, competidorId)
            ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse(
                    success = true,
                    message = "Inscrição realizada com sucesso! Aguarde a avaliação administrativa.",
                    data = inscricao
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao criar inscrição",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao criar inscrição",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/inscricoes/minhas
     * Lista todas as inscrições do competidor autenticado
     */
    @GetMapping("/minhas")
    @Operation(
        summary = "Listar minhas inscrições",
        description = "Retorna todas as inscrições realizadas pelo competidor autenticado em todos os eventos."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de inscrições retornada com sucesso"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é competidor")
        ]
    )
    fun listarMinhasInscricoes(authentication: Authentication): ResponseEntity<ApiResponse<List<InscricaoResponse>>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        val inscricoes = inscricaoService.listarPorCompetidor(competidorId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${inscricoes.size} inscrição(ões) encontrada(s)",
                data = inscricoes
            )
        )
    }

    /**
     * DELETE /api/inscricoes/{id}
     * Cancela uma inscrição pendente (COMPETIDOR - apenas própria inscrição)
     */
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Cancelar inscrição",
        description = "Permite que o competidor cancele uma inscrição pendente. Apenas inscrições ainda não avaliadas podem ser canceladas."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Inscrição cancelada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Inscrição já foi avaliada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Inscrição não pertence ao competidor"),
            SwaggerApiResponse(responseCode = "404", description = "Inscrição não encontrada")
        ]
    )
    fun cancelarInscricao(
        @Parameter(description = "ID da inscrição")
        @PathVariable id: Long,
        authentication: Authentication
    ): ResponseEntity<ApiResponse<Unit>> {

        val competidorId = authentication.details as? Long
            ?: throw ResponseStatusException(HttpStatus.FORBIDDEN, "ID do Competidor não encontrado no token.")

        return try {
            inscricaoService.cancelarInscricao(id, competidorId)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Inscrição cancelada com sucesso",
                    data = null
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao cancelar inscrição",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao cancelar inscrição",
                    data = null
                )
            )
        }
    }

    // =========================================================================
    // ENDPOINTS PÚBLICOS/AUTENTICADOS
    // =========================================================================

    /**
     * GET /api/inscricoes/{id}
     * Busca uma inscrição por ID (qualquer usuário autenticado)
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar inscrição por ID",
        description = "Retorna os detalhes completos de uma inscrição específica. Disponível para qualquer usuário autenticado."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Inscrição encontrada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "404", description = "Inscrição não encontrada")
        ]
    )
    fun buscarPorId(
        @Parameter(description = "ID da inscrição")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<InscricaoResponse>> {
        return try {
            val inscricao = inscricaoService.buscarPorId(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Inscrição encontrada",
                    data = inscricao
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Inscrição não encontrada",
                    data = null
                )
            )
        }
    }

    // =========================================================================
    // ENDPOINTS ADMINISTRATIVOS (Requer ADMIN)
    // =========================================================================

    /**
     * GET /api/inscricoes/evento/{eventoId}
     * Lista todas as inscrições de um evento (ADMIN)
     */
    @GetMapping("/evento/{eventoId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(
        summary = "Listar inscrições por evento",
        description = "Retorna todas as inscrições de um evento específico. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de inscrições retornada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPorEvento(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long
    ): ResponseEntity<ApiResponse<List<InscricaoResponse>>> {
        val inscricoes = inscricaoService.listarPorEvento(eventoId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${inscricoes.size} inscrição(ões) no evento",
                data = inscricoes
            )
        )
    }

    /**
     * GET /api/inscricoes/evento/{eventoId}/categoria/{categoriaId}
     * Lista inscrições por evento e categoria (ADMIN)
     */
    @GetMapping("/evento/{eventoId}/categoria/{categoriaId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(
        summary = "Listar inscrições por evento e categoria",
        description = "Retorna todas as inscrições aprovadas de um evento filtradas por categoria. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de inscrições retornada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPorEventoECategoria(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long,
        @Parameter(description = "ID da categoria")
        @PathVariable categoriaId: Long
    ): ResponseEntity<ApiResponse<List<InscricaoResponse>>> {
        val inscricoes = inscricaoService.listarPorEventoECategoria(eventoId, categoriaId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${inscricoes.size} inscrição(ões) na categoria",
                data = inscricoes
            )
        )
    }

    /**
     * GET /api/inscricoes/evento/{eventoId}/pendentes
     * Lista inscrições pendentes de aprovação (ADMIN)
     */
    @GetMapping("/evento/{eventoId}/pendentes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(
        summary = "Listar inscrições pendentes",
        description = "Retorna todas as inscrições pendentes de avaliação em um evento. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de inscrições pendentes"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPendentes(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long
    ): ResponseEntity<ApiResponse<List<InscricaoResponse>>> {
        val inscricoes = inscricaoService.listarPendentes(eventoId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${inscricoes.size} inscrição(ões) pendente(s)",
                data = inscricoes
            )
        )
    }

    /**
     * PUT /api/inscricoes/{id}/avaliar
     * Avalia uma inscrição (aprovar ou rejeitar) - ADMIN only
     */
    @PutMapping("/{id}/avaliar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @Operation(
        summary = "Avaliar inscrição",
        description = """
            Aprova ou rejeita uma inscrição pendente.

            - Se **aprovado=true**: deve fornecer o **categoriaId** (categoria atribuída ao robô)
            - Se **aprovado=false**: deve fornecer o **motivoRejeicao** (razão da rejeição)

            **Requer autenticação como ADMINISTRADOR**.
        """
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Inscrição avaliada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Inscrição já avaliada ou dados inválidos (falta categoria/motivo)"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Inscrição ou categoria não encontrada")
        ]
    )
    fun avaliarInscricao(
        @Parameter(description = "ID da inscrição")
        @PathVariable id: Long,
        @Parameter(description = "Decisão de aprovação ou rejeição")
        @RequestBody request: AvaliarInscricaoRequest
    ): ResponseEntity<ApiResponse<InscricaoResponse>> {
        return try {
            val inscricao = inscricaoService.avaliarInscricao(id, request)
            val mensagem = if (request.aprovado) {
                "Inscrição APROVADA! Robô '${inscricao.roboNome}' foi alocado na categoria '${inscricao.categoriaAtribuidaNome}'."
            } else {
                "Inscrição REJEITADA. Motivo: ${inscricao.motivoRejeicao}"
            }
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = mensagem,
                    data = inscricao
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao avaliar inscrição",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao avaliar inscrição",
                    data = null
                )
            )
        }
    }
}
