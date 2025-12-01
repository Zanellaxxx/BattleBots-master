package com.example.battlebots.model

import com.example.battlebots.dto.StatusLuta
import com.example.battlebots.dto.TipoVitoria
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "lutas")
open class Luta(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    // 1. EVENTO E CATEGORIA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    var evento: Evento,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    var categoria: Categoria,

    // 2. ROBÔS COMPETINDO
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "robo1_id", nullable = false)
    var robo1: Robo,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "robo2_id", nullable = false)
    var robo2: Robo,

    // 3. VENCEDOR (null se empate ou luta não finalizada)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vencedor_id")
    var vencedor: Robo? = null,

    // 4. IDENTIFICAÇÃO DA LUTA
    @Column(name = "numero_luta", nullable = false)
    var numeroLuta: Int = 0,

    @Column(name = "fase")
    var fase: String? = null, // Ex: ELIMINATORIA, OITAVAS, QUARTAS, SEMI, FINAL

    @Column(name = "chave")
    var chave: String? = null, // Ex: A1, B2, C3 (para chaveamento)

    // 5. STATUS E TIPO DE VITÓRIA
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: StatusLuta = StatusLuta.AGENDADA,

    @Column(name = "tipo_vitoria")
    @Enumerated(EnumType.STRING)
    var tipoVitoria: TipoVitoria? = null,

    // 6. HORÁRIOS
    @Column(name = "horario_previsto")
    var horarioPrevisto: LocalDateTime? = null,

    @Column(name = "horario_inicio")
    var horarioInicio: LocalDateTime? = null,

    @Column(name = "horario_fim")
    var horarioFim: LocalDateTime? = null,

    // 7. DURAÇÃO E PONTUAÇÃO
    @Column(name = "tempo_duracao_segundos")
    var tempoDuracaoSegundos: Int? = null,

    @Column(name = "pontos_robo1")
    var pontosRobo1: Int? = null,

    @Column(name = "pontos_robo2")
    var pontosRobo2: Int? = null,

    // 8. DETALHES DA LUTA
    @Column(name = "resumo_luta", columnDefinition = "TEXT")
    var resumoLuta: String? = null,

    @Column(columnDefinition = "TEXT")
    var observacoes: String? = null,

    @Column(name = "video_url")
    var videoUrl: String? = null,

    // Manter compatibilidade com código legado
    @Column(name = "data_hora", nullable = false)
    var dataHora: LocalDateTime = LocalDateTime.now()
)