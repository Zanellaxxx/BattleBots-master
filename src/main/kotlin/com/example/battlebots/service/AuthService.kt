package com.example.battlebots.service

// Importa o TipoUsuario do DTO (que é o que está sendo usado no DTO e LoginResponse)
import com.example.battlebots.dto.*
import com.example.battlebots.model.Administrador
import com.example.battlebots.model.Competidor
import com.example.battlebots.model.Usuario
import com.example.battlebots.repository.AdministradorRepository
import com.example.battlebots.repository.CompetidorRepository
import com.example.battlebots.repository.UsuarioRepository
import com.example.battlebots.security.JwtUtil
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * Service para autenticação e registro de usuários (Lógica de Negócios)
 */
@Service
open class AuthService(
    private val usuarioRepository: UsuarioRepository,
    private val competidorRepository: CompetidorRepository,
    private val administradorRepository: AdministradorRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtUtil: JwtUtil
) {

    /**
     * Realiza login do usuário
     */
    fun login(request: LoginRequest): LoginResponse {
        val usuario = usuarioRepository.findByEmail(request.email)
            ?: throw IllegalArgumentException("Email ou senha inválidos")
        // 🚨 LINHAS DE DEBUG ATIVAS NO CONSOLE 🚨
        println("\n--- DEBUG HASH ---")
        println("1. Senha ENVIADA (plana): ${request.senha}")
        println("2. Senha ARMAZENADA (BD): ${usuario.senha}")
        println("--- FIM DEBUG HASH ---\n")
        // 🚨 FIM LINHAS DE DEBUG 🚨


        if (!passwordEncoder.matches(request.senha, usuario.senha)) {
            throw IllegalArgumentException("Email ou senha inválidos")
        }

        if (!usuario.ativo) {
            throw IllegalArgumentException("Usuário inativo")
        }

        // O ID (Long?) é assertado como Long não-nulo, necessário para o JWT.
        val userId = usuario.id ?: throw IllegalStateException("ID do usuário não pode ser nulo após o login.")

        // generateToken agora aceita o userId: Long
        val token = jwtUtil.generateToken(usuario.email, usuario.getTipoUsuario(), userId)

        // Mapeamento da resposta
        val usuarioResponse = when (usuario) {
            is Competidor -> usuario.toResponse()
            is Administrador -> UsuarioResponse(
                // ID não-nulo (safe call)
                id = usuario.id!!,
                email = usuario.email,
                nome = usuario.nome,
                telefone = usuario.telefone,
                tipo = TipoUsuario.ADMINISTRADOR, // Usando o DTO TipoUsuario
                dataCadastro = usuario.dataCadastro,
                ativo = usuario.ativo
            )
            else -> throw IllegalStateException("Tipo de usuário desconhecido")
        }

        return LoginResponse(
            token = token,
            // Mapeia o Enum do MODEL para o Enum do DTO
            tipo = TipoUsuario.valueOf(usuario.getTipoUsuario().name),
            usuario = usuarioResponse
        )
    }

    /**
     * Registra um novo competidor
     */
    @Transactional
    open fun registerCompetidor(request: RegisterCompetidorRequest): CompetidorResponse {
        if (usuarioRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email já cadastrado")
        }

        val competidor = Competidor(
            email = request.email,
            senha = passwordEncoder.encode(request.senha),
            nome = request.nome,
            telefone = request.telefone,
            nomeEquipe = request.nomeEquipe,
            cidade = request.cidade,
            estado = request.estado,
            pais = request.pais,
            experienciaAnos = request.experienciaAnos,
            biografia = request.biografia
        )

        val saved = competidorRepository.save(competidor)
        return saved.toResponse()
    }

    /**
     * Registra um novo administrador (apenas admins podem fazer isso)
     */
    @Transactional
    open fun registerAdministrador(request: RegisterAdminRequest): UsuarioResponse {
        // Verificar se email já existe
        if (usuarioRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email já cadastrado")
        }

        val admin = Administrador(
            email = request.email,
            senha = passwordEncoder.encode(request.senha),
            nome = request.nome,
            telefone = request.telefone,
            cargo = request.cargo,
            nivelAcesso = request.nivelAcesso
        )

        val saved = administradorRepository.save(admin)

        return UsuarioResponse(
            // ID deve ser não-nulo após a persistência no banco de dados.
            id = saved.id!!,
            email = saved.email,
            nome = saved.nome,
            telefone = saved.telefone,
            tipo = TipoUsuario.ADMINISTRADOR,
            dataCadastro = saved.dataCadastro,
            ativo = saved.ativo
        )
    }

    /**
     * Busca usuário por email
     */
    fun findByEmail(email: String): Usuario? {
        return usuarioRepository.findByEmail(email)
    }
}

// -------------------------------------------------------------

/**
 * Extension function para converter Competidor em Response
 */
fun Competidor.toResponse(): CompetidorResponse {
    return CompetidorResponse(
        // ID deve ser não-nulo após a persistência no banco de dados.
        id = this.id!!,
        email = this.email,
        nome = this.nome,
        telefone = this.telefone,
        tipo = TipoUsuario.COMPETIDOR,
        dataCadastro = this.dataCadastro,
        ativo = this.ativo,
        nomeEquipe = this.nomeEquipe,
        cidade = this.cidade,
        estado = this.estado,
        pais = this.pais,
        experienciaAnos = this.experienciaAnos,
        biografia = this.biografia,

        // CORREÇÃO: Converte o tamanho da lista (Int) para Long
        totalRobos = this.robos.size.toLong(),

        // CORREÇÃO: Soma as vitórias de todos os robôs, convertendo para Long
        totalVitorias = this.robos.sumOf { it.vitorias.toLong() }
    )
}