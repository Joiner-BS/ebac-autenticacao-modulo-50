package br.com.ebac.autenticacao;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Centraliza o tratamento das exceções previstas na API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Preserva o status e devolve a mensagem definida pelo serviço.
     * Permite distinguir usuário inexistente de senha incorreta.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> tratarRegra(
            ResponseStatusException excecao) {

        return ResponseEntity
                .status(excecao.getStatusCode())
                .body(excecao.getReason());
    }

    /**
     * Trata campos que não atendem às restrições do DTO.
     * Não inclui valores recebidos, evitando expor a senha.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> tratarValidacao(
            MethodArgumentNotValidException excecao) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body("Dados inválidos. Verifique usuário e senha.");
    }
}