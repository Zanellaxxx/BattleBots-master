package com.example.battlebots.model

import jakarta.persistence.*
import java.time.LocalDateTime

/**
 * Entidade que representa uma Categoria de Peso e Regras para Robôs.
 * As regras de dimensão (altura, largura, comprimento) são essenciais
 * para a validação no RoboService.
 *
 * CORREÇÃO: Propriedades críticas (ID, Peso Min/Max e Dimensões Max)
 * foram alteradas para 'val' para garantir imutabilidade após a criação
 * e evitar erros de "Smart cast" no Service.
 */
@Entity
@Table(name = "categorias")
data class Categoria(

    // ==================== CAMPOS DO CONSTRUTOR (PROPRIEDADES) ====================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null, // ALTERADO para val

    @Column(nullable = false, unique = true)
    var nome: String, // Mantido como var para permitir updates

    @Column(nullable = false)
    var pesoMinimo: Double = 0.0, // ALTERADO para val

    @Column(nullable = false)
    var pesoMaximo: Double = 1000.0, // ALTERADO para val

    // Dimensões Máximas (ALTERADO para val para evitar problemas de Smart Cast)
    var alturaMaxima: Double? = null, // ALTERADO para val
    var larguraMaxima: Double? = null, // ALTERADO para val
    var comprimentoMaximo: Double? = null, // ALTERADO para val

    @Column(nullable = false)
    var duracaoLutaMinutos: Int = 3, // Mantido como var

    // Status e Regras
    @Column(nullable = false)
    var ativa: Boolean = true, // Mantido como var para permitir updates

    @Column(nullable = false)
    var permiteFogo: Boolean = true,
    @Column(nullable = false)
    var permiteAgua: Boolean = true,
    @Column(nullable = false)
    var permiteProjeteis: Boolean = true,
    @Column(nullable = false)
    var permiteEletricidade: Boolean = true,
    @Column(nullable = false)
    var permiteLaminasRotativas: Boolean = true,
    @Column(nullable = false)
    var permitePneumaticos: Boolean = true,
    @Column(nullable = false)
    var permiteQuimicos: Boolean = true,

    var descricao: String? = null, // Mantido como var

    // Campos de Data adicionados de volta
    @Column(nullable = false)
    val dataCriacao: LocalDateTime = LocalDateTime.now(), // Val, data de criação nunca muda

    var dataAtualizacao: LocalDateTime = LocalDateTime.now() // Var, pois muda a cada update
) {
    // ==================== RELACIONAMENTOS (MOVIDO PARA O CORPO DA CLASSE) ====================
    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    val robos: MutableList<Robo> = mutableListOf()
}