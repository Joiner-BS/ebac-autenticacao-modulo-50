package br.com.ebac.autenticacao;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configura o componente utilizado para proteger
 * e verificar as senhas dos usuários.
 */
@Configuration
public class SenhaConfig {

    /**
     * Disponibiliza um PasswordEncoder para injeção no serviço.
     *
     * O custo 12 controla o esforço computacional do BCrypt.
     * Cada geração de hash utiliza um salt aleatório.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}