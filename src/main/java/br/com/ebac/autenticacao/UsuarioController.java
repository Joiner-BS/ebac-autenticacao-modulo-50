package br.com.ebac.autenticacao;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recebe as requisições de cadastro e acesso protegido.
 */
@RestController
public class UsuarioController {

    private final UsuarioService usuarioService;

    // O Spring fornece o serviço pelo construtor.
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Cadastra um usuário e retorna somente seus dados públicos.
     * @Valid verifica as restrições declaradas no DTO.
     */
    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioResponse> cadastrar(
            @RequestBody @Valid CredenciaisRequest dados) {

        UsuarioResponse usuario = usuarioService.cadastrar(dados);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(usuario);
    }

    /**
     * Exige usuário e senha no corpo de cada requisição.
     * A mensagem protegida só é retornada após a autenticação.
     */
    @PostMapping("/acesso")
    public ResponseEntity<String> acessar(
            @RequestBody @Valid CredenciaisRequest dados) {

        // Uma falha interrompe o método e gera uma resposta de erro.
        usuarioService.autenticar(dados);

        return ResponseEntity.ok("Acesso garantido.");
    }
}