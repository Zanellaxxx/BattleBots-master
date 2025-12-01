package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.service.EventoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*

/**
 * Controller para gerenciamento de Eventos de combate.
 *
 * Endpoints públicos: Listagem e consulta de eventos
 * Endpoints admin: Criação, atualização e exclusão de eventos
 */
@RestController
@RequestMapping("/api/eventos")
@Tag(
    name = "Eventos",
    description = "Gerenciamento de eventos de combate de robôs. Inclui endpoints públicos para consulta e endpoints administrativos para gerenciamento."
)
class EventoController(
    private val eventoService: EventoService
) {

    @GetMapping
    @Operation(
        summary = "Listar todos os eventos",
        description = "Retorna uma lista com todos os eventos cadastrados no sistema. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de eventos retornada com sucesso")
        ]
    )
    fun listarTodos(): ResponseEntity<ApiResponse<List<EventoResponse>>> {
        val eventos = eventoService.listarTodos()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Eventos listados com sucesso",
                data = eventos
            )
        )
    }

    /**
     * GET /api/eventos/{id}
     * Busca evento por ID (público)
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar evento por ID",
        description = "Retorna os detalhes completos de um evento específico. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Evento encontrado"),
            SwaggerApiResponse(responseCode = "404", description = "Evento não encontrado")
        ]
    )
    fun buscarPorId(
        @Parameter(description = "ID do evento")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<EventoResponse>> {
        val evento = eventoService.buscarPorId(id)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Evento encontrado",
                data = evento
            )
        )
    }

    /**
     * GET /api/eventos/futuros
     * Lista eventos futuros (público)
     */
    @GetMapping("/futuros")
    @Operation(
        summary = "Listar eventos futuros",
        description = "Retorna todos os eventos com data de início no futuro. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de eventos futuros")
        ]
    )
    fun listarEventosFuturos(): ResponseEntity<ApiResponse<List<EventoResponse>>> {
        val eventos = eventoService.listarEventosFuturos()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${eventos.size} evento(s) futuro(s) encontrado(s)",
                data = eventos
            )
        )
    }

    /**
     * GET /api/eventos/inscricoes-abertas
     * Lista eventos com inscrições abertas (público)
     */
    @GetMapping("/inscricoes-abertas")
    @Operation(
        summary = "Listar eventos com inscrições abertas",
        description = "Retorna todos os eventos que estão aceitando inscrições de competidores. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de eventos com inscrições abertas")
        ]
    )
    fun listarEventosComInscricoesAbertas(): ResponseEntity<ApiResponse<List<EventoResponse>>> {
        val eventos = eventoService.listarEventosComInscricoesAbertas()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${eventos.size} evento(s) com inscrições abertas",
                data = eventos
            )
        )
    }

    /**
     * GET /api/eventos/em-andamento
     * Lista eventos em andamento (público)
     */
    @GetMapping("/em-andamento")
    @Operation(
        summary = "Listar eventos em andamento",
        description = "Retorna todos os eventos que estão acontecendo no momento. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de eventos em andamento")
        ]
    )
    fun listarEventosEmAndamento(): ResponseEntity<ApiResponse<List<EventoResponse>>> {
        val eventos = eventoService.listarEventosEmAndamento()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${eventos.size} evento(s) em andamento",
                data = eventos
            )
        )
    }

    /**
     * GET /api/eventos/categoria/{categoriaId}
     * Lista eventos por categoria (público)
     */
    @GetMapping("/categoria/{categoriaId}")
    @Operation(
        summary = "Listar eventos por categoria",
        description = "Retorna todos os eventos de uma categoria específica. Endpoint público, não requer autenticação."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de eventos da categoria"),
            SwaggerApiResponse(responseCode = "404", description = "Categoria não encontrada")
        ]
    )
    fun listarEventosPorCategoria(
        @Parameter(description = "ID da categoria")
        @PathVariable categoriaId: Long
    ): ResponseEntity<ApiResponse<List<EventoResponse>>> {
        val eventos = eventoService.listarEventosPorCategoria(categoriaId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${eventos.size} evento(s) encontrado(s)",
                data = eventos
            )
        )
    }

    // =========================================================================
    // ENDPOINTS ADMINISTRATIVOS (Requer autenticação como ADMIN)
    // =========================================================================

    /**
     * POST /api/eventos
     * Cria um novo evento (ADMIN only)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Criar novo evento",
        description = "Cria um novo evento de combate. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "201", description = "Evento criado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Dados inválidos"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun criarEvento(
        @Parameter(description = "Dados do evento a ser criado")
        @RequestBody request: EventoRequest
    ): ResponseEntity<ApiResponse<EventoResponse>> {
        return try {
            val evento = eventoService.criarEvento(request)
            ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse(
                    success = true,
                    message = "Evento '${evento.nome}' criado com sucesso!",
                    data = evento
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao criar evento",
                    data = null
                )
            )
        }
    }

    /**
     * PUT /api/eventos/{id}
     * Atualiza um evento existente (ADMIN only)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Atualizar evento",
        description = "Atualiza os dados de um evento existente. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Evento atualizado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Dados inválidos"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Evento não encontrado")
        ]
    )
    fun atualizarEvento(
        @Parameter(description = "ID do evento")
        @PathVariable id: Long,
        @Parameter(description = "Novos dados do evento")
        @RequestBody request: EventoRequest
    ): ResponseEntity<ApiResponse<EventoResponse>> {
        return try {
            val evento = eventoService.atualizarEvento(id, request)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Evento '${evento.nome}' atualizado com sucesso!",
                    data = evento
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao atualizar evento",
                    data = null
                )
            )
        }
    }

    /**
     * PATCH /api/eventos/{id}/status
     * Atualiza apenas o status de um evento (ADMIN only)
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Atualizar status do evento",
        description = "Atualiza apenas o status de um evento (INSCRICOES_ABERTAS, EM_ANDAMENTO, FINALIZADO, etc). **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Status atualizado com sucesso"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Evento não encontrado")
        ]
    )
    fun atualizarStatus(
        @Parameter(description = "ID do evento")
        @PathVariable id: Long,
        @Parameter(description = "Novo status do evento")
        @RequestParam status: StatusEvento
    ): ResponseEntity<ApiResponse<EventoResponse>> {
        val evento = eventoService.atualizarStatus(id, status)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Status do evento atualizado para ${status.name}",
                data = evento
            )
        )
    }

    /**
     * DELETE /api/eventos/{id}
     * Deleta um evento (ADMIN only)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Deletar evento",
        description = "Remove um evento do sistema. Não é possível deletar eventos com inscrições ou lutas existentes. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Evento deletado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Evento possui inscrições ou lutas"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Evento não encontrado")
        ]
    )
    fun deletarEvento(
        @Parameter(description = "ID do evento")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Unit>> {
        return try {
            eventoService.deletarEvento(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Evento deletado com sucesso",
                    data = null
                )
            )
        } catch (e: IllegalStateException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao deletar evento",
                    data = null
                )
            )
        }
    }
}
