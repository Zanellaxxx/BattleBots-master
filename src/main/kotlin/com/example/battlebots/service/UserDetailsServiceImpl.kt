package com.example.battlebots.service

import com.example.battlebots.repository.UsuarioRepository
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserDetailsServiceImpl(
    private val usuarioRepository: UsuarioRepository
) : UserDetailsService {

    @Throws(UsernameNotFoundException::class)
    @Transactional(readOnly = true)
    override fun loadUserByUsername(username: String): UserDetails {
        val usuario = usuarioRepository.findByEmail(username)
            ?: throw UsernameNotFoundException("Usuário não encontrado: $username")

        // CORREÇÃO: Retorna o objeto imutável do Spring Security 'User'.
        // Isso interrompe o "Dirty Checking" do Hibernate e impede a corrupção da senha.
        return User(
            usuario.email,
            usuario.senha, // Senha hash
            usuario.authorities
        )
    }
}