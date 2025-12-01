package com.example.battlebots.controller

import com.example.battlebots.dto.ApiResponse
import com.example.battlebots.dto.CategoriaRequest
import com.example.battlebots.dto.CategoriaResponse
import com.example.battlebots.service.CategoriaService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

/**
 * Controller para gerenciamento de Categorias de Robôs.
 * Acesso geralmente restrito a ADMINISTRADOR.
 */
@RestController // 1. Torna a classe um bean REST
@RequestMapping("/api/categorias") // 2. Define o prefixo da rota para /api/categorias
@CrossOrigin(origins = ["http://localhost:5173"]) // Permite chamadas do frontend
class CategoriaController(
    private val categoriaService: CategoriaService // 3. Injeção de dependência do Service
) {

    /**
     * POST /api/categorias
     * Cria uma nova Categoria. Requer autorização ADMIN.
     */
    @PostMapping // Mapeia para POST /api/categorias
    fun criarCategoria(@RequestBody request: CategoriaRequest): ResponseEntity<ApiResponse<CategoriaResponse>> {
        return try {
            val response = categoriaService.criarCategoria(request)
            ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse(
                success = true,
                message = "Categoria criada com sucesso.",
                data = response
            ))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        } catch (e: Exception) {
            // Captura erros internos (ex: falha no banco)
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse(
                success = false,
                message = "Erro interno ao criar categoria: ${e.message}"
            ))
        }
    }

    /**
     * GET /api/categorias
     * Lista todas as Categorias. Requer autorização (pode ser READ ou público).
     */
    @GetMapping
    fun listarTodasCategorias(): ResponseEntity<ApiResponse<List<CategoriaResponse>>> {
        return try {
            val responses = categoriaService.buscarTodas()
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "${responses.size} categorias encontradas.",
                data = responses
            ))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse(
                success = false,
                message = "Erro interno ao buscar categorias: ${e.message}"
            ))
        }
    }

    /**
     * GET /api/categorias/{id}
     * Busca uma Categoria pelo ID.
     */
    @GetMapping("/{id}")
    fun buscarCategoriaPorId(@PathVariable id: Long): ResponseEntity<ApiResponse<CategoriaResponse>> {
        return try {
            val response = categoriaService.buscarPorId(id)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Categoria ID $id encontrada.",
                data = response
            ))
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse(
                success = false,
                message = e.message
            ))
        }
    }

    /**
     * PUT /api/categorias/{id}
     * Atualiza uma Categoria existente. Requer autorização ADMIN.
     */
    @PutMapping("/{id}")
    fun atualizarCategoria(
        @PathVariable id: Long,
        @RequestBody request: CategoriaRequest
    ): ResponseEntity<ApiResponse<CategoriaResponse>> {
        return try {
            val response = categoriaService.atualizarCategoria(id, request)
            ResponseEntity.ok(ApiResponse(
                success = true,
                message = "Categoria ID $id atualizada com sucesso.",
                data = response
            ))
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse(
                success = false,
                message = e.message
            ))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(ApiResponse(
                success = false,
                message = e.message
            ))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse(
                success = false,
                message = "Erro interno ao atualizar categoria: ${e.message}"
            ))
        }
    }

    /**
     * DELETE /api/categorias/{id}
     * Exclui uma Categoria pelo ID. Requer autorização ADMIN.
     */
    @DeleteMapping("/{id}")
    fun deletarCategoria(@PathVariable id: Long): ResponseEntity<ApiResponse<Unit>> {
        return try {
            categoriaService.deletarCategoria(id)
            ResponseEntity.noContent().build() // Retorna 204 No Content para sucesso na exclusão
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse(
                success = false,
                message = e.message
            ))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse(
                success = false,
                message = "Erro interno ao deletar categoria: ${e.message}"
            ))
        }
    }
}