package com.example.battlebots.service

import com.example.battlebots.dto.*
import com.example.battlebots.model.Ingresso
import com.example.battlebots.repository.EventoRepository
import com.example.battlebots.repository.IngressoRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime
import java.util.UUID

/**
 * Service para gerenciamento de Ingressos para eventos.
 */
@Service
@Transactional
class IngressoService(
    private val ingressoRepository: IngressoRepository,
    private val eventoRepository: EventoRepository
) {

    // =========================================================================
    // CONVERSÃO: Ingresso -> IngressoResponse
    // =========================================================================

    private fun Ingresso.toResponse(): IngressoResponse {
        return IngressoResponse(
            id = this.id,
            codigo = this.codigo,
            eventoId = this.evento.id!!,
            eventoNome = this.evento.nome,
            dataEvento = this.evento.dataInicio,
            localEvento = this.evento.local,
            nomeComprador = this.nomeComprador,
            emailComprador = this.emailComprador,
            cpfComprador = this.cpfComprador,
            telefoneComprador = this.telefoneComprador,
            tipo = this.tipo,
            status = this.status,
            preco = this.preco,
            assento = this.assento,
            setor = this.setor,
            dataCompra = this.dataCompra,
            dataPagamento = this.dataPagamento,
            dataUtilizacao = this.dataUtilizacao,
            qrCode = this.qrCode
        )
    }

    // =========================================================================
    // COMPRAR INGRESSO (PÚBLICO)
    // =========================================================================

    fun comprarIngresso(request: IngressoRequest): IngressoResponse {
        val evento = eventoRepository.findById(request.eventoId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado") }

        // Validar capacidade
        val ingressosVendidos = ingressoRepository.countIngressosPagos(evento.id!!)
        if (ingressosVendidos >= evento.capacidadePublico) {
            throw IllegalArgumentException("Evento esgotado! Capacidade máxima atingida.")
        }

        // Determinar preço baseado no tipo
        val preco = when (request.tipo) {
            TipoIngresso.VIP -> evento.precoIngressoVip ?: throw IllegalArgumentException("Ingressos VIP não disponíveis para este evento")
            TipoIngresso.NORMAL -> evento.precoIngresso
            TipoIngresso.IMPRENSA, TipoIngresso.CORTESIA -> 0.0
        }

        // Gerar código único
        val codigo = gerarCodigoIngresso()

        val ingresso = Ingresso(
            evento = evento,
            codigo = codigo,
            nomeComprador = request.nomeComprador,
            emailComprador = request.emailComprador,
            cpfComprador = request.cpfComprador,
            telefoneComprador = request.telefoneComprador,
            tipo = request.tipo,
            status = StatusIngresso.PENDENTE,
            preco = preco,
            assento = request.assento,
            setor = request.setor,
            dataCompra = LocalDateTime.now()
        )

        return ingressoRepository.save(ingresso).toResponse()
    }

    // =========================================================================
    // CONFIRMAR PAGAMENTO (ADMIN ou sistema de pagamento)
    // =========================================================================

    fun confirmarPagamento(id: Long): IngressoResponse {
        val ingresso = ingressoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Ingresso não encontrado") }

        if (ingresso.status == StatusIngresso.PAGO) {
            throw IllegalArgumentException("Ingresso já foi pago")
        }

        if (ingresso.status == StatusIngresso.CANCELADO) {
            throw IllegalArgumentException("Ingresso cancelado não pode ser pago")
        }

        ingresso.status = StatusIngresso.PAGO
        ingresso.dataPagamento = LocalDateTime.now()
        ingresso.qrCode = gerarQRCode(ingresso.codigo)

        return ingressoRepository.save(ingresso).toResponse()
    }

    // =========================================================================
    // VALIDAR INGRESSO NA ENTRADA DO EVENTO
    // =========================================================================

    fun validarIngresso(codigo: String): IngressoResponse {
        val ingresso = ingressoRepository.findByCodigo(codigo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Ingresso não encontrado")

        if (ingresso.status != StatusIngresso.PAGO) {
            throw IllegalArgumentException("Ingresso não está pago. Status: ${ingresso.status}")
        }

        if (ingresso.status == StatusIngresso.UTILIZADO) {
            throw IllegalArgumentException("Ingresso já foi utilizado em ${ingresso.dataUtilizacao}")
        }

        ingresso.status = StatusIngresso.UTILIZADO
        ingresso.dataUtilizacao = LocalDateTime.now()

        return ingressoRepository.save(ingresso).toResponse()
    }

    // =========================================================================
    // BUSCAR E LISTAR
    // =========================================================================

    fun buscarPorId(id: Long): IngressoResponse {
        val ingresso = ingressoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Ingresso não encontrado") }
        return ingresso.toResponse()
    }

    fun buscarPorCodigo(codigo: String): IngressoResponse {
        val ingresso = ingressoRepository.findByCodigo(codigo)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Ingresso não encontrado")
        return ingresso.toResponse()
    }

    fun listarPorEvento(eventoId: Long): List<IngressoResponse> {
        return ingressoRepository.findByEventoId(eventoId).map { it.toResponse() }
    }

    fun listarPorEmail(email: String): List<IngressoResponse> {
        return ingressoRepository.findByEmailComprador(email).map { it.toResponse() }
    }

    fun listarPorStatus(status: StatusIngresso): List<IngressoResponse> {
        return ingressoRepository.findByStatus(status).map { it.toResponse() }
    }

    fun listarPorEventoEStatus(eventoId: Long, status: StatusIngresso): List<IngressoResponse> {
        return ingressoRepository.findByEventoIdAndStatus(eventoId, status).map { it.toResponse() }
    }

    // =========================================================================
    // CANCELAR INGRESSO (apenas se não pago)
    // =========================================================================

    fun cancelarIngresso(id: Long) {
        val ingresso = ingressoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Ingresso não encontrado") }

        if (ingresso.status == StatusIngresso.PAGO) {
            throw IllegalArgumentException("Ingresso já pago não pode ser cancelado. Entre em contato com o suporte.")
        }

        if (ingresso.status == StatusIngresso.UTILIZADO) {
            throw IllegalArgumentException("Ingresso já utilizado não pode ser cancelado")
        }

        ingresso.status = StatusIngresso.CANCELADO
        ingressoRepository.save(ingresso)
    }

    // =========================================================================
    // ESTATÍSTICAS E RECEITA
    // =========================================================================

    fun contarIngressos(eventoId: Long): Long {
        return ingressoRepository.countByEventoId(eventoId)
    }

    fun contarIngressosPagos(eventoId: Long): Long {
        return ingressoRepository.countIngressosPagos(eventoId)
    }

    fun calcularReceita(eventoId: Long): Double {
        return ingressoRepository.calcularReceitaEvento(eventoId) ?: 0.0
    }

    // =========================================================================
    // UTILITÁRIOS
    // =========================================================================

    private fun gerarCodigoIngresso(): String {
        // Gera um código único no formato: INGR-XXXX-XXXX-XXXX
        val uuid = UUID.randomUUID().toString().uppercase().replace("-", "")
        return "INGR-${uuid.substring(0, 4)}-${uuid.substring(4, 8)}-${uuid.substring(8, 12)}"
    }

    private fun gerarQRCode(codigo: String): String {
        // Retorna uma URL para geração de QR Code (pode ser integrado com biblioteca QR Code)
        // Por ora, retorna apenas o código base64 simulado
        return "QR_$codigo"
    }
}
