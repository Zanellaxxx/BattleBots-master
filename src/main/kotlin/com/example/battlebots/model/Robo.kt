package com.example.battlebots.model

import com.example.battlebots.dto.StatusRobo
import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Representa o robô que será utilizado em um evento.
 */
@Entity
@Table(name = "robos")
data class Robo(
    // 1. CHAVE PRIMÁRIA
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    // 2. DETALHES DO ROBÔ
    @Column(nullable = false, unique = true) // UNIQUE para garantir que o nome do robô é exclusivo
    var nome: String,

    @Column(nullable = false)
    var peso: Double,

    // RELACIONAMENTO MANY-TO-ONE COM CATEGORIA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false) // CORRIGIDO: Categoria é OBRIGATÓRIA (nullable=false)
    var categoria: Categoria, // Tipo Categoria (não nullable)

    // ESTATÍSTICAS
    @Column(nullable = false)
    var vitorias: Int = 0,

    @Column(nullable = false)
    var derrotas: Int = 0,

    @Column(nullable = false)
    var empates: Int = 0,

    @Column(nullable = false)
    var knockouts: Int = 0,

    // STATUS
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: StatusRobo = StatusRobo.EM_CONSTRUCAO, // Valor padrão ajustado para EM_CONSTRUCAO (mais lógico)

    @Column(name = "data_cadastro", nullable = false)
    val dataCadastro: LocalDateTime = LocalDateTime.now(),

    // 3. RELACIONAMENTO COM COMPETIDOR (ManyToOne)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competidor_id", nullable = false)
    var competidor: Competidor,

    // 4. OUTROS DETALHES (Tornados nullable ou com default se não forem essenciais para persistência)
    @Column(columnDefinition = "TEXT")
    var descricao: String? = null,

    var apelido: String? = null,

    // Dimensões (Tornadas nullable=false no banco para validação no Service)
    @Column(nullable = false)
    var altura: Double,

    @Column(nullable = false)
    var largura: Double,

    @Column(nullable = false)
    var comprimento: Double,

    // Outros atributos (mantidos nullable)
    var potencia: Double? = null,
    var velocidadeMaxima: Double? = null,
    var tipoLocomocao: String? = null,
    var tipoArmaPrincipal: String? = null,
    var tipoArmaSecundaria: String? = null,

    // Permissões de Armamento (Valores default boolean são bons)
    var usaFogo: Boolean = false,
    var usaAgua: Boolean = false,
    var usaProjeteis: Boolean = false,
    var usaEletricidade: Boolean = false,
    var usaLaminasRotativas: Boolean = false,
    var usaPneumaticos: Boolean = false,
    var usaQuimicos: Boolean = false,

    var materialChassi: String? = null,
    var materialArmadura: String? = null,
    var imagemUrl: String? = null
) {
    // Getter não-persistido (Transient) para TaxaVitorias (usado em DTOs)
    @get:Transient
    val taxaVitorias: Double
        get() {
            val totalLutas = vitorias + derrotas + empates
            // Evita divisão por zero
            return if (totalLutas > 0) (vitorias * 100.0) / totalLutas else 0.0
        }
}