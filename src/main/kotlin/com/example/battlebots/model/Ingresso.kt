package com.example.battlebots.model

import com.example.battlebots.dto.StatusIngresso
import com.example.battlebots.dto.TipoIngresso
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "ingressos")
open class Ingresso(

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    // 1. EVENTO
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id", nullable = false)
    var evento: Evento,

    // 2. CÓDIGO ÚNICO DO INGRESSO
    @Column(nullable = false, unique = true)
    var codigo: String,

    // 3. DADOS DO COMPRADOR
    @Column(name = "nome_comprador", nullable = false)
    var nomeComprador: String,

    @Column(name = "email_comprador", nullable = false)
    var emailComprador: String,

    @Column(name = "cpf_comprador")
    var cpfComprador: String? = null,

    @Column(name = "telefone_comprador")
    var telefoneComprador: String? = null,

    // 4. TIPO E STATUS
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var tipo: TipoIngresso = TipoIngresso.NORMAL,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var status: StatusIngresso = StatusIngresso.PENDENTE,

    // 5. PREÇO
    @Column(nullable = false)
    var preco: Double = 0.0,

    // 6. LOCALIZAÇÃO (opcional)
    @Column(name = "assento")
    var assento: String? = null,

    @Column(name = "setor")
    var setor: String? = null,

    // 7. DATAS
    @Column(name = "data_compra", nullable = false)
    var dataCompra: LocalDateTime = LocalDateTime.now(),

    @Column(name = "data_pagamento")
    var dataPagamento: LocalDateTime? = null,

    @Column(name = "data_utilizacao")
    var dataUtilizacao: LocalDateTime? = null,

    // 8. QR CODE (para validação de entrada)
    @Column(name = "qr_code", columnDefinition = "TEXT")
    var qrCode: String? = null
)