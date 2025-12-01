package com.example.battlebots.dto

import com.example.battlebots.model.*
import jakarta.validation.constraints.*
import java.time.LocalDateTime

// ==================== ENUM STATUS (CORRIGIDOS) ====================

enum class TipoUsuario {
    COMPETIDOR,
    ADMINISTRADOR
}

enum class StatusRobo {
    EM_CONSTRUCAO, // Adicionado como status inicial mais lógico
    ATIVO,
    INATIVO,
    DANIFICADO
}

enum class StatusEvento {
    INSCRICOES_ABERTAS,
    PRE_EVENTO,
    EM_ANDAMENTO,
    FINALIZADO,
    CANCELADO
}

enum class StatusInscricao {
    PENDENTE,
    APROVADA,
    REJEITADA
}

enum class StatusLuta {
    AGENDADA,
    EM_ANDAMENTO,
    FINALIZADA,
    CANCELADA,
    EMPATE
}

enum class TipoVitoria {
    KNOCKOUT,
    DECISAO_JUIZES,
    DESQUALIFICACAO
}

enum class TipoIngresso {
    NORMAL,
    VIP,
    IMPRENSA,
    CORTESIA
}

enum class StatusIngresso {
    PENDENTE,
    PAGO,
    CANCELADO,
    UTILIZADO
}
// ==================== AUTH DTOs ====================

data class LoginRequest(
    val email: String,
    val senha: String
)

data class LoginResponse(
    val token: String,
    val tipo: TipoUsuario,
    val usuario: UsuarioResponse
)

data class RegisterCompetidorRequest(
    val email: String,
    val senha: String,
    val nome: String,
    val telefone: String? = null,
    val nomeEquipe: String,
    val cidade: String? = null,
    val estado: String? = null,
    val pais: String = "Brasil",
    val experienciaAnos: Int = 0,
    val biografia: String? = null
)

data class RegisterAdminRequest(
    val email: String,
    val senha: String,
    val nome: String,
    val telefone: String? = null,
    val cargo: String = "Administrador",
    val nivelAcesso: Int = 1
)

// ==================== USUARIO DTOs ====================

open class UsuarioResponse(
    open val id: Long,
    open val email: String,
    open val nome: String,
    open val telefone: String?,
    open val tipo: TipoUsuario,
    open val dataCadastro: LocalDateTime,
    open val ativo: Boolean
)

data class CompetidorResponse(
    override val id: Long,
    override val email: String,
    override val nome: String,
    override val telefone: String?,
    override val tipo: TipoUsuario = TipoUsuario.COMPETIDOR,
    override val dataCadastro: LocalDateTime,
    override val ativo: Boolean,
    val nomeEquipe: String,
    val cidade: String?,
    val estado: String?,
    val pais: String,
    val experienciaAnos: Int,
    val biografia: String?,
    // 🔑 CORREÇÃO CRÍTICA: Alterado de Int para Long para resolver Type Mismatch com Service
    val totalRobos: Long = 0,
    val totalVitorias: Long = 0
) : UsuarioResponse(id, email, nome, telefone, tipo, dataCadastro, ativo)

data class CompetidorUpdateRequest(
    val nome: String? = null,
    val telefone: String? = null,
    val nomeEquipe: String? = null,
    val cidade: String? = null,
    val estado: String? = null,
    val pais: String? = null,
    val experienciaAnos: Int? = null,
    val biografia: String? = null
)

// ==================== CATEGORIA DTOs ====================

data class CategoriaRequest(
    val nome: String,
    val descricao: String? = null,
    val pesoMinimo: Double,
    val pesoMaximo: Double,
    val alturaMaxima: Double? = null,
    val larguraMaxima: Double? = null,
    val comprimentoMaximo: Double? = null,
    val permiteFogo: Boolean = false,
    val permiteAgua: Boolean = false,
    val permiteProjeteis: Boolean = false,
    val permiteEletricidade: Boolean = true,
    val permiteLaminasRotativas: Boolean = true,
    val permitePneumaticos: Boolean = true,
    val permiteQuimicos: Boolean = false,

    val duracaoLutaMinutos: Int = 3
)

data class CategoriaResponse(
    val id: Long,
    val nome: String,
    val descricao: String?,
    val pesoMinimo: Double,
    val pesoMaximo: Double,
    val alturaMaxima: Double?,
    val larguraMaxima: Double?,
    val comprimentoMaximo: Double?,
    val permiteFogo: Boolean,
    val permiteAgua: Boolean,
    val permiteProjeteis: Boolean,
    val permiteEletricidade: Boolean,
    val permiteLaminasRotativas: Boolean,
    val permitePneumaticos: Boolean,
    val permiteQuimicos: Boolean,
    val duracaoLutaMinutos: Int,
    val ativa: Boolean,
    val totalRobos: Int = 0
)

