package br.com.ebac.autenticacao;

/**
 * Dados públicos retornados após o cadastro.
 * Não inclui a senha nem seu hash.
 */
public record UsuarioResponse(
        Long id,
        String usuario
) {
}