package br.com.ebac.autenticacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representa um usuário cadastrado para autenticação.
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    // Identificador gerado pelo banco ao salvar.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nome utilizado na autenticação.
    // Não permite valores nulos ou usuários duplicados.
    @Column(nullable = false, unique = true, length = 100)
    private String usuario;

    // Armazena o hash gerado pelo componente de proteção de senhas.
    // A senha original não será persistida.
    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    // Construtor sem argumentos exigido pelo JPA.
    protected Usuario() {
    }

    /**
     * Recebe o nome de usuário e uma senha já transformada em hash.
     * A geração do hash será responsabilidade do serviço.
     */
    public Usuario(String usuario, String senhaHash) {
        this.usuario = usuario;
        this.senhaHash = senhaHash;
    }

    public Long getId() {
        return id;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenhaHash() {
        return senhaHash;
    }
}