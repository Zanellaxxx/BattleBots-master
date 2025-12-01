package com.example.battlebots.exception

import com.example.battlebots.dto.ApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.AccessDeniedException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

/**
 * Handler global de exceções
 * Captura exceções e retorna respostas padronizadas
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    /**
     * Trata exceções de elemento não encontrado
     */
    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(e: NoSuchElementException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ApiResponse(success = false, message = e.message ?: "Recurso não encontrado")
        )
    }

    /**
     * Trata exceções de argumento inválido
     */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(e: IllegalArgumentException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.badRequest().body(
            ApiResponse(success = false, message = e.message ?: "Requisição inválida")
        )
    }

    /**
     * Trata exceções de estado inválido
     */
    @ExceptionHandler(IllegalStateException::class)
    fun handleConflict(e: IllegalStateException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            ApiResponse(success = false, message = e.message ?: "Operação não permitida no estado atual")
        )
    }

    /**
     * Trata exceções de acesso negado
     */
    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(e: AccessDeniedException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
            ApiResponse(success = false, message = "Acesso negado. Você não tem permissão para esta operação.")
        )
    }

    /**
     * Trata exceções de acesso ilegal
     */
    @ExceptionHandler(IllegalAccessException::class)
    fun handleForbidden(e: IllegalAccessException): ResponseEntity<ApiResponse<Nothing>> {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
            ApiResponse(success = false, message = e.message ?: "Acesso negado")
        )
    }

    /**
     * Trata exceções genéricas
     */
    @ExceptionHandler(Exception::class)
    fun handleGenericException(e: Exception): ResponseEntity<ApiResponse<Nothing>> {
        // Log da exceção para debugging
        e.printStackTrace()

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            ApiResponse(success = false, message = "Erro interno do servidor. Tente novamente mais tarde.")
        )
    }
}