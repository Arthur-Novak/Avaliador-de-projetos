# Avaliador de Projetos

API REST para cadastro e avaliação de projetos acadêmicos. Permite gerenciar **alunos**, **projetos** e **avaliações**, vincular alunos a projetos e controlar o acesso com **login, token JWT e permissões por perfil**.

---

## Tecnologias

- **Java 17**
- **Spring Boot 4.1** (Web MVC, Data JPA, Validation)
- **Spring Security** com autenticação via **JWT** (biblioteca `com.auth0:java-jwt`)
- **PostgreSQL 17**
- **Flyway** (migrations do banco)
- **Lombok**
- **springdoc-openapi** (Swagger)
- **Docker** e **Docker Compose**

---

## Estrutura do projeto

```
src/main/java/br/csi/avaliadordeprojetos
├── controller          # Endpoints da API (Aluno, Projeto, Avaliacao, Usuario, Autenticacao)
├── infra
│   ├── TradorDeErros   # Tratamento de erros (404 e erros de validação)
│   └── security        # SecurityConfig, AutenticacaoFilter, TokenServiceJWT
├── model               # Entidades e repositories (aluno, projeto, avaliacao, usuario)
└── service             # Regras de negócio

src/main/resources
├── application.properties
└── db/migration        # V1 a V4: criação das tabelas
```

### Banco de dados (migrations)

| Migration | O que faz |
|---|---|
| `V1__create-table-alunos.sql` | Cria a tabela `alunos` |
| `V2__update-aluno-create-projetos.sql` | Cria `projetos` e liga aluno ao projeto (`idprojeto`) |
| `V3__add-uuid-projeto-create-avaliacoes.sql` | Adiciona `uuid` em `projetos` e cria `avaliacoes` |
| `V4__create-table-usuarios.sql` | Cria a tabela `usuarios` (login, senha, permissão) |

As migrations rodam automaticamente quando a aplicação sobe.

---

## Como rodar

### Pré-requisitos

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) aberto, com o status **Engine running**
- Para rodar pela IDE: **JDK 17** e **IntelliJ IDEA** (ou outra IDE com Maven)

### Opção 1: tudo pelo Docker (banco + API)

Na pasta do projeto (onde está o `docker-compose.yml`):

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080`.

### Opção 2: banco no Docker e API pela IDE

1. Suba só o banco:
   ```bash
   docker compose up -d db
   ```
2. Rode a classe `AvaliadorDeProjetosApplication` pela IDE.

A aplicação está pronta quando aparecer no console:
```
Started AvaliadorDeProjetosApplication in ... seconds
```

### Parar

```bash
docker compose down
```

> `docker compose down -v` também apaga o volume, ou seja, **todos os dados do banco**.

---

## Primeiro acesso: criando o primeiro administrador

Todas as rotas, exceto o login, exigem um token. Por isso, com o banco vazio, o **primeiro usuário** precisa ser criado direto no banco.

1. Com o banco rodando, abra o terminal do PostgreSQL:
   ```bash
   docker compose exec db psql -U postgres -d avaliadordeprojetos2
   ```
2. Cole o comando abaixo e aperte Enter. Ele cria o usuário `admin@teste` com a senha `123`. A senha já está criptografada com BCrypt, que é como a API espera:
   ```sql
   INSERT INTO usuarios (login, senha, permissao)
   VALUES ('admin@teste', '$2a$10$zQrRB1fns/zjgA1255shBus/mJule/Mjjx8n8B52MPtB/V78b4rlC', 'ROLE_ADMIN');
   ```
3. Saia do terminal do PostgreSQL:
   ```
   \q
   ```

Depois disso, faça login com `admin@teste` / `123` e cadastre os outros usuários pela API (`POST /usuario`).

---

## Autenticação e autorização

### Como funciona

1. O cliente faz login em `POST /login` com login e senha.
2. A API confere os dados no banco (a senha é comparada com BCrypt) e devolve um **token JWT**.
3. Nas próximas requisições, o cliente envia o token no cabeçalho:
   ```
   Authorization: Bearer SEU_TOKEN
   ```
4. Em cada requisição, o `AutenticacaoFilter` valida o token, identifica o usuário e o `SecurityConfig` decide se ele pode acessar a rota.

O token **expira em 2 horas**. Depois disso, é preciso fazer login de novo.

No Postman: aba **Authorization** → **Auth Type: Bearer Token** → cole o token.

### Perfis

| Perfil | Valor no campo `permissao` |
|---|---|
| Administrador | `ROLE_ADMIN` |
| Aluno | `ROLE_ALUNO` |

### Regras de acesso

| Rota | Quem pode acessar |
|---|---|
| `POST /login` | Qualquer pessoa (sem token) |
| `GET /usuario` | Somente `ROLE_ADMIN` |
| `GET /aluno/listar` | `ROLE_ALUNO` ou `ROLE_ADMIN` |
| Todas as outras rotas | Qualquer usuário logado (com token válido) |

### Respostas de segurança

| Situação | Resposta |
|---|---|
| Login com senha errada ou usuário inexistente | `400 Bad Request` (`Bad credentials`) |
| Requisição sem token | `403 Forbidden` |
| Token inválido ou expirado | `403 Forbidden` |
| Usuário logado sem permissão para a rota | `403 Forbidden` |

---

## Endpoints

Base: `http://localhost:8080`

### Login

| Método | Rota | Descrição |
|---|---|---|
| POST | `/login` | Faz login e devolve o token JWT |

### Usuários

| Método | Rota | Descrição |
|---|---|---|
| POST | `/usuario` | Cadastra um usuário (a senha é salva criptografada) |
| GET | `/usuario` | Lista todos os usuários (**somente admin**) |
| GET | `/usuario/{id}` | Busca um usuário pelo id |