// ==================== ROBO DTOs ====================
data class RoboRequest(
    // 1. DADOS OBRIGATÓRIOS DO ROBÔ (Validação @field:*)

    @field:NotBlank(message = "O nome do robô é obrigatório.")
    @field:Size(min = 3, max = 255, message = "O nome deve ter entre 3 e 255 caracteres.")
    val nome: String,

    @field:NotNull(message = "O ID da Categoria é obrigatório.")
    @field:Positive(message = "O ID da Categoria deve ser um valor positivo.")
    val categoriaId: Long, // 🔑 CORREÇÃO CRÍTICA: ID da Categoria é OBRIGATÓRIO

    @field:NotNull(message = "O peso é obrigatório.")
    @field:PositiveOrZero(message = "O peso deve ser um valor positivo ou zero.")
    val peso: Double,

    @field:NotNull(message = "A altura é obrigatória.")
    @field:PositiveOrZero(message = "A altura deve ser um valor positivo ou zero.")
    val altura: Double,

    @field:NotNull(message = "A largura é obrigatória.")
    @field:PositiveOrZero(message = "A largura deve ser um valor positivo ou zero.")
    val largura: Double,

    @field:NotNull(message = "O comprimento é obrigatório.")
    @field:PositiveOrZero(message = "O comprimento deve ser um valor positivo ou zero.")
    val comprimento: Double,

    // 2. DADOS OPCIONAIS
    val descricao: String? = null,
    val apelido: String? = null,

    // Status (Opcional na requisição, Service define o padrão)
    val status: StatusRobo? = null,

    val potencia: Double? = null,
    val velocidadeMaxima: Double? = null,
    val tipoLocomocao: String? = null,
    val tipoArmaPrincipal: String? = null,
    val tipoArmaSecundaria: String? = null,

    // Permissões de Armamento
    val usaFogo: Boolean = false,
    val usaAgua: Boolean = false,
    val usaProjeteis: Boolean = false,
    val usaEletricidade: Boolean = false,
    val usaLaminasRotativas: Boolean = false,
    val usaPneumaticos: Boolean = false,
    val usaQuimicos: Boolean = false,

    val materialChassi: String? = null,
    val materialArmadura: String? = null,
    val imagemUrl: String? = null
)

// O RoboResponse que você enviou estava quase completo,
// apenas fiz ajustes para mapear as estatísticas corretamente.

data class RoboResponse(
    val id: Long,
    val nome: String,
    val descricao: String?,
    val apelido: String?,
    val peso: Double,
    val altura: Double?,
    val largura: Double?,
    val comprimento: Double?,
    val potencia: Double?,
    val velocidadeMaxima: Double?,
    val tipoLocomocao: String?,
    val tipoArmaPrincipal: String?,
    val tipoArmaSecundaria: String?,
    val usaFogo: Boolean,
    val usaAgua: Boolean,
    val usaProjeteis: Boolean,
    val usaEletricidade: Boolean,
    val usaLaminasRotativas: Boolean,
    val usaPneumaticos: Boolean,
    val usaQuimicos: Boolean,
    val materialChassi: String?,
    val materialArmadura: String?,
    val imagemUrl: String?,

    // Estatísticas
    val vitorias: Int,
    val derrotas: Int,
    val empates: Int,
    val knockouts: Int,
    val taxaVitorias: Double,
    val totalLutas: Int, // Adicionado como campo calculado para clareza

    val status: StatusRobo,
    val dataCadastro: LocalDateTime,

    // Relacionamento com Competidor (Simplificado)
    val competidorId: Long,
    val competidorNome: String,
    val nomeEquipe: String,

    // Relacionamento com Categoria (Simplificado)
    val categoriaId: Long, // 🔑 CORRIGIDO: Categoria ID não pode ser nullable aqui se for obrigatório no Model
    val categoriaNome: String,
    val categoriaPesoMaximo: Double // Útil para o cliente
)

// ==================== EVENTO DTOs ====================

data class EventoRequest(
    val nome: String,
    val descricao: String? = null,
    val local: String,
    val endereco: String? = null,
    val cidade: String? = null,
    val estado: String? = null,
    val pais: String = "Brasil",
    val dataInicio: LocalDateTime,
    val dataFim: LocalDateTime? = null,
    val dataInicioInscricoes: LocalDateTime? = null,
    val dataFimInscricoes: LocalDateTime? = null,
    val capacidadePublico: Int = 0,
    val precoIngresso: Double = 0.0,
    val precoIngressoVip: Double? = null,
    val maxCompetidores: Int? = null,
    val regrasGerais: String? = null,
    val premiacao: String? = null,
    val imagemUrl: String? = null,
    val bannerUrl: String? = null,
    val categoriasIds: List<Long> = emptyList()
)

data class EventoResponse(
    val id: Long,
    val nome: String,
    val descricao: String?,
    val local: String,
    val endereco: String?,
    val cidade: String?,
    val estado: String?,
    val pais: String,
    val dataInicio: LocalDateTime,
    val dataFim: LocalDateTime?,
    val dataInicioInscricoes: LocalDateTime?,
    val dataFimInscricoes: LocalDateTime?,
    val capacidadePublico: Int,
    val ingressosVendidos: Int,
    val ingressosDisponiveis: Int,
    val precoIngresso: Double,
    val precoIngressoVip: Double?,
    val maxCompetidores: Int?,
    val regrasGerais: String?,
    val premiacao: String?,
    val imagemUrl: String?,
    val bannerUrl: String?,
    val status: StatusEvento,
    val dataCriacao: LocalDateTime,
    val categorias: List<CategoriaResponse>,
    val inscricoesAbertas: Boolean,
    val totalInscricoes: Int = 0,
    val totalLutas: Int = 0
)

