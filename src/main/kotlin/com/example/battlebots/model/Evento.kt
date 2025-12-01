package com.example.battlebots.model

import com.example.battlebots.dto.StatusEvento
import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Representa um evento ou torneio de batalha de robôs.
 */
@Entity
@Table(name = "eventos")
data class Evento(

    // 1. CHAVE PRIMÁRIA
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    // 2. DETALHES BÁSICOS E STATUS
    @Column(nullable = false)
    var nome: String,

    @Column(columnDefinition = "TEXT", nullable = false)
    var descricao: String,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: StatusEvento = StatusEvento.INSCRICOES_ABERTAS,

    // 3. DATAS E HORÁRIOS
    @Column(name = "data_inicio", nullable = false)
    var dataInicio: LocalDateTime,

    @Column(name = "data_fim", nullable = false)
    var dataFim: LocalDateTime,

    @Column(name = "data_inicio_inscricoes", nullable = true)
    var dataInicioInscricoes: LocalDateTime? = null,

    @Column(name = "data_fim_inscricoes", nullable = true)
    var dataFimInscricoes: LocalDateTime? = null,

    // 4. LOCALIZAÇÃO (CORREÇÃO CRÍTICA)
    @Column(nullable = false)
    var local: String,

    @Column(nullable = true)
    var endereco: String? = null,

    // 🔑 CORREÇÃO: Necessário para o findByCidadeIgnoreCase
    @Column(nullable = true)
    var cidade: String? = null,

    @Column(nullable = true)
    var estado: String? = null,

    @Column(nullable = false)
    var pais: String = "Brasil",

    // 5. INFORMAÇÕES DE CAPACIDADE E INGRESSOS
    @Column(name = "capacidade_publico", nullable = false)
    var capacidadePublico: Int = 0,

    @Column(name = "preco_ingresso", nullable = false)
    var precoIngresso: Double = 0.0,

    @Column(name = "preco_ingresso_vip")
    var precoIngressoVip: Double? = null,

    @Column(name = "max_competidores")
    var maxCompetidores: Int? = null,

    // 6. REGRAS E INFORMAÇÕES ADICIONAIS
    @Column(columnDefinition = "TEXT")
    var regrasGerais: String? = null,

    @Column(columnDefinition = "TEXT")
    var premiacao: String? = null,

    @Column(name = "imagem_url")
    var imagemUrl: String? = null,

    @Column(name = "banner_url")
    var bannerUrl: String? = null,

    @Column(name = "data_criacao", nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime.now(),

    // 7. RELACIONAMENTOS INVERSOS
    @OneToMany(mappedBy = "evento", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var inscricoes: MutableList<Inscricao> = mutableListOf(),

    @OneToMany(mappedBy = "evento", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var lutas: MutableList<Luta> = mutableListOf(),

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "evento_categoria",
        joinColumns = [JoinColumn(name = "evento_id")],
        inverseJoinColumns = [JoinColumn(name = "categoria_id")]
    )
    val categorias: MutableSet<Categoria> = mutableSetOf()
)