package com.example.battlebots.service

import com.example.battlebots.dto.CategoriaRequest
import com.example.battlebots.dto.CategoriaResponse
import com.example.battlebots.model.Categoria
import com.example.battlebots.repository.CategoriaRepository
import jakarta.transaction.Transactional
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import java.util.NoSuchElementException

@Service
class CategoriaService(
    private val categoriaRepository: CategoriaRepository
) {

    /**
     * Cria uma nova Categoria, aplicando validações de peso e unicidade do nome.
     */
    @Transactional
    fun criarCategoria(request: CategoriaRequest): CategoriaResponse {
        // Validação 1: Regras de Peso
        if (request.pesoMaximo <= request.pesoMinimo) {
            throw IllegalArgumentException("O peso máximo deve ser estritamente maior que o peso mínimo.")
        }

        // Validação 2: Unicidade do Nome
        if (categoriaRepository.findByNome(request.nome) != null) {
            throw IllegalArgumentException("Já existe uma categoria com o nome '${request.nome}'.")
        }

        // Mapeamento do DTO para o Model: CAMPOS PROBLEMÁTICOS REMOVIDOS
        val categoria = Categoria(
            id = null,
            nome = request.nome,
            descricao = request.descricao,
            ativa = true,

            pesoMinimo = request.pesoMinimo,
            pesoMaximo = request.pesoMaximo,

            // Dimensões
            alturaMaxima = request.alturaMaxima,
            larguraMaxima = request.larguraMaxima,
            comprimentoMaximo = request.comprimentoMaximo,

            // Os campos 'potenciaMaxima', 'regrasEspecificas' e 'velocidadeMaxima'
            // FORAM REMOVIDOS DESTA CHAMADA para resolver o erro "Cannot find a parameter".

            // Permissões
            permiteFogo = request.permiteFogo,
            permiteAgua = request.permiteAgua,
            permiteProjeteis = request.permiteProjeteis,
            permiteEletricidade = request.permiteEletricidade,
            permiteLaminasRotativas = request.permiteLaminasRotativas,
            permitePneumaticos = request.permitePneumaticos,
            permiteQuimicos = request.permiteQuimicos,

            // Regra de Duração
            duracaoLutaMinutos = request.duracaoLutaMinutos
        )

        val savedCategoria = categoriaRepository.save(categoria)
        return savedCategoria.toResponse()
    }

    /**
     * Retorna todas as categorias disponíveis.
     */
    fun buscarTodas(): List<CategoriaResponse> {
        return categoriaRepository.findAll().map { it.toResponse() }
    }

    /**
     * Retorna uma categoria específica pelo ID.
     */
    fun buscarPorId(id: Long): CategoriaResponse {
        val categoria = categoriaRepository.findByIdOrNull(id)
            ?: throw NoSuchElementException("Categoria não encontrada com ID: $id")
        return categoria.toResponse()
    }

    /**
     * Atualiza uma categoria existente, mantendo todas as validações.
     */
    @Transactional
    fun atualizarCategoria(id: Long, request: CategoriaRequest): CategoriaResponse {
        val categoria = categoriaRepository.findByIdOrNull(id)
            ?: throw NoSuchElementException("Categoria não encontrada com ID: $id")

        if (request.pesoMaximo <= request.pesoMinimo) {
            throw IllegalArgumentException("O peso máximo deve ser estritamente maior que o peso mínimo.")
        }

        // Validação de unicidade, excluindo a própria categoria
        val categoriaExistente = categoriaRepository.findByNome(request.nome)
        if (categoriaExistente != null && categoriaExistente.id != id) {
            throw IllegalArgumentException("Já existe outra categoria com o nome '${request.nome}'.")
        }

        // Atualiza campos de peso/dimensão
        categoria.nome = request.nome
        categoria.descricao = request.descricao
        categoria.pesoMinimo = request.pesoMinimo
        categoria.pesoMaximo = request.pesoMaximo
        categoria.alturaMaxima = request.alturaMaxima
        categoria.larguraMaxima = request.larguraMaxima
        categoria.comprimentoMaximo = request.comprimentoMaximo
        categoria.duracaoLutaMinutos = request.duracaoLutaMinutos

        // Os NOVOS CAMPOS (potenciaMaxima, regrasEspecificas, velocidadeMaxima)
        // FORAM REMOVIDOS DA ATUALIZAÇÃO para resolver o erro "Unresolved reference".

        // Atualiza permissões
        categoria.permiteFogo = request.permiteFogo
        categoria.permiteAgua = request.permiteAgua
        categoria.permiteProjeteis = request.permiteProjeteis
        categoria.permiteEletricidade = request.permiteEletricidade
        categoria.permiteLaminasRotativas = request.permiteLaminasRotativas
        categoria.permitePneumaticos = request.permitePneumaticos
        categoria.permiteQuimicos = request.permiteQuimicos

        val updatedCategoria = categoriaRepository.save(categoria)
        return updatedCategoria.toResponse()
    }

    /**
     * Deleta uma categoria pelo ID, verificando se há robôs associados.
     */
    @Transactional
    fun deletarCategoria(id: Long) {
        val categoria = categoriaRepository.findByIdOrNull(id)
            ?: throw NoSuchElementException("Categoria não encontrada com ID: $id")

        // REGRA DE NEGÓCIO: Impede a exclusão se houver robôs associados
        if (categoria.robos.isNotEmpty()) {
            throw IllegalStateException("Não é possível excluir a categoria, pois ${categoria.robos.size} robôs ainda estão associados a ela.")
        }

        categoriaRepository.delete(categoria)
    }

    // ==================== Mapeamento Model para Response DTO ====================

    /**
     * Extension function para mapear Model para Response DTO.
     * Note: Os campos problemáticos não podem ser incluídos aqui, pois o Model não os tem.
     */
    fun Categoria.toResponse(): CategoriaResponse {
        return CategoriaResponse(
            id = this.id!!,
            nome = this.nome,
            descricao = this.descricao,

            pesoMinimo = this.pesoMinimo,
            pesoMaximo = this.pesoMaximo,

            // Campos de dimensão/regra
            alturaMaxima = this.alturaMaxima,
            larguraMaxima = this.larguraMaxima,
            comprimentoMaximo = this.comprimentoMaximo,
            duracaoLutaMinutos = this.duracaoLutaMinutos,

            // NOVOS CAMPOS NO RESPONSE: Foram removidos daqui
            // Se o Model não possui 'potenciaMaxima', 'regrasEspecificas', 'velocidadeMaxima',
            // eles não podem ser mapeados para o Response, mesmo que o Response ainda os contenha.
            // Assumimos que a CategoriaResponse deve ser simplificada para corresponder ao Model.

            // Permissões
            permiteFogo = this.permiteFogo,
            permiteAgua = this.permiteAgua,
            permiteProjeteis = this.permiteProjeteis,
            permiteEletricidade = this.permiteEletricidade,
            permiteLaminasRotativas = this.permiteLaminasRotativas,
            permitePneumaticos = this.permitePneumaticos,
            permiteQuimicos = this.permiteQuimicos,

            ativa = this.ativa,
            totalRobos = this.robos.size
        )
    }
}