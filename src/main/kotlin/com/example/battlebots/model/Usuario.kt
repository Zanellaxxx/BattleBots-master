package com.example.battlebots.model

import jakarta.persistence.*
import java.time.LocalDateTime
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

/**
 * Enum para tipos de usuário
 */
enum class TipoUsuario {
    COMPETIDOR,
    ADMINISTRADOR
}

/**
 * Classe base abstrata para Usuários (demonstra HERANÇA)
 * Utiliza estratégia JOINED para herança no banco de dados
 */
@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "tipo_usuario", discriminatorType = DiscriminatorType.STRING)
abstract class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    open var id: Long? = null,

    @Column(nullable = false, unique = true)
    open var email: String,

    @Column(nullable = false)
    open var senha: String,

    @Column(nullable = false)
    open var nome: String,

    @Column(name = "telefone")
    open var telefone: String? = null,

    // Estes campos NÃO precisam ser passados pela subclasse se defaults forem aceitos
    @Column(name = "data_cadastro")
    open val dataCadastro: LocalDateTime = LocalDateTime.now(),

    @Column(name = "ativo")
    open var ativo: Boolean = true
) : UserDetails {

    // ... (Métodos UserDetails e Polimorfismo aqui, sem alterações)
    override fun getAuthorities(): MutableCollection<out GrantedAuthority> {
        return this.getPermissoes()
            .map { SimpleGrantedAuthority(it) }
            .toMutableList()
    }

    override fun getPassword(): String = this.senha

    override fun getUsername(): String = this.email

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = this.ativo

    /**
     * Método abstrato que demonstra POLIMORFISMO
     */
    abstract fun getTipoUsuario(): TipoUsuario

    /**
     * Método polimórfico para obter permissões
     */
    abstract fun getPermissoes(): List<String>
}

// ==========================================================
// Subclasses (Competidor e Administrador) - CORREÇÃO APLICADA
// ==========================================================

/**
 * Classe Competidor - herda de Usuario
 */
@Entity
@Table(name = "competidores")
@DiscriminatorValue("COMPETIDOR")
open class Competidor(
    id: Long? = null,
    email: String,
    senha: String,
    nome: String,
    telefone: String? = null,

    @Column(name = "nome_equipe")
    var nomeEquipe: String = "",

    @Column(name = "cidade")
    var cidade: String? = null,

    @Column(name = "estado")
    var estado: String? = null,

    @Column(name = "pais")
    var pais: String = "Brasil",

    @Column(name = "experiencia_anos")
    var experienciaAnos: Int = 0,

    @Column(name = "biografia", length = 1000)
    var biografia: String? = null,

    @OneToMany(mappedBy = "competidor", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var robos: MutableList<Robo> = mutableListOf(),

    @OneToMany(mappedBy = "competidor", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var inscricoes: MutableList<Inscricao> = mutableListOf()

    // CORREÇÃO CRÍTICA: Chamada do construtor da classe base com argumentos nomeados
) : Usuario(
    id = id,
    email = email,
    senha = senha,
    nome = nome,
    telefone = telefone
) {

    override fun getTipoUsuario(): TipoUsuario = TipoUsuario.COMPETIDOR

    override fun getPermissoes(): List<String> = listOf(
        "ROBO_CREATE", "ROBO_READ", "ROBO_UPDATE", "ROBO_DELETE",
        "INSCRICAO_CREATE", "INSCRICAO_READ", "INSCRICAO_UPDATE", "INSCRICAO_DELETE",
        "EVENTO_READ", "LUTA_READ"
    )
}

/**
 * Classe Administrador - herda de Usuario
 */
@Entity
@Table(name = "administradores")
@DiscriminatorValue("ADMINISTRADOR")
open class Administrador(
    id: Long? = null,
    email: String,
    senha: String,
    nome: String,
    telefone: String? = null,

    @Column(name = "cargo")
    var cargo: String = "Administrador",

    @Column(name = "nivel_acesso")
    var nivelAcesso: Int = 1

    // CORREÇÃO CRÍTICA: Chamada do construtor da classe base com argumentos nomeados
) : Usuario(
    id = id,
    email = email,
    senha = senha,
    nome = nome,
    telefone = telefone
) {

    override fun getTipoUsuario(): TipoUsuario = TipoUsuario.ADMINISTRADOR

    override fun getPermissoes(): List<String> = listOf(
        "ADMIN_FULL_ACCESS",
        "USUARIO_CREATE", "USUARIO_READ", "USUARIO_UPDATE", "USUARIO_DELETE",
        "EVENTO_CREATE", "EVENTO_READ", "EVENTO_UPDATE", "EVENTO_DELETE",
        "CATEGORIA_CREATE", "CATEGORIA_READ", "CATEGORIA_UPDATE", "CATEGORIA_DELETE",
        "LUTA_CREATE", "LUTA_READ", "LUTA_UPDATE", "LUTA_DELETE",
        "INGRESSO_CREATE", "INGRESSO_READ", "INGRESSO_UPDATE", "INGRESSO_DELETE",
        "INSCRICAO_AVALIAR"
    )
}