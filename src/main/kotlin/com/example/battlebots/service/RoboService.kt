package com.example.battlebots.service

import com.example.battlebots.dto.RoboRequest
import com.example.battlebots.dto.RoboResponse
import com.example.battlebots.dto.StatusRobo
import com.example.battlebots.model.Robo

import com.example.battlebots.repository.CompetidorRepository
import com.example.battlebots.repository.RoboRepository
import com.example.battlebots.repository.CategoriaRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException

@Service
class RoboService(
    private val roboRepository: RoboRepository,
    private val competidorRepository: CompetidorRepository,
    private val categoriaRepository: CategoriaRepository
) {

    // Função auxiliar para mapear Entidade -> Response DTO
    private fun Robo.toResponseDto(): RoboResponse {
        val totalLutas = this.vitorias + this.derrotas + this.empates

        return RoboResponse(
            id = this.id!!,
            nome = this.nome,
            descricao = this.descricao,
            apelido = this.apelido,
            peso = this.peso,
            altura = this.altura,
            largura = this.largura,
            comprimento = this.comprimento,
            potencia = this.potencia,
            velocidadeMaxima = this.velocidadeMaxima,
            tipoLocomocao = this.tipoLocomocao,
            tipoArmaPrincipal = this.tipoArmaPrincipal,
            tipoArmaSecundaria = this.tipoArmaSecundaria,
            usaFogo = this.usaFogo,
            usaAgua = this.usaAgua,
            usaProjeteis = this.usaProjeteis,
            usaEletricidade = this.usaEletricidade,
            usaLaminasRotativas = this.usaLaminasRotativas,
            usaPneumaticos = this.usaPneumaticos,
            usaQuimicos = this.usaQuimicos,
            materialChassi = this.materialChassi,
            materialArmadura = this.materialArmadura,
            imagemUrl = this.imagemUrl,

            // Estatísticas
            vitorias = this.vitorias,
            derrotas = this.derrotas,
            empates = this.empates,
            knockouts = this.knockouts,
            taxaVitorias = this.taxaVitorias,
            totalLutas = totalLutas,

            status = this.status,
            dataCadastro = this.dataCadastro,

            // Relacionamento com Competidor
            competidorId = this.competidor.id!!,
            competidorNome = this.competidor.nome,
            nomeEquipe = this.competidor.nomeEquipe.ifBlank { "Sem Equipe" },

            // Relacionamento com Categoria
            categoriaId = this.categoria.id!!,
            categoriaNome = this.categoria.nome,
            categoriaPesoMaximo = this.categoria.pesoMaximo
        )
    }

    // =========================================================================
    // CRUD
    // =========================================================================

    /**
     * Cria um novo robô, verificando se o nome é único e se o competidor/categoria existe.
     */
    fun criarRobo(request: RoboRequest, competidorId: Long): RoboResponse {
        // 1. Validação de Unicidade
        if (roboRepository.existsByNomeIgnoreCase(request.nome)) {
            throw IllegalArgumentException("Já existe um robô com o nome '${request.nome}'. Escolha outro nome.")
        }

        // 2. Buscar Competidor
        val competidor = competidorRepository.findById(competidorId)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Competidor não encontrado.") }

        // 3. Buscar Categoria
        val categoria = categoriaRepository.findById(request.categoriaId)
            .orElseThrow { IllegalArgumentException("Categoria com ID ${request.categoriaId} não encontrada.") }

        // 4. Validação de Dimensões
        // Esta validação deve usar a Categoria para verificar os limites.
        if (request.peso > categoria.pesoMaximo) {
            throw IllegalArgumentException("O peso do robô (${request.peso}kg) excede o limite da categoria '${categoria.nome}' (${categoria.pesoMaximo}kg).")
        }

        categoria.alturaMaxima?.let { alturaMax ->
            if (request.altura > alturaMax) {
                throw IllegalArgumentException("A altura do robô (${request.altura}cm) excede o limite da categoria '${categoria.nome}' (${alturaMax}cm).")
            }
        }

        categoria.larguraMaxima?.let { larguraMax ->
            if (request.largura > larguraMax) {
                throw IllegalArgumentException("A largura do robô (${request.largura}cm) excede o limite da categoria '${categoria.nome}' (${larguraMax}cm).")
            }
        }

        categoria.comprimentoMaximo?.let { comprimentoMax ->
            if (request.comprimento > comprimentoMax) {
                throw IllegalArgumentException("O comprimento do robô (${request.comprimento}cm) excede o limite da categoria '${categoria.nome}' (${comprimentoMax}cm).")
            }
        }

        // 5. Mapear DTO para Entidade
        val novoRobo = Robo(
            nome = request.nome,
            categoria = categoria,
            competidor = competidor,
            status = StatusRobo.EM_CONSTRUCAO, // Inicia em construção
            peso = request.peso,
            altura = request.altura,
            largura = request.largura,
            comprimento = request.comprimento,
            vitorias = 0,
            derrotas = 0,
            empates = 0
        )

        // 6. Salvar e Retornar
        val roboSalvo = roboRepository.save(novoRobo)
        return roboSalvo.toResponseDto()
    }

    /**
     * Atualiza um robô existente, garantindo que o competidor autenticado é o dono.
     */
    fun atualizarRobo(id: Long, request: RoboRequest, competidorId: Long): RoboResponse {
        val roboExistente = roboRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô com ID $id não encontrado.") }

        // 1. Verificação de Permissão (Dono do Robô)
        if (roboExistente.competidor.id != competidorId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Não tem permissão para atualizar este robô.")
        }

        // 2. Validação de Unicidade de Nome (se o nome mudou)
        if (request.nome != roboExistente.nome && roboRepository.existsByNomeIgnoreCase(request.nome)) {
            throw IllegalArgumentException("Já existe outro robô com o nome '${request.nome}'.")
        }

        // 3. Buscar Categoria (se mudou)
        val novaCategoria = if (request.categoriaId != roboExistente.categoria.id) {
            categoriaRepository.findById(request.categoriaId)
                .orElseThrow { IllegalArgumentException("Categoria com ID ${request.categoriaId} não encontrada.") }
        } else {
            roboExistente.categoria
        }

        // 4. Validação de Dimensões (contra a nova categoria)
        if (request.peso > novaCategoria.pesoMaximo) {
            throw IllegalArgumentException("O peso do robô (${request.peso}kg) excede o limite da categoria '${novaCategoria.nome}' (${novaCategoria.pesoMaximo}kg).")
        }

        novaCategoria.alturaMaxima?.let { alturaMax ->
            if (request.altura > alturaMax) {
                throw IllegalArgumentException("A altura do robô (${request.altura}cm) excede o limite da categoria '${novaCategoria.nome}' (${alturaMax}cm).")
            }
        }

        novaCategoria.larguraMaxima?.let { larguraMax ->
            if (request.largura > larguraMax) {
                throw IllegalArgumentException("A largura do robô (${request.largura}cm) excede o limite da categoria '${novaCategoria.nome}' (${larguraMax}cm).")
            }
        }

        novaCategoria.comprimentoMaximo?.let { comprimentoMax ->
            if (request.comprimento > comprimentoMax) {
                throw IllegalArgumentException("O comprimento do robô (${request.comprimento}cm) excede o limite da categoria '${novaCategoria.nome}' (${comprimentoMax}cm).")
            }
        }

        // 5. Atualizar campos
        val roboAtualizado = roboExistente.apply {
            nome = request.nome
            categoria = novaCategoria
            peso = request.peso
            altura = request.altura
            largura = request.largura
            comprimento = request.comprimento
            status = request.status ?: this.status // Permite mudar status opcionalmente
        }

        // 6. Salvar e Retornar
        val roboSalvo = roboRepository.save(roboAtualizado)
        return roboSalvo.toResponseDto()
    }

    /**
     * Deleta um robô, garantindo que o competidor autenticado é o dono.
     */
    fun deletarRobo(id: Long, competidorId: Long) {
        val roboExistente = roboRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô com ID $id não encontrado.") }

        // 1. Verificação de Permissão (Dono do Robô)
        if (roboExistente.competidor.id != competidorId) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN, "Não tem permissão para deletar este robô.")
        }

        // 2. Deletar
        roboRepository.delete(roboExistente)
    }

    /**
     * Busca um robô pelo ID.
     */
    fun buscarRoboPorId(id: Long): RoboResponse {
        return roboRepository.findById(id)
            .orElseThrow { ResponseStatusException(HttpStatus.NOT_FOUND, "Robô com ID $id não encontrado.") }
            .toResponseDto()
    }

    // =========================================================================
    // LISTAGEM E BUSCA (Funções que faltavam)
    // =========================================================================

    /**
     * LISTA TODOS OS ROBÔS
     * (Usado pelo Controller GET /api/robos, geralmente requer ROLE_ADMIN)
     */
    fun listarTodosOsRobos(): List<RoboResponse> {
        return roboRepository.findAll().map { it.toResponseDto() }
    }

    /**
     * LISTA ROBÔS DE UM COMPETIDOR ESPECÍFICO
     * (Usado pelo Controller GET /api/robos/meu-time)
     */
    fun listarRobosPorCompetidor(competidorId: Long): List<RoboResponse> {
        // Verifica se o competidor existe (opcional, mas boa prática)
        if (!competidorRepository.existsById(competidorId)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "Competidor com ID $competidorId não encontrado.")
        }

        return roboRepository.findAllByCompetidorId(competidorId)
            .map { it.toResponseDto() }
    }
}