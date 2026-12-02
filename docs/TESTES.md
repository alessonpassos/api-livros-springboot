# Evidências dos testes

Aplicação executada com `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) em http://localhost:8080, com o banco recém-criado (pasta `data/` apagada antes do primeiro teste).

> Cole abaixo, em cada teste, o **print da ferramenta HTTP** (Thunder Client/Postman/Insomnia) ou a **saída do `curl -i`** obtida na sua máquina, e marque o resultado.

| # | Requisição | Resultado esperado | Comando (curl) | Obtido |
|---|---|---|---|---|
| 1 | `GET /livros` | JSON com os 3 livros iniciais e a quantidade (200) | `curl -i http://localhost:8080/livros` | ☐ |
| 2 | `POST /livros` | Livro incluído e status 201 | `curl -i -X POST http://localhost:8080/livros -H "Content-Type: application/json" -d '{"titulo":"A Sociedade do Anel","autor":"J. R. R. Tolkien","ano":1954,"genero":"Fantasia"}'` | ☐ |
| 3 | `GET /livros` | Livro recém-cadastrado aparece (quantidade 4) | `curl -i http://localhost:8080/livros` | ☐ |
| 4 | `PUT /livros/2` | Dados alterados e registro atualizado retornado (200) | `curl -i -X PUT http://localhost:8080/livros/2 -H "Content-Type: application/json" -d '{"titulo":"O Hobbit — Edição revisada","autor":"J. R. R. Tolkien","ano":1937,"genero":"Fantasia"}'` | ☐ |
| 5 | `GET /livros` | Dados atualizados aparecem | `curl -i http://localhost:8080/livros` | ☐ |
| 6 | `DELETE /livros/3` | Livro excluído e operação confirmada (200) | `curl -i -X DELETE http://localhost:8080/livros/3` | ☐ |
| 7 | `GET /livros` | Livro excluído não aparece mais | `curl -i http://localhost:8080/livros` | ☐ |
| 8 | `PUT /livros/9999` | Status 404 | `curl -i -X PUT http://localhost:8080/livros/9999 -H "Content-Type: application/json" -d '{"titulo":"X","autor":"Y","ano":2000,"genero":"Z"}'` | ☐ |
| 9 | `DELETE /livros/9999` | Status 404 | `curl -i -X DELETE http://localhost:8080/livros/9999` | ☐ |
| 10 | `POST /livros` sem campo obrigatório | Status 400 e mensagem compreensível | `curl -i -X POST http://localhost:8080/livros -H "Content-Type: application/json" -d '{"autor":"Y","ano":2000,"genero":"Z"}'` | ☐ |

> No Windows (CMD/PowerShell), prefira executar os testes pelo Thunder Client/Postman, pois o escape de aspas do `curl` é diferente.

## Teste de não duplicação da carga inicial

1. Execute a aplicação e faça `GET /livros` (3 livros).
2. Pare a aplicação (Ctrl + C) e execute novamente.
3. Faça `GET /livros` — a quantidade continua a mesma (sem duplicar).

## Testes automatizados

```bash
./mvnw test
```

Cole aqui a saída final (`Tests run: 11, Failures: 0, Errors: 0 ... BUILD SUCCESS`).

## Prints / saídas dos testes

(adicione as imagens em `docs/img/` e referencie-as aqui)
