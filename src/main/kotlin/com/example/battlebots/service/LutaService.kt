package com.example.battlebots.service

import com.example.battlebots.dto.*
import com.example.battlebots.model.Luta
import com.example.battlebots.repository.*
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.Duration
import java.time.LocalDateTime

/**
 * Service para gerenciamento de Lutas entre robôs.
 */
@Service
@Transactional
class LutaService(
    private val lutaRepository: LutaRepository,
    private val eventoRepository: EventoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val roboRepository: RoboRepository
) {

    // =========================================================================
    // CONVERSÃO: Luta -> LutaResponse
    // =========================================================================

    private fun Luta.toResponse(): LutaResponse {
        val duracaoFormatada = this.tempoDuracaoSegundos?.let { segundos ->
            val minutos = segundos / 60
            val segs = segundos % 60
            "${minutos}m ${segs}s"
        }

        return LutaResponse(
            id = this.id,
            eventoId = this.evento.id!!,
            eventoNome = this.evento.nome,
            categoriaId = this.categoria.id!!,
            categoriaNome = this.categoria.nome,
            robo1 = this.robo1.toResumo(),
            robo2 = this.robo2.toResumo(),
            vencedorId = this.vencedor?.id,
            vencedorNome = this.vencedor?.nome,
            numeroLuta = this.numeroLuta,
            fase = this.fase,
            chave = this.chave,
            status = this.status,
            horarioPrevisto = this.horarioPrevisto,
            horarioInicio = this.horarioInicio,
            horarioFim = this.horarioFim,
            tipoVitoria = this.tipoVitoria,
            tempoDuracaoSegundos = this.tempoDuracaoSegundos,
            duracaoFormatada = duracaoFormatada,
            pontosRobo1 = this.pontosRobo1,
            pontosRobo2 = this.pontosRobo2,
            resumoLuta = this.resumoLuta,
            observacoes = this.observacoes,
            videoUrl = this.videoUrl
        )
    }

    private fun com.example.battlebots.model.Robo.toResumo(): RoboResumoResponse {
        return RoboResumoResponse(
            id = this.id!!,
            nome = this.nome,
            apelido = this.apelido,
            imagemUrl = this.imagemUrl,
            nomeEquipe = this.competidor.nomeEquipe.ifBlank { "Sem Equipe" },
            vitorias = this.vitorias,
            derrotas = this.derrotas,
            knockouts = this.knockouts
        )
    }

    // =========================================================================
    // CRIAR LUTA (ADMIN)
    // =========================================================================

    fun criarLuta(request: LutaRequest): LutaResponse {
        val evento = eventoRepository.findById(request.eventoId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado") }
        val categoria = categoriaRepository.findById(request.categoriaId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada") }
        val robo1 = roboRepository.findById(request.robo1Id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô 1 não encontrado") }
        val robo2 = roboRepository.findById(request.robo2Id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô 2 não encontrado") }

        // Validações
        if (robo1.id == robo2.id) throw IllegalArgumentException("Um robô não pode lutar contra si mesmo")
        if (robo1.categoria.id != categoria.id) throw IllegalArgumentException("Robô 1 não pertence a esta categoria")
        if (robo2.categoria.id != categoria.id) throw IllegalArgumentException("Robô 2 não pertence a esta categoria")

        val luta = Luta(
            evento = evento,
            categoria = categoria,
            robo1 = robo1,
            robo2 = robo2,
            numeroLuta = request.numeroLuta,
            fase = request.fase,
            chave = request.chave,
            horarioPrevisto = request.horarioPrevisto,
            status = StatusLuta.AGENDADA,
            dataHora = request.horarioPrevisto ?: LocalDateTime.now()
        )

        return lutaRepository.save(luta).toResponse()
    }

    // =========================================================================
    // ATUALIZAR LUTA (ADMIN)
    // =========================================================================

    fun atualizarLuta(id: Long, request: LutaRequest): LutaResponse {
        val luta = lutaRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Luta não encontrada") }

        if (luta.status == StatusLuta.FINALIZADA) {
            throw IllegalArgumentException("Luta já finalizada não pode ser alterada")
        }

        val evento = eventoRepository.findById(request.eventoId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado") }
        val categoria = categoriaRepository.findById(request.categoriaId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada") }
        val robo1 = roboRepository.findById(request.robo1Id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô 1 não encontrado") }
        val robo2 = roboRepository.findById(request.robo2Id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô 2 não encontrado") }

        luta.evento = evento
        luta.categoria = categoria
        luta.robo1 = robo1
        luta.robo2 = robo2
        luta.numeroLuta = request.numeroLuta
        luta.fase = request.fase
        luta.chave = request.chave
        luta.horarioPrevisto = request.horarioPrevisto
        luta.dataHora = request.horarioPrevisto ?: luta.dataHora

        return lutaRepository.save(luta).toResponse()
    }

    // =========================================================================
    // INICIAR LUTA
    // =========================================================================

    fun iniciarLuta(id: Long): LutaResponse {
        val luta = lutaRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Luta não encontrada") }

        if (luta.status != StatusLuta.AGENDADA) {
            throw IllegalArgumentException("Luta não está agendada (status: ${luta.status})")
        }

        luta.status = StatusLuta.EM_ANDAMENTO
        luta.horarioInicio = LocalDateTime.now()

        return lutaRepository.save(luta).toResponse()
    }

    // =========================================================================
    // FINALIZAR LUTA (ADMIN)
    // =========================================================================

    fun finalizarLuta(id: Long, request: FinalizarLutaRequest): LutaResponse {
        val luta = lutaRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Luta não encontrada") }

        if (luta.status == StatusLuta.FINALIZADA) {
            throw IllegalArgumentException("Luta já foi finalizada")
        }

        val agora = LocalDateTime.now()
        luta.status = StatusLuta.FINALIZADA
        luta.horarioFim = agora
        luta.tipoVitoria = request.tipoVitoria
        luta.pontosRobo1 = request.pontosRobo1
        luta.pontosRobo2 = request.pontosRobo2
        luta.resumoLuta = request.resumoLuta
        luta.observacoes = request.observacoes

        // Calcular duração se horário de início foi registrado
        if (luta.horarioInicio != null) {
            val duracao = Duration.between(luta.horarioInicio, agora)
            luta.tempoDuracaoSegundos = duracao.seconds.toInt()
        } else {
            luta.tempoDuracaoSegundos = request.tempoDuracaoSegundos
        }

        // Determinar vencedor e atualizar estatísticas
        when {
            request.vencedorId == null -> {
                // EMPATE
                luta.vencedor = null
                luta.robo1.empates++
                luta.robo2.empates++
            }
            request.vencedorId == luta.robo1.id -> {
                // ROBÔ 1 VENCEU
                luta.vencedor = luta.robo1
                luta.robo1.vitorias++
                luta.robo2.derrotas++
                if (request.tipoVitoria == TipoVitoria.KNOCKOUT) {
                    luta.robo1.knockouts++
                }
            }
            request.vencedorId == luta.robo2.id -> {
                // ROBÔ 2 VENCEU
                luta.vencedor = luta.robo2
                luta.robo2.vitorias++
                luta.robo1.derrotas++
                if (request.tipoVitoria == TipoVitoria.KNOCKOUT) {
                    luta.robo2.knockouts++
                }
            }
            else -> {
                throw IllegalArgumentException("Vencedor não participa desta luta")
            }
        }

        // Salvar robôs com estatísticas atualizadas
        roboRepository.save(luta.robo1)
        roboRepository.save(luta.robo2)

        return lutaRepository.save(luta).toResponse()
    }

    // =========================================================================
    // BUSCAR E LISTAR
    // =========================================================================

    fun buscarPorId(id: Long): LutaResponse {
        val luta = lutaRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Luta não encontrada") }
        return luta.toResponse()
    }

    fun listarTodas(): List<LutaResponse> {
        return lutaRepository.findAll().map { it.toResponse() }
    }

    fun listarPorEvento(eventoId: Long): List<LutaResponse> {
        return lutaRepository.findByEventoId(eventoId).map { it.toResponse() }
    }

    fun listarPorEventoOrdenado(eventoId: Long): List<LutaResponse> {
        return lutaRepository.findByEventoOrdenadoPorHorario(eventoId).map { it.toResponse() }
    }

    fun listarPorCategoria(categoriaId: Long): List<LutaResponse> {
        return lutaRepository.findByCategoriaId(categoriaId).map { it.toResponse() }
    }

    fun listarPorRobo(roboId: Long): List<LutaResponse> {
        return lutaRepository.findByRobo(roboId).map { it.toResponse() }
    }

    fun listarVitoriasPorRobo(roboId: Long): List<LutaResponse> {
        return lutaRepository.findVitoriasByRobo(roboId).map { it.toResponse() }
    }

    fun listarPorStatus(status: StatusLuta): List<LutaResponse> {
        return lutaRepository.findByStatus(status).map { it.toResponse() }
    }

    fun listarPorEventoEStatus(eventoId: Long, status: StatusLuta): List<LutaResponse> {
        return lutaRepository.findByEventoIdAndStatus(eventoId, status).map { it.toResponse() }
    }

    fun listarPorEventoEFase(eventoId: Long, fase: String): List<LutaResponse> {
        return lutaRepository.findByEventoAndFase(eventoId, fase).map { it.toResponse() }
    }

    // =========================================================================
    // DELETAR (apenas se não iniciada)
    // =========================================================================

    fun deletarLuta(id: Long) {
        val luta = lutaRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Luta não encontrada") }

        if (luta.status != StatusLuta.AGENDADA) {
            throw IllegalStateException("Apenas lutas agendadas podem ser deletadas")
        }

        lutaRepository.delete(luta)
    }
}
