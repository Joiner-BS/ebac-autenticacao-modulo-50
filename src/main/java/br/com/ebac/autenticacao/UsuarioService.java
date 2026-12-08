package br.com.ebac.autenticacao;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Implementa o cadastro e a autenticação direta dos usuários.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // O Spring fornece as dependências pelo construtor.
    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Cadastra um usuário, armazenando somente o hash da senha.
     */
    @Transactional
    public UsuarioResponse cadastrar(CredenciaisRequest dados) {

        validarTamanhoSenha(dados.senha());

        // Padroniza o nome para cadastro e consultas.
        String nomeUsuario = normalizarUsuario(dados.usuario());

        if (usuarioRepository.existsByUsuario(nomeUsuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Usuário já cadastrado."
            );
        }

        // Gera o hash com BCrypt e salt aleatório.
        String senhaHash = passwordEncoder.encode(dados.senha());

        Usuario usuario = new Usuario(nomeUsuario, senhaHash);

        Usuario salvo = usuarioRepository.save(usuario);

        // A resposta não expõe a senha nem o hash.
        return new UsuarioResponse(
                salvo.getId(),
                salvo.getUsuario()
        );
    }

    /**
     * Confere as credenciais para a requisição atual.
     * Não cria sessão nem gera token.
     */
    @Transactional(readOnly = true)
    public void autenticar(CredenciaisRequest dados) {

        validarTamanhoSenha(dados.senha());

        String nomeUsuario = normalizarUsuario(dados.usuario());

        // Primeiro caso de erro exigido pelo exercício.
        Usuario usuario = usuarioRepository.findByUsuario(nomeUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuário não encontrado."
                ));

        // Compara a senha recebida com o hash armazenado.
        boolean senhaCorreta = passwordEncoder.matches(
                dados.senha(),
                usuario.getSenhaHash()
        );

        // Segundo caso de erro exigido pelo exercício.
        if (!senhaCorreta) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Senha incorreta."
            );
        }

        // Concluir o método sem exceção significa autenticação válida.
    }

    /**
     * Trata nomes com letras maiúsculas e minúsculas como iguais.
     * A senha não recebe essa transformação.
     */
    private String normalizarUsuario(String usuario) {
        return usuario.toLowerCase(Locale.ROOT);
    }

    /**
     * Limita a senha a 72 bytes em UTF-8 para uso com BCrypt.
     *
     * Caracteres e bytes são medidas diferentes:
     * letras acentuadas e emojis podem ocupar vários bytes.
     * Esta verificação complementa o @Size do DTO.
     */
    private void validarTamanhoSenha(String senha) {

        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A senha deve ter no máximo 72 bytes em UTF-8."
            );
        }
    }
}
