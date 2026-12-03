# chamados-api-28324082 – Aula 6

Aluno: Matheus Thiago Paes de Barros – RA 28324082 – Back-end Frameworks (UNG)

CRUD completo de chamados, com DTOs, validação (Bean Validation) e tratamento global de erros.

## Endpoints

| Método | Caminho              | Descrição                          | Respostas            |
|--------|----------------------|------------------------------------|----------------------|
| GET    | /api/chamados        | Lista todos os chamados            | 200                  |
| GET    | /api/chamados/{id}   | Busca um chamado                   | 200 / 404            |
| POST   | /api/chamados        | Cria um chamado (status ABERTO)    | 201 / 400            |
| PUT    | /api/chamados/{id}   | Atualiza título, descrição e prioridade | 200 / 400 / 404 |
| DELETE | /api/chamados/{id}   | Exclui um chamado                  | 204 / 404            |

O status não é alterado pelo PUT.

Erros usam `application/problem+json` (ProblemDetail), tratados pelo `GlobalExceptionHandler`. Validação retorna 400 com o campo `campos`.

## Exemplos

```bash
curl -i -X POST http://localhost:8080/api/chamados -H "Content-Type: application/json" \
  -d '{"titulo":"Impressora sem conexão","descricao":"Setor financeiro","prioridade":"ALTA"}'

curl -i http://localhost:8080/api/chamados/1

curl -i -X PUT http://localhost:8080/api/chamados/1 -H "Content-Type: application/json" \
  -d '{"titulo":"Editado","descricao":"Novos detalhes","prioridade":"MEDIA"}'

curl -i -X DELETE http://localhost:8080/api/chamados/1

curl -i -X POST http://localhost:8080/api/chamados -H "Content-Type: application/json" -d '{"titulo":""}'
```
