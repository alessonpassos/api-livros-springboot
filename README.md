# API de Catálogo de Livros — Java, Spring Boot e Maven

API REST de **catálogo de livros** desenvolvida com Java, Spring Boot e Maven, com persistência em banco relacional (H2) via Spring Data JPA.

Disciplina: Backend Frameworks — Lista de Exercícios 2 (AV2 – Revisão 2).

## 1. Objetivo

Permitir **consultar, cadastrar, atualizar e excluir livros** por meio de uma API REST, mantendo os dados em banco de dados (não em lista em memória).

## 2. Tecnologias e versões

| Tecnologia | Versão |
|---|---|
| Java | 25 (definido em `<java.version>` no `pom.xml`) |
| Spring Boot | 3.5.7 |
| Maven (via Maven Wrapper) | 3.9.11 |
| Spring Web | gerenciada pelo Spring Boot |
| Spring Data JPA (Hibernate) | gerenciada pelo Spring Boot |
| H2 Database | gerenciada pelo Spring Boot |
| Bean Validation | gerenciada pelo Spring Boot |

> **Observação sobre versões:** o Spring Boot 3.5.x oferece suporte a Java 17 até Java 25. Se o seu JDK for outro (ex.: 21), basta alterar `<java.version>` no `pom.xml`.

## 3. Pré-requisitos

- JDK instalado (Java 25, conforme ambiente da atividade) e `JAVA_HOME` configurado.
- Acesso à internet na primeira execução (o Maven Wrapper baixa o Maven e as dependências).
- Não é necessário instalar o Maven: o projeto inclui o **Maven Wrapper** (`mvnw`, `mvnw.cmd`, `.mvn/`).
- Uma ferramenta HTTP para testes (Thunder Client, Postman, Insomnia ou `curl`).

## 4. Dependências selecionadas no Spring Initializr

- **Spring Web** — endpoints REST.
- **Spring Data JPA** — persistência.
- **H2 Database** — banco relacional.
- **Validation** (adicionada) — validação dos campos obrigatórios com `@Valid`.

Configuração do projeto: Maven · Java · Jar · Group `br.com.seunome` · Artifact/Name `api-livros`.

## 5. Como executar

```bash
git clone https://github.com/alessonpassos/api-livros-springboot.git
cd api-livros-springboot
```

**Linux/macOS**

```bash
./mvnw spring-boot:run
```

**Windows**

```bash
mvnw.cmd spring-boot:run
```

A API ficará disponível em **http://localhost:8080**.

Para rodar os testes automatizados: `./mvnw test` (Windows: `mvnw.cmd test`).

## 6. Configuração do banco de dados

Arquivo: `src/main/resources/application.properties`.

- Banco **H2 em arquivo** (`jdbc:h2:file:./data/livrosdb`), o que **preserva os dados entre reinicializações**. O arquivo é criado automaticamente na pasta `data/` (ignorada pelo Git).
- A tabela `livros` é criada pelo mapeamento JPA (`spring.jpa.hibernate.ddl-auto=update`).
- Console web do H2 (opcional): http://localhost:8080/h2-console — JDBC URL `jdbc:h2:file:./data/livrosdb`, usuário `sa`, senha em branco.
- Para recomeçar do zero, pare a aplicação e apague a pasta `data/`.

### Carga inicial

A classe `DadosIniciais` (`CommandLineRunner`) insere os três livros abaixo **somente quando a tabela está vazia**, portanto reiniciar a aplicação **não duplica** os registros.

| Título | Autor | Ano | Gênero |
|---|---|---|---|
| Harry Potter e a Pedra Filosofal | J. K. Rowling | 1997 | Fantasia |
| O Hobbit | J. R. R. Tolkien | 1937 | Fantasia |
| Dom Casmurro | Machado de Assis | 1899 | Romance |

## 7. Modelo de dados — entidade `Livro`

| Campo | Tipo | Obrigatório |
|---|---|---|
| id | Long | Gerado pelo banco (`@GeneratedValue`) |
| titulo | String | Sim |
| autor | String | Sim |
| ano | Integer | Sim (positivo) |
| genero | String | Sim |

## 8. Rotas

