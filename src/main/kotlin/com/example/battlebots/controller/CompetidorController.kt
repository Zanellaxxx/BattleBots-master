package com.example.battlebots.controller

import com.example.battlebots.dto.*
import com.example.battlebots.model.Competidor
import com.example.battlebots.repository.CompetidorRepository
import com.example.battlebots.service.toResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

/**
 * Controller para gerenciamento de Competidores
 */
@RestController
@RequestMapping("/api/competidores")
@CrossOrigin(origins = ["http://localhost:5173"])
class CompetidorController(
    private val competidorRepository: CompetidorRepository
) {

    // ==================== ENDPOINTS PÚBLICOS ====================

    /**
     * GET /api/competidores
     * Lista todos os competidores ativos (Público)
     */
    @GetMapping
    fun listarTodos(): ResponseEntity<ApiResponse<List<CompetidorResponse>>> {
        val competidores = competidorRepository.findByAtivoTrue().map { it.toResponse() }
        return ResponseEntity.ok(ApiResponse(success = true, data = competidores))
    }

    /**
     * GET /api/competidores/{id}
     * Busca competidor por ID (Público)
     */
    @GetMapping("/{id}")
    fun buscarPorId(@PathVariable id: Long): ResponseEntity<ApiResponse<CompetidorResponse>> {
        val competidor = competidorRepository.findById(id).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )
        return ResponseEntity.ok(ApiResponse(success = true, data = competidor.toResponse()))
    }

    /**
     * GET /api/competidores/buscar?nome=...
     * Busca competidores por nome (Público)
     */
    @GetMapping("/buscar")
    fun buscarPorNome(@RequestParam nome: String): ResponseEntity<ApiResponse<List<CompetidorResponse>>> {
        val competidores = competidorRepository.findByNomeContainingIgnoreCase(nome).map { it.toResponse() }
        return ResponseEntity.ok(ApiResponse(success = true, data = competidores))
    }

    /**
     * GET /api/competidores/equipe?nome=...
     * Busca competidores por nome da equipe (Público)
     */
    @GetMapping("/equipe")
    fun buscarPorEquipe(@RequestParam nome: String): ResponseEntity<ApiResponse<List<CompetidorResponse>>> {
        val competidores = competidorRepository.findByNomeEquipeContainingIgnoreCase(nome).map { it.toResponse() }
        return ResponseEntity.ok(ApiResponse(success = true, data = competidores))
    }

    /**
     * GET /api/competidores/cidade/{cidade}
     * Busca competidores por cidade (Público)
     */
    @GetMapping("/cidade/{cidade}")
    fun buscarPorCidade(@PathVariable cidade: String): ResponseEntity<ApiResponse<List<CompetidorResponse>>> {
        val competidores = competidorRepository.findByCidadeIgnoreCase(cidade).map { it.toResponse() }
        return ResponseEntity.ok(ApiResponse(success = true, data = competidores))
    }

    // ==================== ENDPOINTS COMPETIDOR (PRÓPRIO PERFIL) ====================

    /**
     * GET /api/competidores/perfil
     * Retorna o perfil do competidor logado
     */
    @GetMapping("/perfil")
    @PreAuthorize("hasRole('COMPETIDOR')")
    fun meuPerfil(auth: Authentication): ResponseEntity<ApiResponse<CompetidorResponse>> {
        val competidorId = getUsuarioId(auth)
        val competidor = competidorRepository.findById(competidorId).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )
        return ResponseEntity.ok(ApiResponse(success = true, data = competidor.toResponse()))
    }

    /**
     * PUT /api/competidores/perfil
     * Atualiza o perfil do competidor logado
     */
    @PutMapping("/perfil")
    @PreAuthorize("hasRole('COMPETIDOR')")
    fun atualizarPerfil(
        @RequestBody request: CompetidorUpdateRequest,
        auth: Authentication
    ): ResponseEntity<ApiResponse<CompetidorResponse>> {
        val competidorId = getUsuarioId(auth)
        val competidor = competidorRepository.findById(competidorId).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )

        // Atualizar apenas campos não nulos
        request.nome?.let { competidor.nome = it }
        request.telefone?.let { competidor.telefone = it }
        request.nomeEquipe?.let { competidor.nomeEquipe = it }
        request.cidade?.let { competidor.cidade = it }
        request.estado?.let { competidor.estado = it }
        request.pais?.let { competidor.pais = it }
        request.experienciaAnos?.let { competidor.experienciaAnos = it }
        request.biografia?.let { competidor.biografia = it }

        val saved = competidorRepository.save(competidor)
        return ResponseEntity.ok(ApiResponse(
            success = true,
            message = "Perfil atualizado com sucesso",
            data = saved.toResponse()
        ))
    }

    // ==================== ENDPOINTS ADMIN ====================

    /**
     * GET /api/competidores/todos
     * Lista todos os competidores incluindo inativos (Admin)
     */
    @GetMapping("/todos")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    fun listarTodosAdmin(): ResponseEntity<ApiResponse<List<CompetidorResponse>>> {
        val competidores = competidorRepository.findAll().map { it.toResponse() }
        return ResponseEntity.ok(ApiResponse(success = true, data = competidores))
    }

    /**
     * PATCH /api/competidores/{id}/desativar
     * Desativa um competidor (Admin)
     */
    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    fun desativar(@PathVariable id: Long): ResponseEntity<ApiResponse<CompetidorResponse>> {
        val competidor = competidorRepository.findById(id).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )

        competidor.ativo = false
        val saved = competidorRepository.save(competidor)
        return ResponseEntity.ok(ApiResponse(
            success = true,
            message = "Competidor desativado",
            data = saved.toResponse()
        ))
    }

    /**
     * PATCH /api/competidores/{id}/ativar
     * Ativa um competidor (Admin)
     */
    @PatchMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    fun ativar(@PathVariable id: Long): ResponseEntity<ApiResponse<CompetidorResponse>> {
        val competidor = competidorRepository.findById(id).orElse(null)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )

        competidor.ativo = true
        val saved = competidorRepository.save(competidor)
        return ResponseEntity.ok(ApiResponse(
            success = true,
            message = "Competidor ativado",
            data = saved.toResponse()
        ))
    }

    /**
     * DELETE /api/competidores/{id}
     * Exclui um competidor (Admin)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    fun excluir(@PathVariable id: Long): ResponseEntity<ApiResponse<Nothing>> {
        if (!competidorRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiResponse(success = false, message = "Competidor não encontrado")
            )
        }

        competidorRepository.deleteById(id)
        return ResponseEntity.ok(ApiResponse(success = true, message = "Competidor excluído"))
    }

    /**
     * Extrai o ID do usuário da autenticação
     */
    @Suppress("UNCHECKED_CAST")
    private fun getUsuarioId(auth: Authentication): Long {
        val details = auth.details as? Map<String, Any>
        return (details?.get("userId") as? Long) ?: throw IllegalStateException("Usuário não identificado")
    }
}