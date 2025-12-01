package com.example.battlebots.model

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Representa a inscrição de um Competidor em um Evento.
 */
@Entity
@Table(name = "inscricoes")
open class Inscricao( // Use 'data class' para melhor interoperabilidade no Kotlin
    // 1. CHAVE PRIMÁRIA
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    // 2. RELACIONAMENTO COM COMPETIDOR (ManyToOne)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competidor_id", nullable = false)
    var competidor: Competidor,

    // 3. RELACIONAMENTO COM EVENTO (ManyToOne) - USADO NA CONSULTA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    var evento: Evento,

    // 4. RELACIONAMENTO COM ROBO (ManyToOne)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "robo_id", nullable = false)
    var robo: Robo,

    // 5. STATUS DA INSCRIÇÃO - USADO NA CONSULTA
    @Column(nullable = false)
    var status: String = "PENDENTE",

    // 6. DATAS
    @Column(name = "data_inscricao", nullable = false)
    var dataInscricao: LocalDateTime = LocalDateTime.now(),

    @Column(name = "data_avaliacao")
    var dataAvaliacao: LocalDateTime? = null,

    // 7. CATEGORIA ATRIBUÍDA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_atribuida_id", nullable = true)
    var categoriaAtribuida: Categoria? = null,

    // 8. OBSERVAÇÕES E FEEDBACK
    @Column(columnDefinition = "TEXT")
    var observacoesCompetidor: String? = null,

    @Column(columnDefinition = "TEXT")
    var observacoesAdmin: String? = null,

    @Column(columnDefinition = "TEXT")
    var motivoRejeicao: String? = null,

    // 9. TAXA DE INSCRIÇÃO
    @Column(name = "taxa_inscricao", nullable = false)
    var taxaInscricao: Double = 0.0,

    @Column(name = "taxa_paga", nullable = false)
    var taxaPaga: Boolean = false,

    // 10. SEED (posição inicial no chaveamento)
    @Column(name = "seed")
    var seed: Int? = null
)
// Se você está usando Kotlin 1.9+ no Spring Boot 3+, use 'data class'.
// Se preferir manter 'open class' por algum motivo, certifique-se de que os campos são 'var' e o construtor é primário.