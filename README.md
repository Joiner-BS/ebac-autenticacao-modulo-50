# Autenticação direta — Módulo 50 EBAC

API de estudo com Spring Boot e PostgreSQL que recebe usuário e senha
no corpo da requisição e valida as credenciais no banco de dados.

Não utiliza sessões, JWT, OAuth2 ou geração de tokens.
Cada chamada à rota protegida exige uma nova validação das credenciais.

## Tecnologias

- Java 25
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Jakarta Validation
- Spring Security Crypto / BCrypt

## Funcionamento

O cadastro recebe usuário e senha, gera um hash BCrypt com custo 12
e armazena somente o hash no banco.

Na rota protegida, a aplicação busca o usuário e utiliza
PasswordEncoder.matches() para conferir a senha informada.

O nome de usuário é normalizado para letras minúsculas.
A senha é preservada exatamente como recebida.

## Estrutura

- Usuario: entidade persistida na tabela usuarios.
- UsuarioRepository: busca usuários e verifica duplicidade.
- CredenciaisRequest: recebe usuário e senha.
- UsuarioResponse: retorna somente id e usuário.
- SenhaConfig: configura o BCryptPasswordEncoder.
- UsuarioService: implementa cadastro e autenticação.
- UsuarioController: disponibiliza as rotas HTTP.
- GlobalExceptionHandler: retorna as mensagens dos erros previstos.

## Configuração

Prepare o PostgreSQL com:

- Host: localhost
- Porta: 5432
- Banco: ebac_modulo50
- Usuário proprietário: ebac_modulo50_app

Defina a variável de ambiente EBAC_MODULO50_DB_PASSWORD
com a senha desse usuário do PostgreSQL.

A senha real do banco não deve ser incluída no repositório.

A aplicação utiliza a porta HTTP 8090.

A configuração spring.jpa.hibernate.ddl-auto=update cria ou atualiza
as tabelas durante este exercício.

## Execução

No IntelliJ:

1. Abra o projeto e sincronize o Maven.
2. Selecione o JDK 25.
3. Configure a execução da classe principal do pacote
   br.com.ebac.autenticacao.
4. Adicione a variável EBAC_MODULO50_DB_PASSWORD.
5. Inicie a aplicação.

Alternativamente, com a variável disponível no terminal:

Git Bash ou Linux/macOS:

```bash
./mvnw spring-boot:run
```

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

## Endpoints

| Método | Rota | Função |
|---|---|---|
| POST | /usuarios | Cadastrar usuário |
| POST | /acesso | Validar credenciais e acessar conteúdo protegido |

No Postman, utilize Authorization → No Auth.
As credenciais são enviadas em Body → raw → JSON.

### Cadastro

POST http://localhost:8090/usuarios

```json
{
  "usuario": "aluno50",
  "senha": "Estudo50!Teste"
}
```

Resposta: 201 Created.

```json
{
  "id": 1,
  "usuario": "aluno50"
}
```

O identificador pode variar. A senha e o hash não são retornados.

### Acesso protegido

POST http://localhost:8090/acesso

```json
{
  "usuario": "aluno50",
  "senha": "Estudo50!Teste"
}
```

Resposta: 200 OK.

```text
Acesso garantido.
```

Um acesso bem-sucedido não autoriza automaticamente chamadas futuras.
Cada requisição deve conter credenciais válidas.

## Validação de entrada

- Usuário obrigatório, com 3 a 100 caracteres.
- Usuário permite letras sem acentos, números, ponto, hífen e sublinhado.
- Senha obrigatória, com 8 a 64 caracteres conforme @Size.
- A senha também deve respeitar o limite de 72 bytes em UTF-8 do BCrypt.

Caracteres e bytes são medidas diferentes.
Por exemplo, emojis podem ocupar quatro bytes cada em UTF-8.

## Tratamento de erros

| Situação | Status | Mensagem |
|---|---|---|
| Usuário já cadastrado | 409 | Usuário já cadastrado. |
| Usuário inexistente no acesso | 401 | Usuário não encontrado. |
| Senha incorreta | 401 | Senha incorreta. |
| Campos inválidos ou ausentes | 400 | Dados inválidos. Verifique usuário e senha. |
| Senha acima de 72 bytes | 400 | A senha deve ter no máximo 72 bytes em UTF-8. |

## Verificações manuais realizadas

- Cadastro com retorno 201.
- Resposta sem exposição da senha ou do hash.
- Persistência com hash BCrypt no PostgreSQL.
- Acesso correto com retorno 200.
- Usuário inexistente com retorno 401 e mensagem específica.
- Senha incorreta com retorno 401 e mensagem específica.
- Nova conferência de credenciais em cada requisição.
- Corpo JSON vazio rejeitado com 400.
- Cadastro duplicado rejeitado com 409.
- Senha acima de 72 bytes rejeitada com 400.

## Escopo

Projeto didático de autenticação direta, conforme o enunciado.

As mensagens distintas para usuário inexistente e senha incorreta
atendem ao requisito do exercício, mas revelam se um usuário existe.
Em aplicações de produção, costuma-se utilizar uma mensagem genérica.

Em uma implantação real, o tráfego de credenciais deve utilizar HTTPS.
O hash protege o armazenamento; não protege sozinho o transporte.

Os usuários cadastrados ficam no banco local e não são incluídos
automaticamente ao clonar o repositório.