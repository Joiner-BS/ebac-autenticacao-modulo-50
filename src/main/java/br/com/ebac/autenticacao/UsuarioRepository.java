package br.com.ebac.autenticacao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Disponibiliza as operações de acesso à tabela de usuários.
 * O Spring Data fornece a implementação desta interface.
 */
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // Busca o usuário pelo nome informado na autenticação.
    Optional<Usuario> findByUsuario(String usuario);

    // Verifica duplicidade antes de cadastrar um novo usuário.
    boolean existsByUsuario(String usuario);
}