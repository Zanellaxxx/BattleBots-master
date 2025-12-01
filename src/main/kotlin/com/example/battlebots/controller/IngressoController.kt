package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.service.IngressoService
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
 * Controller para gerenciamento de Ingressos para eventos.
 *
 * Endpoints Públicos: Compra de ingressos
 * Endpoints Admin: Gestão completa, validação e estatísticas
 */
@RestController
@RequestMapping("/api/ingressos")
@Tag(
    name = "Ingressos",
    description = "Gerenciamento de ingressos para eventos. Público pode comprar ingressos, administradores gerenciam vendas e validam entradas."
)
class IngressoController(
    private val ingressoService: IngressoService
) {

    // =========================================================================
    // ENDPOINTS PÚBLICOS
    // =========================================================================

    /**
     * POST /api/ingressos
     * Compra um ingresso (PÚBLICO - sem autenticação)
     */
    @PostMapping
    @Operation(
        summary = "Comprar ingresso",
        description = "Permite que qualquer pessoa compre um ingresso para um evento. O ingresso fica com status PENDENTE até confirmação de pagamento."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "201", description = "Ingresso comprado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Evento esgotado ou dados inválidos"),
            SwaggerApiResponse(responseCode = "404", description = "Evento não encontrado")
        ]
    )
    fun comprarIngresso(
        @Parameter(description = "Dados do ingresso")
        @RequestBody request: IngressoRequest
    ): ResponseEntity<ApiResponse<IngressoResponse>> {
        return try {
            val ingresso = ingressoService.comprarIngresso(request)
            ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse(
                    success = true,
                    message = "Ingresso comprado! Código: ${ingresso.codigo}. Realize o pagamento para confirmação.",
                    data = ingresso
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao comprar ingresso",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao comprar ingresso",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/ingressos/codigo/{codigo}
     * Busca ingresso por código (PÚBLICO)
     */
    @GetMapping("/codigo/{codigo}")
    @Operation(
        summary = "Buscar ingresso por código",
        description = "Retorna os detalhes de um ingresso através de seu código único."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Ingresso encontrado"),
            SwaggerApiResponse(responseCode = "404", description = "Ingresso não encontrado")
        ]
    )
    fun buscarPorCodigo(
        @Parameter(description = "Código do ingresso")
        @PathVariable codigo: String
    ): ResponseEntity<ApiResponse<IngressoResponse>> {
        return try {
            val ingresso = ingressoService.buscarPorCodigo(codigo)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Ingresso encontrado",
                    data = ingresso
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Ingresso não encontrado",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/ingressos/email/{email}
     * Lista ingressos por email do comprador (PÚBLICO)
     */
    @GetMapping("/email/{email}")
    @Operation(
        summary = "Listar ingressos por email",
        description = "Retorna todos os ingressos comprados por um email específico."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de ingressos")
        ]
    )
    fun listarPorEmail(
        @Parameter(description = "Email do comprador")
        @PathVariable email: String
    ): ResponseEntity<ApiResponse<List<IngressoResponse>>> {
        val ingressos = ingressoService.listarPorEmail(email)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${ingressos.size} ingresso(s) encontrado(s)",
                data = ingressos
            )
        )
    }

    // =========================================================================
    // ENDPOINTS ADMINISTRATIVOS (Requer ADMIN)
    // =========================================================================

    /**
     * GET /api/ingressos/{id}
     * Busca ingresso por ID (ADMIN)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Buscar ingresso por ID",
        description = "Retorna os detalhes de um ingresso específico. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Ingresso encontrado"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Ingresso não encontrado")
        ]
    )
    fun buscarPorId(
        @Parameter(description = "ID do ingresso")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<IngressoResponse>> {
        return try {
            val ingresso = ingressoService.buscarPorId(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Ingresso encontrado",
                    data = ingresso
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Ingresso não encontrado",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/ingressos/evento/{eventoId}
     * Lista todos os ingressos de um evento (ADMIN)
     */
    @GetMapping("/evento/{eventoId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Listar ingressos por evento",
        description = "Retorna todos os ingressos de um evento específico. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Lista de ingressos"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun listarPorEvento(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long
    ): ResponseEntity<ApiResponse<List<IngressoResponse>>> {
        val ingressos = ingressoService.listarPorEvento(eventoId)
        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "${ingressos.size} ingresso(s) no evento",
                data = ingressos
            )
        )
    }

    /**
     * POST /api/ingressos/{id}/confirmar-pagamento
     * Confirma pagamento de um ingresso (ADMIN)
     */
    @PostMapping("/{id}/confirmar-pagamento")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Confirmar pagamento",
        description = "Confirma o pagamento de um ingresso, alterando seu status para PAGO e gerando QR Code. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Pagamento confirmado"),
            SwaggerApiResponse(responseCode = "400", description = "Ingresso já pago ou cancelado"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Ingresso não encontrado")
        ]
    )
    fun confirmarPagamento(
        @Parameter(description = "ID do ingresso")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<IngressoResponse>> {
        return try {
            val ingresso = ingressoService.confirmarPagamento(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Pagamento confirmado! Ingresso ${ingresso.codigo} está válido.",
                    data = ingresso
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao confirmar pagamento",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao confirmar pagamento",
                    data = null
                )
            )
        }
    }

    /**
     * POST /api/ingressos/validar/{codigo}
     * Valida ingresso na entrada do evento (ADMIN)
     */
    @PostMapping("/validar/{codigo}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Validar ingresso na entrada",
        description = "Valida um ingresso na entrada do evento, marcando-o como UTILIZADO. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Ingresso validado com sucesso"),
            SwaggerApiResponse(responseCode = "400", description = "Ingresso não pago ou já utilizado"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Ingresso não encontrado")
        ]
    )
    fun validarIngresso(
        @Parameter(description = "Código do ingresso")
        @PathVariable codigo: String
    ): ResponseEntity<ApiResponse<IngressoResponse>> {
        return try {
            val ingresso = ingressoService.validarIngresso(codigo)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "✅ ENTRADA LIBERADA! ${ingresso.nomeComprador} - ${ingresso.tipo.name}",
                    data = ingresso
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = "❌ ENTRADA NEGADA! ${e.message}",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = "❌ INGRESSO INVÁLIDO!",
                    data = null
                )
            )
        }
    }

    /**
     * DELETE /api/ingressos/{id}
     * Cancela um ingresso (ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Cancelar ingresso",
        description = "Cancela um ingresso pendente. Ingressos já pagos ou utilizados não podem ser cancelados. **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Ingresso cancelado"),
            SwaggerApiResponse(responseCode = "400", description = "Ingresso já pago ou utilizado"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador"),
            SwaggerApiResponse(responseCode = "404", description = "Ingresso não encontrado")
        ]
    )
    fun cancelarIngresso(
        @Parameter(description = "ID do ingresso")
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Unit>> {
        return try {
            ingressoService.cancelarIngresso(id)
            ResponseEntity.ok(
                ApiResponse(
                    success = true,
                    message = "Ingresso cancelado com sucesso",
                    data = null
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                ApiResponse(
                    success = false,
                    message = e.message ?: "Erro ao cancelar ingresso",
                    data = null
                )
            )
        } catch (e: ResponseStatusException) {
            ResponseEntity.status(e.statusCode).body(
                ApiResponse(
                    success = false,
                    message = e.reason ?: "Erro ao cancelar ingresso",
                    data = null
                )
            )
        }
    }

    /**
     * GET /api/ingressos/evento/{eventoId}/receita
     * Calcula receita total de um evento (ADMIN)
     */
    @GetMapping("/evento/{eventoId}/receita")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
        summary = "Calcular receita do evento",
        description = "Retorna a receita total de um evento (soma dos ingressos pagos). **Requer autenticação como ADMINISTRADOR**."
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "Receita calculada"),
            SwaggerApiResponse(responseCode = "401", description = "Não autenticado"),
            SwaggerApiResponse(responseCode = "403", description = "Usuário não é administrador")
        ]
    )
    fun calcularReceitaEvento(
        @Parameter(description = "ID do evento")
        @PathVariable eventoId: Long
    ): ResponseEntity<ApiResponse<Map<String, Any>>> {
        val totalIngressos = ingressoService.contarIngressos(eventoId)
        val ingressosPagos = ingressoService.contarIngressosPagos(eventoId)
        val receita = ingressoService.calcularReceita(eventoId)

        val dados = mapOf(
            "eventoId" to eventoId,
            "totalIngressos" to totalIngressos,
            "ingressosPagos" to ingressosPagos,
            "ingressosPendentes" to (totalIngressos - ingressosPagos),
            "receitaTotal" to receita
        )

        return ResponseEntity.ok(
            ApiResponse(
                success = true,
                message = "Receita do evento: R$ %.2f".format(receita),
                data = dados
            )
        )
    }
}
