package com.example.battlebots.service

import com.example.battlebots.dto.UsuarioResponse
import com.example.battlebots.dto.TipoUsuario
import com.example.battlebots.repository.UsuarioRepository
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository
) {
    /**
     * Busca um usuário pelo email e converte para o DTO UsuarioResponse completo.
     */
    fun getUsuarioByEmail(email: String): UsuarioResponse {
        val usuario = usuarioRepository.findByEmail(email)
            ?: throw UsernameNotFoundException("Usuário com email $email não encontrado.")

        // Converte a entidade Usuario para o DTO UsuarioResponse completo
        return UsuarioResponse(
            id = usuario.id!!,
            email = usuario.email,
            nome = usuario.nome,
            telefone = usuario.telefone,
            // CORREÇÃO: Usamos getTipoUsuario() (que deve estar acessível) em vez de 'role'.
            tipo = TipoUsuario.valueOf(usuario.getTipoUsuario().name),
            dataCadastro = usuario.dataCadastro,
            ativo = usuario.ativo
        )
    }
}