| Método | Endpoint | Sucesso | Erros |
|---|---|---|---|
| GET | `/livros` | 200 OK | — |
| POST | `/livros` | 201 Created | 400 |
| PUT | `/livros/{id}` | 200 OK | 400, 404 |
| DELETE | `/livros/{id}` | 200 OK | 404 |

Falhas de persistência retornam **500 Internal Server Error** com mensagem explicativa.

### 8.1 GET /livros

```bash
curl -i http://localhost:8080/livros
```

Resposta — `200 OK`:

```json
{
  "quantidade": 3,
  "livros": [
    {"id": 1, "titulo": "Harry Potter e a Pedra Filosofal", "autor": "J. K. Rowling", "ano": 1997, "genero": "Fantasia"},
    {"id": 2, "titulo": "O Hobbit", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"},
    {"id": 3, "titulo": "Dom Casmurro", "autor": "Machado de Assis", "ano": 1899, "genero": "Romance"}
  ]
}
```

### 8.2 POST /livros

```bash
curl -i -X POST http://localhost:8080/livros \
  -H "Content-Type: application/json" \
  -d '{"titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia"}'
```

Resposta — `201 Created`:

```json
{"id": 4, "titulo": "A Sociedade do Anel", "autor": "J. R. R. Tolkien", "ano": 1954, "genero": "Fantasia"}
```

Campo obrigatório ausente (ex.: sem `titulo`) — `400 Bad Request`:

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos. Verifique os campos obrigatórios.",
  "detalhes": ["O campo 'titulo' é obrigatório."],
  "timestamp": "2026-01-01T12:00:00Z"
}
```

### 8.3 PUT /livros/{id}

```bash
curl -i -X PUT http://localhost:8080/livros/2 \
  -H "Content-Type: application/json" \
  -d '{"titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"}'
```

Resposta — `200 OK`:

```json
{"id": 2, "titulo": "O Hobbit — Edição revisada", "autor": "J. R. R. Tolkien", "ano": 1937, "genero": "Fantasia"}
```

ID inexistente (ex.: `/livros/9999`) — `404 Not Found`:

```json
{
  "status": 404,
  "erro": "Not Found",
  "mensagem": "Livro com id 9999 não encontrado.",
  "detalhes": [],
  "timestamp": "2026-01-01T12:00:00Z"
}
```

### 8.4 DELETE /livros/{id}

```bash
curl -i -X DELETE http://localhost:8080/livros/3
```

Resposta — `200 OK`:

```json
{"mensagem": "Livro excluído com sucesso.", "id": 3}
```

ID inexistente — `404 Not Found` (mesmo formato de erro do PUT).

## 9. Tratamento de erros

| Situação | Status |
|---|---|
| Campo obrigatório ausente/em branco ou inválido | 400 |
| JSON malformado ou com tipo errado (ex.: `"ano": "abc"`) | 400 |
| ID da URL não numérico (ex.: `/livros/abc`) | 400 |
| Livro inexistente (PUT/DELETE) | 404 |
| Falha de persistência (banco) | 500 |

O tratamento fica centralizado em `GlobalExceptionHandler` (`@RestControllerAdvice`).

## 10. Estrutura do projeto

```
api-livros/
├── src/
│   ├── main/
│   │   ├── java/br/com/seunome/apilivros/
│   │   │   ├── ApiLivrosApplication.java
│   │   │   ├── controller/LivroController.java
│   │   │   ├── model/Livro.java
│   │   │   ├── repository/LivroRepository.java
│   │   │   ├── config/DadosIniciais.java
│   │   │   ├── dto/            (respostas JSON: lista, mensagem, erro)
│   │   │   └── exception/      (exceção 404 e tratamento global de erros)
│   │   └── resources/application.properties
│   └── test/java/br/com/seunome/apilivros/LivroApiTests.java
├── docs/TESTES.md
├── .mvn/ · mvnw · mvnw.cmd · pom.xml
├── .gitignore
└── README.md
```

## 11. Testes

- Roteiro dos 10 testes obrigatórios e evidências: [`docs/TESTES.md`](docs/TESTES.md).
- Testes automatizados (`LivroApiTests`) que reproduzem os mesmos 10 testes: `./mvnw test`.