As consultas de usuário **não devolvem a senha**.

### Alunos

| Método | Rota | Descrição |
|---|---|---|
| GET | `/aluno/listar` | Lista todos os alunos |
| GET | `/aluno/{id}` | Busca aluno por id |
| GET | `/aluno/uuid/{uuid}` | Busca aluno por UUID |
| GET | `/aluno/projeto/{id}` | Lista os alunos de um projeto |
| POST | `/aluno` | Cadastra um aluno |
| PUT | `/aluno` | Atualiza um aluno (pelo id) |
| PUT | `/aluno/uuid` | Atualiza um aluno (pelo UUID) |
| PUT | `/aluno/{id}/atribuir-projeto` | Vincula o aluno a um projeto |
| DELETE | `/aluno/{id}` | Exclui um aluno |
| POST | `/aluno/print-json` | Exemplo didático: imprime o JSON recebido no console |

### Projetos

| Método | Rota | Descrição |
|---|---|---|
| GET | `/projeto/listar` | Lista todos os projetos |
| GET | `/projeto/{id}` | Busca projeto por id |
| GET | `/projeto/uuid/{uuid}` | Busca projeto por UUID |
| POST | `/projeto` | Cadastra um projeto |
| PUT | `/projeto` | Atualiza um projeto (pelo id) |
| PUT | `/projeto/uuid` | Atualiza um projeto (pelo UUID) |
| DELETE | `/projeto/{id}` | Exclui um projeto |

### Avaliações

| Método | Rota | Descrição |
|---|---|---|
| GET | `/avaliacao/listar` | Lista todas as avaliações |
| GET | `/avaliacao/{id}` | Busca avaliação por id |
| GET | `/avaliacao/uuid/{uuid}` | Busca avaliação por UUID |
| POST | `/avaliacao` | Cadastra uma avaliação |
| PUT | `/avaliacao` | Atualiza uma avaliação (pelo id) |
| PUT | `/avaliacao/uuid` | Atualiza uma avaliação (pelo UUID) |
| DELETE | `/avaliacao/{id}` | Exclui uma avaliação |

---

## Exemplos de requisição

### Login

`POST /login`
```json
{
  "login": "admin@teste",
  "senha": "123"
}
```
Resposta `200 OK`:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Cadastrar usuário

`POST /usuario` (com token)
```json
{
  "login": "aluno@teste",
  "senha": "123",
  "permissao": "ROLE_ALUNO"
}
```

### Cadastrar projeto

`POST /projeto` (com token)
```json
{
  "nome": "Sistema de Avaliação",
  "descricao": "Projeto da disciplina",
  "ano": 2026,
  "semestre": 2
}
```

### Cadastrar aluno

`POST /aluno` (com token)
```json
{
  "nome": "Ana Souza",
  "matricula": "12345",
  "email": "ana@email.com",
  "endereco": {
    "bairro": "Centro",
    "cep": "97050000",
    "numero": "100",
    "complemento": "Apto 1",
    "cidade": "Santa Maria",
    "uf": "RS"
  }
}
```

Validações: `nome` obrigatório, `matricula` com no máximo 8 caracteres, `email` em formato válido, `cep` com 8 ou 9 caracteres e `uf` com no máximo 2. Dados inválidos retornam `400` com a lista de campos com erro.

### Vincular aluno a um projeto

`PUT /aluno/1/atribuir-projeto` (com token)
```json
{
  "id": 1
}
```

### Cadastrar avaliação

`POST /avaliacao` (com token)
```json
{
  "nota": 9.5,
  "comentario": "Projeto muito bem desenvolvido."
}
```

---

## Coleção do Postman

A coleção com todos os endpoints está em `postman/avaliador-de-projetos.postman_collection.json`.

### Como importar

1. No Postman, clique em **Import** e escolha o arquivo da coleção.
2. Suba o banco e a API (veja [Como rodar](#como-rodar)).
3. Confira se o administrador `admin@teste` existe (veja [Primeiro acesso](#primeiro-acesso-criando-o-primeiro-administrador)).

### Como usar

A coleção já guarda o token sozinha. O **Login admin** salva o token na variável `{{token}}`, e todas as outras requisições usam essa variável como **Bearer Token** (herdado da coleção). As requisições de cadastro e de listagem também guardam os ids e UUIDs criados, então as de buscar, atualizar e excluir funcionam sem precisar copiar nada.

Rode as pastas na ordem, uma a uma ou tudo de uma vez pelo **Run collection**:

| Pasta | O que testa |
|---|---|
| 1 - Autenticação | Login do admin e login com senha errada (400) |
| 2 - Usuários | Cadastro de um usuário aluno, login dele, listagem e busca |
| 3 - Projetos | Cadastro, listagem, busca por id e UUID, atualização |
| 4 - Alunos | Cadastro, validação (400), busca, id inexistente (404), atualização, vínculo com projeto |
| 5 - Avaliações | Cadastro, listagem, busca e atualização |
| 6 - Segurança | Sem token (403), token inválido (403), permissões de ADMIN e ALUNO |
| 7 - Exclusões | Remove a avaliação, o aluno e o projeto criados nos testes |

Cada requisição tem testes automáticos na aba **Scripts** (parte **Post-response**), e o resultado aparece em **Test Results**, na área da resposta. A variável `baseUrl` da coleção vale `http://localhost:8080`.

---

## Documentação (Swagger)

O projeto tem o Swagger configurado em `/swagger-ui.html`. Com o Spring Security ativo, essa rota também exige autenticação, então para testar a API use o **Postman** (ou outra ferramenta que permita enviar o cabeçalho `Authorization`).
