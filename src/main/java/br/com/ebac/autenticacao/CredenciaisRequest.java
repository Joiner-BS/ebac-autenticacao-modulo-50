package br.com.ebac.autenticacao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Representa usuário e senha recebidos no corpo da requisição.
 * Será utilizado no cadastro e no acesso protegido.
 */
public record CredenciaisRequest(

        // Nome obrigatório, sem espaços e com caracteres definidos.
        @NotBlank
        @Size(min = 3, max = 100)
        @Pattern(
                regexp = "[a-zA-Z0-9._-]+",
                message = "Use apenas letras sem acentos, números, ponto, hífen ou sublinhado."
        )
        String usuario,

        // A senha é recebida para validação ou geração do hash.
        // Nunca deve ser devolvida na resposta ou registrada em logs.
        @NotBlank
        @Size(min = 8, max = 64)
        String senha
) {
}