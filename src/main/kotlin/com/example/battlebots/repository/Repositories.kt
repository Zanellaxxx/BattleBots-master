package com.example.battlebots.repository

import com.example.battlebots.dto.*
import com.example.battlebots.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.Optional

/**
 * Repository para Usuários (classe base)
 */
@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    // CORREÇÃO CRÍTICA:
    // Garante que, ao buscar um Competidor, a coleção de 'robos' (se existir)
    // seja carregada EAGERLY, evitando LazyInitializationException na conversão para DTO.
    @Query("""
        SELECT u FROM Usuario u 
        LEFT JOIN FETCH u.robos r 
        WHERE u.email = :email
    """)
    fun findByEmail(@Param("email") email: String): Usuario?

    fun existsByEmail(email: String): Boolean
}

/**
 * Repository para Competidores
 * (NÃO PRECISAMOS MUDAR ESTE, POIS A BUSCA PRINCIPAL É FEITA PELO UsuarioRepository)
 */
@Repository
interface CompetidorRepository : JpaRepository<Competidor, Long> {
    fun findByEmail(email: String): Competidor?
    fun findByNomeContainingIgnoreCase(nome: String): List<Competidor>
    fun findByNomeEquipeContainingIgnoreCase(nomeEquipe: String): List<Competidor>
    fun findByCidadeIgnoreCase(cidade: String): List<Competidor>
    fun findByEstadoIgnoreCase(estado: String): List<Competidor>
    fun findByAtivoTrue(): List<Competidor>

    @Query("SELECT c FROM Competidor c WHERE c.experienciaAnos >= :anos")
    fun findByExperienciaMinima(@Param("anos") anos: Int): List<Competidor>
}


/**
 * Repository para Administradores
 */
@Repository
interface AdministradorRepository : JpaRepository<Administrador, Long> {
    fun findByEmail(email: String): Administrador?
    fun findByNivelAcessoGreaterThanEqual(nivel: Int): List<Administrador>
}

/**
 * Repository para Categorias
 */
@Repository
interface CategoriaRepository : JpaRepository<Categoria, Long> {
    fun findByNome(nome: String): Categoria?
    fun findByNomeContainingIgnoreCase(nome: String): List<Categoria>
    fun findByAtivaTrue(): List<Categoria>

    @Query("SELECT c FROM Categoria c WHERE c.pesoMinimo <= :peso AND c.pesoMaximo >= :peso AND c.ativa = true")
    fun findByPesoRange(@Param("peso") peso: Double): List<Categoria>

    @Query("""
        SELECT c FROM Categoria c WHERE c.ativa = true
        AND c.pesoMinimo <= :peso AND c.pesoMaximo >= :peso
        AND (:permiteFogo = false OR c.permiteFogo = true)
        AND (:permiteAgua = false OR c.permiteAgua = true)
        AND (:permiteProjeteis = false OR c.permiteProjeteis = true)
        AND (:permiteEletricidade = false OR c.permiteEletricidade = true)
        AND (:permiteLaminasRotativas = false OR c.permiteLaminasRotativas = true) 
        AND (:permitePneumaticos = false OR c.permitePneumaticos = true)
        AND (:permiteQuimicos = false OR c.permiteQuimicos = true)
    """)
    fun findCategoriasCompativeis(
        @Param("peso") peso: Double,
        @Param("permiteFogo") permiteFogo: Boolean,
        @Param("permiteAgua") permiteAgua: Boolean,
        @Param("permiteProjeteis") permiteProjeteis: Boolean,
        @Param("permiteEletricidade") permiteEletricidade: Boolean,
        @Param("permiteLaminas") permiteLaminasRotativas: Boolean, // CORRIGIDO: O nome do parâmetro para a Query precisa ser consistente
        @Param("permitePneumaticos") permitePneumaticos: Boolean,
        @Param("permiteQuimicos") permiteQuimicos: Boolean
    ): List<Categoria>
}

/**
 * Repository para Robôs
 */
@Repository
interface RoboRepository : JpaRepository<Robo, Long> {
    // CORRIGIDO: Métodos adicionados para resolver os erros no RoboService

    // 1. Verifica se um robô com o nome existe (usado na criação)
    fun existsByNome(nome: String): Boolean

    // 1.1 Verifica se um robô com o nome existe (case-insensitive)
    fun existsByNomeIgnoreCase(nome: String): Boolean

    // 2. Busca um robô pelo nome (usado na atualização para evitar duplicidade de nome)
    fun findByNome(nome: String): Optional<Robo>

    // 3. Busca todos os robôs pertencentes a um Competidor (ajustado para o uso no Service)
    fun findAllByCompetidorId(competidorId: Long): List<Robo>

    // Métodos originais
    fun findByNomeContainingIgnoreCase(nome: String): List<Robo>

    // RENOMEADO: findByCompetidorId foi renomeado para findAllByCompetidorId acima para consistência
    // findByCompetidorId(competidorId: Long): List<Robo>

    fun findByCategoriaId(categoriaId: Long): List<Robo>
    fun findByStatus(status: StatusRobo): List<Robo>

    // HQL ajustado para usar 'r.peso' (assumindo que o campo na entidade Robo é 'peso')
    @Query("SELECT r FROM Robo r WHERE r.peso BETWEEN :pesoMin AND :pesoMax")
    fun findByPesoRange(@Param("pesoMin") pesoMin: Double, @Param("pesoMax") pesoMax: Double): List<Robo>