// ==================== INSCRICAO DTOs ====================

data class InscricaoRequest(
    val roboId: Long,
    val eventoId: Long,
    val observacoesCompetidor: String? = null
)

data class InscricaoResponse(
    val id: Long,
    val competidorId: Long,
    val competidorNome: String,
    val nomeEquipe: String,
    val roboId: Long,
    val roboNome: String,
    val eventoId: Long,
    val eventoNome: String,
    val categoriaAtribuidaId: Long?,
    val categoriaAtribuidaNome: String?,
    val status: StatusInscricao,
    val dataInscricao: LocalDateTime,
    val dataAvaliacao: LocalDateTime?,
    val observacoesCompetidor: String?,
    val observacoesAdmin: String?,
    val motivoRejeicao: String?,
    val taxaInscricao: Double,
    val taxaPaga: Boolean,
    val seed: Int?
)

data class AvaliarInscricaoRequest(
    val aprovado: Boolean,
    val categoriaId: Long? = null, // Obrigatório se aprovado
    val observacoes: String? = null,
    val motivoRejeicao: String? = null // Obrigatório se rejeitado
)

// ==================== LUTA DTOs ====================

data class LutaRequest(
    val eventoId: Long,
    val categoriaId: Long,
    val robo1Id: Long,
    val robo2Id: Long,
    val numeroLuta: Int = 0,
    val fase: String? = null,
    val chave: String? = null,
    val horarioPrevisto: LocalDateTime? = null
)

data class LutaResponse(
    val id: Long,
    val eventoId: Long,
    val eventoNome: String,
    val categoriaId: Long,
    val categoriaNome: String,
    val robo1: RoboResumoResponse,
    val robo2: RoboResumoResponse,
    val vencedorId: Long?,
    val vencedorNome: String?,
    val numeroLuta: Int,
    val fase: String?,
    val chave: String?,
    val status: StatusLuta,
    val horarioPrevisto: LocalDateTime?,
    val horarioInicio: LocalDateTime?,
    val horarioFim: LocalDateTime?,
    val tipoVitoria: TipoVitoria?,
    val tempoDuracaoSegundos: Int?,
    val duracaoFormatada: String?,
    val pontosRobo1: Int?,
    val pontosRobo2: Int?,
    val resumoLuta: String?,
    val observacoes: String?,
    val videoUrl: String?
)

data class RoboResumoResponse(
    val id: Long,
    val nome: String,
    val apelido: String?,
    val imagemUrl: String?,
    val nomeEquipe: String,
    val vitorias: Int,
    val derrotas: Int,
    val knockouts: Int
)

data class FinalizarLutaRequest(
    val vencedorId: Long?, // null para empate
    val tipoVitoria: TipoVitoria,
    val tempoDuracaoSegundos: Int? = null,
    val pontosRobo1: Int? = null,
    val pontosRobo2: Int? = null,
    val resumoLuta: String? = null,
    val observacoes: String? = null
)

// ==================== INGRESSO DTOs ====================

data class IngressoRequest(
    val eventoId: Long,
    val nomeComprador: String,
    val emailComprador: String,
    val cpfComprador: String? = null,
    val telefoneComprador: String? = null,
    val tipo: TipoIngresso = TipoIngresso.NORMAL,
    val assento: String? = null,
    val setor: String? = null
)

data class IngressoResponse(
    val id: Long,
    val codigo: String,
    val eventoId: Long,
    val eventoNome: String,
    val dataEvento: LocalDateTime,
    val localEvento: String,
    val nomeComprador: String,
    val emailComprador: String,
    val cpfComprador: String?,
    val telefoneComprador: String?,
    val tipo: TipoIngresso,
    val status: StatusIngresso,
    val preco: Double,
    val assento: String?,
    val setor: String?,
    val dataCompra: LocalDateTime,
    val dataPagamento: LocalDateTime?,
    val dataUtilizacao: LocalDateTime?,
    val qrCode: String?
)

// ==================== PLACAR/PUBLICO DTOs ====================

data class PlacarEventoResponse(
    val evento: EventoResponse,
    val lutasAgendadas: List<LutaResponse>,
    val lutasEmAndamento: List<LutaResponse>,
    val lutasFinalizadas: List<LutaResponse>,
    val ranking: List<RankingResponse>,
    val proximasLutas: List<LutaResponse>
)

data class RankingResponse(
    val posicao: Int,
    val robo: RoboResumoResponse,
    val vitorias: Int,
    val derrotas: Int,
    val empates: Int,
    val knockouts: Int,
    val pontos: Int
)

// ==================== RESPONSE WRAPPER ====================

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)