[![CI](https://github.com/matheuspaes777/back-end-frameworks-28324082/actions/workflows/ci.yml/badge.svg)](https://github.com/matheuspaes777/back-end-frameworks-28324082/actions/workflows/ci.yml)

# chamados-api-28324082 – Aula 9

Aluno: Matheus Thiago Paes de Barros – RA 28324082 – Back-end Frameworks (UNG)

API versionada em `/api/v1/chamados`, com filtros por status e prioridade, paginação com `Pageable` e documentação OpenAPI.

## Endpoints (v1)

| Método | Caminho                  | Descrição                                   | Respostas          |
|--------|--------------------------|---------------------------------------------|--------------------|
| GET    | /api/v1/chamados         | Lista paginada, com filtros opcionais       | 200 / 400          |
| GET    | /api/v1/chamados/{id}    | Busca um chamado                            | 200 / 404          |
| POST   | /api/v1/chamados         | Cria um chamado (status ABERTO)             | 201 / 400          |
| PUT    | /api/v1/chamados/{id}    | Atualiza título, descrição e prioridade     | 200 / 400 / 404    |
| DELETE | /api/v1/chamados/{id}    | Exclui um chamado                           | 204 / 404          |

## Filtros e paginação

Parâmetros de `GET /api/v1/chamados`:

- `status`: `ABERTO`, `EM_ANDAMENTO` ou `FECHADO`
- `prioridade`: `BAIXA`, `MEDIA` ou `ALTA`
- `page` (começa em 0), `size` (padrão 10, máximo 100), `sort` (ex.: `dataCriacao,desc`)

A resposta é uma página com `content`, `page`, `size`, `totalElements` e `totalPages`.

```bash
curl -i "http://localhost:8080/api/v1/chamados?prioridade=ALTA&page=0&size=5&sort=dataCriacao,desc"
```

## Documentação

Swagger UI: http://localhost:8080/swagger-ui.html

## Testes

```bash
mvn test
```

## Testes e cobertura (aula 10)

```bash
mvn clean verify
```

- Relatório de testes: `target/surefire-reports/`
- Relatório de cobertura JaCoCo: `target/site/jacoco/index.html`
- Pipeline de CI em `.github/workflows/ci.yml` (na raiz do repositório): executa `mvn clean verify` em cada push e pull request e publica os relatórios como artefato.