    @Query("SELECT r FROM Robo r ORDER BY r.vitorias DESC")
    fun findTopByVitorias(): List<Robo>

    @Query("SELECT r FROM Robo r WHERE r.vitorias > 0 ORDER BY (r.vitorias * 1.0 / (r.vitorias + r.derrotas + r.empates)) DESC")
    fun findTopByTaxaVitorias(): List<Robo>

    @Query("SELECT r FROM Robo r ORDER BY r.knockouts DESC")
    fun findTopByKnockouts(): List<Robo>
}

/**
 * Repository para Eventos
 */
@Repository
interface EventoRepository : JpaRepository<Evento, Long> {
    fun findByNomeContainingIgnoreCase(nome: String): List<Evento>
    fun findByStatus(status: StatusEvento): List<Evento>
    fun findByCidadeIgnoreCase(cidade: String): List<Evento>

    @Query("SELECT e FROM Evento e WHERE e.dataInicio >= :data ORDER BY e.dataInicio ASC")
    fun findEventosFuturos(@Param("data") data: LocalDateTime = LocalDateTime.now()): List<Evento>

    @Query("SELECT e FROM Evento e WHERE e.dataInicio <= :data AND (e.dataFim IS NULL OR e.dataFim >= :data)")
    fun findEventosEmAndamento(@Param("data") data: LocalDateTime = LocalDateTime.now()): List<Evento>

    @Query("SELECT e FROM Evento e WHERE e.status = 'INSCRICOES_ABERTAS'")
    fun findEventosComInscricoesAbertas(): List<Evento>

    @Query("SELECT e FROM Evento e JOIN e.categorias c WHERE c.id = :categoriaId")
    fun findByCategoria(@Param("categoriaId") categoriaId: Long): List<Evento>
}

/**
 * Repository para Inscrições
 */
@Repository
interface InscricaoRepository : JpaRepository<Inscricao, Long> {
    fun findByCompetidorId(competidorId: Long): List<Inscricao>
    fun findByRoboId(roboId: Long): List<Inscricao>
    fun findByEventoId(eventoId: Long): List<Inscricao>
    fun findByStatus(status: StatusInscricao): List<Inscricao>
    fun findByEventoIdAndStatus(eventoId: Long, status: StatusInscricao): List<Inscricao>

    @Query("SELECT i FROM Inscricao i WHERE i.evento.id = :eventoId AND i.categoriaAtribuida.id = :categoriaId AND i.status = 'APROVADA'")
    fun findAprovadasPorEventoECategoria(
        @Param("eventoId") eventoId: Long,
        @Param("categoriaId") categoriaId: Long
    ): List<Inscricao>

    fun existsByCompetidorIdAndEventoId(competidorId: Long, eventoId: Long): Boolean
    fun existsByRoboIdAndEventoId(roboId: Long, eventoId: Long): Boolean

    fun findByEventoIdAndRoboId(eventoId: Long, roboId: Long): Inscricao?
    fun findByEventoIdAndCategoriaAtribuidaId(eventoId: Long, categoriaId: Long): List<Inscricao>
    fun findByEventoIdAndStatus(eventoId: Long, status: String): List<Inscricao>
}

/**
 * Repository para Lutas
 */
@Repository
interface LutaRepository : JpaRepository<Luta, Long> {
    fun findByEventoId(eventoId: Long): List<Luta>
    fun findByCategoriaId(categoriaId: Long): List<Luta>
    fun findByStatus(status: StatusLuta): List<Luta>
    fun findByEventoIdAndStatus(eventoId: Long, status: StatusLuta): List<Luta>

    @Query("SELECT l FROM Luta l WHERE l.robo1.id = :roboId OR l.robo2.id = :roboId")
    fun findByRobo(@Param("roboId") roboId: Long): List<Luta>

    @Query("SELECT l FROM Luta l WHERE l.vencedor.id = :roboId")
    fun findVitoriasByRobo(@Param("roboId") roboId: Long): List<Luta>

    @Query("SELECT l FROM Luta l WHERE l.evento.id = :eventoId ORDER BY l.horarioPrevisto ASC")
    fun findByEventoOrdenadoPorHorario(@Param("eventoId") eventoId: Long): List<Luta>

    @Query("SELECT l FROM Luta l WHERE l.evento.id = :eventoId AND l.fase = :fase")
    fun findByEventoAndFase(@Param("eventoId") eventoId: Long, @Param("fase") fase: String): List<Luta>
}

/**
 * Repository para Ingressos
 */
@Repository
interface IngressoRepository : JpaRepository<Ingresso, Long> {
    fun findByCodigo(codigo: String): Ingresso?
    fun findByEventoId(eventoId: Long): List<Ingresso>
    fun findByEmailComprador(email: String): List<Ingresso>
    fun findByStatus(status: StatusIngresso): List<Ingresso>
    fun findByEventoIdAndStatus(eventoId: Long, status: StatusIngresso): List<Ingresso>

    @Query("SELECT COUNT(i) FROM Ingresso i WHERE i.evento.id = :eventoId")
    fun countByEventoId(@Param("eventoId") eventoId: Long): Long

    @Query("SELECT COUNT(i) FROM Ingresso i WHERE i.evento.id = :eventoId AND i.status = 'PAGO'")
    fun countIngressosPagos(@Param("eventoId") eventoId: Long): Long

    @Query("SELECT SUM(i.preco) FROM Ingresso i WHERE i.evento.id = :eventoId AND i.status = 'PAGO'")
    fun calcularReceitaEvento(@Param("eventoId") eventoId: Long): Double?
}