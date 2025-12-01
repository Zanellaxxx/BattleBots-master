package com.example.battlebots.service

import com.example.battlebots.dto.*
import com.example.battlebots.model.Inscricao
import com.example.battlebots.repository.*
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

/**
 * Service para gerenciamento de Inscricoes de competidores em eventos.
 */
@Service
@Transactional
class InscricaoService(
    private val inscricaoRepository: InscricaoRepository,
    private val eventoRepository: EventoRepository,
    private val roboRepository: RoboRepository,
    private val competidorRepository: CompetidorRepository,
    private val categoriaRepository: CategoriaRepository
) {

    private fun Inscricao.toResponse(): InscricaoResponse = InscricaoResponse(
        id = this.id,
        competidorId = this.competidor.id!!,
        competidorNome = this.competidor.nome,
        nomeEquipe = this.competidor.nomeEquipe.ifBlank { "Sem Equipe" },
        roboId = this.robo.id!!,
        roboNome = this.robo.nome,
        eventoId = this.evento.id!!,
        eventoNome = this.evento.nome,
        categoriaAtribuidaId = this.categoriaAtribuida?.id,
        categoriaAtribuidaNome = this.categoriaAtribuida?.nome,
        status = StatusInscricao.valueOf(this.status),
        dataInscricao = this.dataInscricao,
        dataAvaliacao = this.dataAvaliacao,
        observacoesCompetidor = this.observacoesCompetidor,
        observacoesAdmin = this.observacoesAdmin,
        motivoRejeicao = this.motivoRejeicao,
        taxaInscricao = this.taxaInscricao,
        taxaPaga = this.taxaPaga,
        seed = this.seed
    )

    fun criarInscricao(request: InscricaoRequest, competidorId: Long): InscricaoResponse {
        val competidor = competidorRepository.findById(competidorId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Competidor não encontrado") }
        val evento = eventoRepository.findById(request.eventoId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado") }
        val robo = roboRepository.findById(request.roboId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô não encontrado") }

        if (robo.competidor.id != competidorId) throw IllegalArgumentException("Este robô não pertence ao competidor")
        if (evento.status != StatusEvento.INSCRICOES_ABERTAS) throw IllegalArgumentException("Evento não está aceitando inscrições")

        val agora = LocalDateTime.now()
        evento.dataFimInscricoes?.let { if (agora.isAfter(it)) throw IllegalArgumentException("Período de inscrições encerrado") }

        if (inscricaoRepository.findByEventoIdAndRoboId(request.eventoId, request.roboId) != null) {
            throw IllegalArgumentException("Robô já inscrito neste evento")
        }

        val inscricao = Inscricao(
            competidor = competidor,
            evento = evento,
            robo = robo,
            status = StatusInscricao.PENDENTE.name,
            dataInscricao = LocalDateTime.now(),
            observacoesCompetidor = request.observacoesCompetidor,
            taxaInscricao = evento.precoIngresso,
            taxaPaga = false
        )

        return inscricaoRepository.save(inscricao).toResponse()
    }

    fun avaliarInscricao(id: Long, request: AvaliarInscricaoRequest): InscricaoResponse {
        val inscricao = inscricaoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada") }

        if (inscricao.status != StatusInscricao.PENDENTE.name) throw IllegalArgumentException("Inscrição já avaliada")

        if (request.aprovado) {
            val categoria = categoriaRepository.findById(request.categoriaId ?: throw IllegalArgumentException("Categoria obrigatória"))
                .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria não encontrada") }
            inscricao.status = StatusInscricao.APROVADA.name
            inscricao.categoriaAtribuida = categoria
        } else {
            inscricao.status = StatusInscricao.REJEITADA.name
            inscricao.motivoRejeicao = request.motivoRejeicao ?: throw IllegalArgumentException("Motivo obrigatório")
        }
        inscricao.dataAvaliacao = LocalDateTime.now()
        inscricao.observacoesAdmin = request.observacoes

        return inscricaoRepository.save(inscricao).toResponse()
    }

    fun buscarPorId(id: Long) = inscricaoRepository.findById(id)
        .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada") }.toResponse()

    fun listarPorCompetidor(competidorId: Long) = inscricaoRepository.findByCompetidorId(competidorId).map { it.toResponse() }
    fun listarPorEvento(eventoId: Long) = inscricaoRepository.findByEventoId(eventoId).map { it.toResponse() }
    fun listarPorEventoECategoria(eventoId: Long, categoriaId: Long) =
        inscricaoRepository.findByEventoIdAndCategoriaAtribuidaId(eventoId, categoriaId).map { it.toResponse() }
    fun listarPendentes(eventoId: Long) =
        inscricaoRepository.findByEventoIdAndStatus(eventoId, StatusInscricao.PENDENTE.name).map { it.toResponse() }

    fun cancelarInscricao(id: Long, competidorId: Long) {
        val inscricao = inscricaoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Inscrição não encontrada") }
        if (inscricao.competidor.id != competidorId) throw ResponseStatusException(HttpStatus.FORBIDDEN, "Sem permissão")
        if (inscricao.status != StatusInscricao.PENDENTE.name) throw IllegalArgumentException("Inscrição já avaliada")
        inscricaoRepository.delete(inscricao)
    }
}
