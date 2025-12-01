package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.service.LutaService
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
import org.springframework.web.server.ResponseStatusException

/**
 * Controller para gerenciamento de Lutas entre robôs.
 *
 * Endpoints Públicos: Consulta de lutas e resultados
 * Endpoints Admin: Criação, gerenciamento e finalização de lutas
 */
@RestController
@RequestMapping("/api/lutas")
@Tag(
    name = "Lutas",
    description = "Gerenciamento de lutas entre robôs. Consulta pública de lutas e resultados. Administradores podem criar, iniciar e finalizar lutas."
)
class LutaController(
    private val lutaService: LutaService
) {

    // =========================================================================
    // ENDPOINTS PÚBLICOS (Sem autenticação ou autenticados)
    // =========================================================================

    /**
     * GET /api/lutas/{id}
     * Busca uma luta por ID
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Buscar luta por ID",
        description = "Retorna os detalhes completos de uma luta, incluindo robôs participantes, resultado e estatísticas."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Luta encontrada"),
            SwaggerApiResponse(responseCode = "404", description = "Luta não encontrada")
        ]
    )
    fun buscarPorId(
        @Parameter(description = "ID da luta")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<LutaResponse>> {
        return try {
            val luta = lutaService.buscarPorId(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Luta encontrada",
                    data = luta
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Luta não encontrada",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/lutas/evento/{eventoId}
     * Lista todas as lutas de um evento ordenadas por horário
     */
    @GetMapping("/evento/{eventoId}")
    @Operation(
        summary = "Listar lutas por evento",
        description = "Retorna todas as lutas de um evento específico, ordenadas por horário previsto."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas retornada")
        ]
    )
    fun listarPorEvento(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarPorEventoOrdenado(eventoId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) no evento",
                data = lutas
            )
        )
    }

    /**
     * GET /api/lutas/robo/{roboId}
     * Lista todas as lutas de um robô
     */
    @GetMapping("/robo/{roboId}")
    @Operation(
        summary = "Listar lutas por robô",
        description = "Retorna todas as lutas em que um robô específico participou (vitórias, derrotas e empates)."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas do robô")
        ]
    )
    fun listarPorRobo(
        @Parameter(description = "ID do robô")
        @PathVariable roboId: Long
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarPorRobo(roboId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) do robô",
                data = lutas
            )
        )
    }

    /**
     * GET /api/lutas/robo/{roboId}/vitorias
     * Lista vitórias de um robô
     */
    @GetMapping("/robo/{roboId}/vitorias")
    @Operation(
        summary = "Listar vitórias do robô",
        description = "Retorna todas as lutas vencidas por um robô específico."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de vitórias")
        ]
    )
    fun listarVitoriasPorRobo(
        @Parameter(description = "ID do robô")
        @PathVariable roboId: Long
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val vitorias = lutaService.listarVitoriasPorRobo(roboId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${vitorias.size} vitória(s)",
                data = vitorias
            )
        )
    }

    /**
     * GET /api/lutas/categoria/{categoriaId}
     * Lista lutas por categoria
     */
    @GetMapping("/categoria/{categoriaId}")
    @Operation(
        summary = "Listar lutas por categoria",
        description = "Retorna todas as lutas de uma categoria específica."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas da categoria")
        ]
    )
    fun listarPorCategoria(
        @Parameter(description = "ID da categoria")
        @PathVariable categoriaId: Long
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarPorCategoria(categoriaId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) na categoria",
                data = lutas
            )
        )
    }

    // =========================================================================
    // ENDPOINTS ADMINISTRATIVOS (Requer ADMIN)
    // =========================================================================

    /**
     * GET /api/lutas
     * Lista todas as lutas (ADMIN)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Listar todas as lutas",
        description = "Retorna todas as lutas de todos os eventos. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarTodas(): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarTodas()
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) no sistema",
                data = lutas
            )
        )
    }

    /**
     * POST /api/lutas
     * Cria uma nova luta (ADMIN)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Criar nova luta",
        description = "Cria uma nova luta entre dois robôs da mesma categoria. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "201", description = "Luta criada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Dados inválidos ou robôs de categorias diferentes"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Evento, categoria ou robôs não encontrados")
        ]
    )
    fun criarLuta(
        @Parameter(description = "Dados da luta")
        @RequestBody request: LutaRequest
    ): ResponseEntity<ApiResponse<LutaResponse>> {
        return try {
            val luta = lutaService.criarLuta(request)
            ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse(
                    success = true,
                    message = "Luta criada! ${luta.robo1.nome} vs ${luta.robo2.nome}",
                    data = luta
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao criar luta",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao criar luta",
                    data = null
                )
            )
        }
    }

    /**
     * PUT /api/lutas/{id}
     * Atualiza uma luta (ADMIN)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Atualizar luta",
        description = "Atualiza os dados de uma luta agendada ou em andamento. Lutas finalizadas não podem ser alteradas. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Luta atualizada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Luta já finalizada ou dados inválidos"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Luta não encontrada")
        ]
    )
    fun atualizarLuta(
        @Parameter(description = "ID da luta")
        @PathVariable id: Long,
        @Parameter(description = "Novos dados da luta")
        @RequestBody request: LutaRequest
    ): ResponseEntity<ApiResponse<LutaResponse>> {
        return try {
            val luta = lutaService.atualizarLuta(id, request)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Luta atualizada com sucesso",
                    data = luta
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao atualizar luta",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao atualizar luta",
                    data = null
                )
            )
        }
    }

    /**
     * POST /api/lutas/{id}/iniciar
     * Inicia uma luta agendada (ADMIN)
     */
    @PostMapping("/{id}/iniciar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Iniciar luta",
        description = "Marca o início de uma luta agendada, registrando o horário de início. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Luta iniciada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Luta não está agendada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Luta não encontrada")
        ]
    )
    fun iniciarLuta(
        @Parameter(description = "ID da luta")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<LutaResponse>> {
        return try {
            val luta = lutaService.iniciarLuta(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "LUTA INICIADA! ${luta.robo1.nome} vs ${luta.robo2.nome}",
                    data = luta
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao iniciar luta",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao iniciar luta",
                    data = null
                )
            )
        }
    }

    /**
     * POST /api/lutas/{id}/finalizar
     * Finaliza uma luta com resultado (ADMIN)
     */
    @PostMapping("/{id}/finalizar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Finalizar luta com resultado",
        description = """
            Finaliza uma luta registrando o vencedor e atualiza as estatísticas dos robôs.

            - **vencedorId**: ID do robô vencedor (null para empate)
            - **tipoVitoria**: KNOCKOUT, DECISAO_JUIZES ou DESQUALIFICACAO
            - As estatísticas dos robôs (vitórias, derrotas, empates, knockouts) são atualizadas automaticamente

            **Requer autenticação como ADMINISTRADOR**.
        """
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Luta finalizada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Luta já finalizada ou vencedor inválido"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Luta não encontrada")
        ]
    )
    fun finalizarLuta(
        @Parameter(description = "ID da luta")
        @PathVariable id: Long,
        @Parameter(description = "Resultado da luta")
        @RequestBody request: FinalizarLutaRequest
    ): ResponseEntity<ApiResponse<LutaResponse>> {
        return try {
            val luta = lutaService.finalizarLuta(id, request)
            val mensagem = when {
                luta.vencedorId == null -> "EMPATE! ${luta.robo1.nome} vs ${luta.robo2.nome}"
                else -> "VITÓRIA DE ${luta.vencedorNome?.uppercase()}! (${luta.tipoVitoria?.name})"
            }
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = mensagem,
                    data = luta
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao finalizar luta",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao finalizar luta",
                    data = null
                )
            )
        }
    }

    /**
     * DELETE /api/lutas/{id}
     * Deleta uma luta agendada (ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Deletar luta",
        description = "Remove uma luta do sistema. Apenas lutas agendadas (não iniciadas) podem ser deletadas. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Luta deletada com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Luta já iniciada ou finalizada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Luta não encontrada")
        ]
    )
    fun deletarLuta(
        @Parameter(description = "ID da luta")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Unit>> {
        return try {
            lutaService.deletarLuta(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Luta deletada com sucesso",
                    data = null
                )
            )
        } catch (e: IllegalStateException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao deletar luta",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao deletar luta",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/lutas/evento/{eventoId}/status/{status}
     * Lista lutas por evento e status (ADMIN)
     */
    @GetMapping("/evento/{eventoId}/status/{status}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Listar lutas por evento e status",
        description = "Retorna lutas de um evento filtradas por status (AGENDADA, EM_ANDAMENTO, FINALIZADA, etc). **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPorEventoEStatus(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long,
        @Parameter(description = "Status da luta")
        @PathVariable status: StatusLuta
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarPorEventoEStatus(eventoId, status)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) com status ${status.name}",
                data = lutas
            )
        )
    }

    /**
     * GET /api/lutas/evento/{eventoId}/fase/{fase}
     * Lista lutas por evento e fase (ADMIN)
     */
    @GetMapping("/evento/{eventoId}/fase/{fase}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Listar lutas por evento e fase",
        description = "Retorna lutas de um evento filtradas por fase (ELIMINATORIA, QUARTAS, SEMI, FINAL, etc). **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de lutas da fase"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPorEventoEFase(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long,
        @Parameter(description = "Fase do torneio")
        @PathVariable fase: String
    ): ResponseEntity<ApiResponse<List<LutaResponse>>> {
        val lutas = lutaService.listarPorEventoEFase(eventoId, fase)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${lutas.size} luta(s) na fase $fase",
                data = lutas
            )
        )
    }
}
