package com.example.battlebots.service

import com.example.battlebots.dto.*
import com.example.battlebots.model.Evento
import com.example.battlebots.repository.CategoriaRepository
import com.example.battlebots.repository.EventoRepository
import com.example.battlebots.repository.IngressoRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

/**
 * Service para gerenciamento de Eventos de combate de robos.
 *
 * Funcionalidades:
 * - Criar, atualizar, listar e deletar eventos
 * - Gerenciar status dos eventos (INSCRICOES_ABERTAS, EM_ANDAMENTO, FINALIZADO, etc)
 * - Associar categorias aos eventos
 * - Consultar eventos futuros, em andamento, com inscricoes abertas
 */
@Service
@Transactional
class EventoService(
    private val eventoRepository: EventoRepository,
    private val categoriaRepository: CategoriaRepository,
    private val ingressoRepository: IngressoRepository
) {

    /**
     * Converte Categoria para CategoriaResponse (helper function)
     */
    private fun com.example.battlebots.model.Categoria.toCategoriaResponse(): CategoriaResponse {
        return CategoriaResponse(
            id = this.id!!,
            nome = this.nome,
            descricao = this.descricao,
            pesoMinimo = this.pesoMinimo,
            pesoMaximo = this.pesoMaximo,
            alturaMaxima = this.alturaMaxima,
            larguraMaxima = this.larguraMaxima,
            comprimentoMaximo = this.comprimentoMaximo,
            permiteFogo = this.permiteFogo,
            permiteAgua = this.permiteAgua,
            permiteProjeteis = this.permiteProjeteis,
            permiteEletricidade = this.permiteEletricidade,
            permiteLaminasRotativas = this.permiteLaminasRotativas,
            permitePneumaticos = this.permitePneumaticos,
            permiteQuimicos = this.permiteQuimicos,
            duracaoLutaMinutos = this.duracaoLutaMinutos,
            ativa = this.ativa,
            totalRobos = this.robos.size
        )
    }

    /**
     * Converte Evento para EventoResponse (DTO)
     */
    private fun Evento.toResponse(): EventoResponse {
        val ingressosVendidos = ingressoRepository.countByEventoId(this.id!!)

        return EventoResponse(
            id = this.id!!,
            nome = this.nome,
            descricao = this.descricao,
            local = this.local,
            endereco = this.endereco,
            cidade = this.cidade,
            estado = this.estado,
            pais = this.pais,
            dataInicio = this.dataInicio,
            dataFim = this.dataFim,
            dataInicioInscricoes = this.dataInicioInscricoes,
            dataFimInscricoes = this.dataFimInscricoes,
            capacidadePublico = this.capacidadePublico,
            ingressosVendidos = ingressosVendidos.toInt(),
            ingressosDisponiveis = (this.capacidadePublico - ingressosVendidos).toInt(),
            precoIngresso = this.precoIngresso,
            precoIngressoVip = this.precoIngressoVip,
            maxCompetidores = this.maxCompetidores,
            regrasGerais = this.regrasGerais,
            premiacao = this.premiacao,
            imagemUrl = this.imagemUrl,
            bannerUrl = this.bannerUrl,
            status = this.status,
            dataCriacao = this.dataCriacao,
            categorias = this.categorias.map { it.toCategoriaResponse() },
            inscricoesAbertas = this.status == StatusEvento.INSCRICOES_ABERTAS,
            totalInscricoes = this.inscricoes.size,
            totalLutas = this.lutas.size
        )
    }

    /**
     * Cria um novo evento.
     * Admin only.
     */
    fun criarEvento(request: EventoRequest): EventoResponse {
        // Validar datas
        validarDatasEvento(request)

        // Buscar categorias
        val categorias = if (request.categoriasIds.isNotEmpty()) {
            categoriaRepository.findAllById(request.categoriasIds)
                .also {
                    if (it.size != request.categoriasIds.size) {
                        throw IllegalArgumentException("Uma ou mais categorias não foram encontradas.")
                    }
                }
        } else {
            emptyList()
        }

        // Criar evento
        val evento = Evento(
            nome = request.nome,
            descricao = request.descricao ?: "",
            local = request.local,
            endereco = request.endereco,
            cidade = request.cidade,
            estado = request.estado,
            pais = request.pais,
            dataInicio = request.dataInicio,
            dataFim = request.dataFim ?: request.dataInicio.plusDays(1),
            dataInicioInscricoes = request.dataInicioInscricoes ?: LocalDateTime.now(),
            dataFimInscricoes = request.dataFimInscricoes ?: request.dataInicio.minusDays(7),
            capacidadePublico = request.capacidadePublico,
            precoIngresso = request.precoIngresso,
            precoIngressoVip = request.precoIngressoVip,
            maxCompetidores = request.maxCompetidores,
            regrasGerais = request.regrasGerais,
            premiacao = request.premiacao,
            imagemUrl = request.imagemUrl,
            bannerUrl = request.bannerUrl,
            status = StatusEvento.INSCRICOES_ABERTAS
        )

        // Adicionar categorias
        evento.categorias.addAll(categorias)

        // Salvar
        val eventoSalvo = eventoRepository.save(evento)
        return eventoSalvo.toResponse()
    }

    /**
     * Atualiza um evento existente.
     * Admin only.
     */
    fun atualizarEvento(id: Long, request: EventoRequest): EventoResponse {
        val evento = eventoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento com ID $id não encontrado.") }

        // Validar datas
        validarDatasEvento(request)

        // Buscar categorias
        val categorias = if (request.categoriasIds.isNotEmpty()) {
            categoriaRepository.findAllById(request.categoriasIds)
                .also {
                    if (it.size != request.categoriasIds.size) {
                        throw IllegalArgumentException("Uma ou mais categorias não foram encontradas.")
                    }
                }
        } else {
            emptyList()
        }

        // Atualizar campos
        evento.apply {
            nome = request.nome
            descricao = request.descricao ?: ""
            local = request.local
            endereco = request.endereco
            cidade = request.cidade
            estado = request.estado
            pais = request.pais
            dataInicio = request.dataInicio
            dataFim = request.dataFim ?: request.dataInicio.plusDays(1)
            dataInicioInscricoes = request.dataInicioInscricoes ?: LocalDateTime.now()
            dataFimInscricoes = request.dataFimInscricoes ?: request.dataInicio.minusDays(7)
            capacidadePublico = request.capacidadePublico
            precoIngresso = request.precoIngresso
            precoIngressoVip = request.precoIngressoVip
            maxCompetidores = request.maxCompetidores
            regrasGerais = request.regrasGerais
            premiacao = request.premiacao
            imagemUrl = request.imagemUrl
            bannerUrl = request.bannerUrl

            // Atualizar categorias
            this.categorias.clear()
            this.categorias.addAll(categorias)
        }

        val eventoSalvo = eventoRepository.save(evento)
        return eventoSalvo.toResponse()
    }

    /**
     * Busca evento por ID.
     */
    fun buscarPorId(id: Long): EventoResponse {
        return eventoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento com ID $id não encontrado.") }
            .toResponse()
    }

    /**
     * Lista todos os eventos.
     */
    fun listarTodos(): List<EventoResponse> {
        return eventoRepository.findAll().map { it.toResponse() }
    }

    /**
     * Lista eventos futuros (data de inicio >= hoje).
     */
    fun listarEventosFuturos(): List<EventoResponse> {
        return eventoRepository.findEventosFuturos().map { it.toResponse() }
    }

    /**
     * Lista eventos com inscricoes abertas.
     */
    fun listarEventosComInscricoesAbertas(): List<EventoResponse> {
        return eventoRepository.findEventosComInscricoesAbertas().map { it.toResponse() }
    }

    /**
     * Lista eventos em andamento.
     */
    fun listarEventosEmAndamento(): List<EventoResponse> {
        return eventoRepository.findEventosEmAndamento().map { it.toResponse() }
    }

    /**
     * Lista eventos por categoria.
     */
    fun listarEventosPorCategoria(categoriaId: Long): List<EventoResponse> {
        // Verificar se categoria existe
        if (!categoriaRepository.existsById(categoriaId)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Categoria com ID $categoriaId não encontrada.")
        }

        return eventoRepository.findByCategoria(categoriaId).map { it.toResponse() }
    }

    /**
     * Atualiza o status de um evento.
     * Admin only.
     */
    fun atualizarStatus(id: Long, status: StatusEvento): EventoResponse {
        val evento = eventoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento com ID $id não encontrado.") }

        evento.status = status
        val eventoSalvo = eventoRepository.save(evento)
        return eventoSalvo.toResponse()
    }

    /**
     * Deleta um evento.
     * Admin only.
     *
     * IMPORTANTE: Verificar se há inscricoes ou lutas antes de deletar.
     */
    fun deletarEvento(id: Long) {
        val evento = eventoRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Evento com ID $id não encontrado.") }

        // Verificar se há inscricoes ou lutas
        if (evento.inscricoes.isNotEmpty()) {
            throw IllegalStateException("Não é possível deletar evento com inscrições existentes. Cancele as inscrições primeiro.")
        }

        if (evento.lutas.isNotEmpty()) {
            throw IllegalStateException("Não é possível deletar evento com lutas existentes. Delete as lutas primeiro.")
        }

        eventoRepository.delete(evento)
    }

    // =========================================================================
    // MÉTODOS AUXILIARES
    // =========================================================================

    /**
     * Valida as datas do evento.
     */
    private fun validarDatasEvento(request: EventoRequest) {
        val dataFim = request.dataFim ?: request.dataInicio.plusDays(1)

        // Data de fim deve ser >= data de inicio
        if (dataFim.isBefore(request.dataInicio)) {
            throw IllegalArgumentException("A data de término do evento não pode ser anterior à data de início.")
        }

        // Se informou datas de inscricao, validar
        request.dataInicioInscricoes?.let { inicio ->
            request.dataFimInscricoes?.let { fim ->
                if (fim.isBefore(inicio)) {
                    throw IllegalArgumentException("A data de término das inscrições não pode ser anterior à data de início das inscrições.")
                }

                if (fim.isAfter(request.dataInicio)) {
                    throw IllegalArgumentException("As inscrições devem encerrar antes do início do evento.")
                }
            }
        }
    }
}
