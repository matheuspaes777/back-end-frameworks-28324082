# chamados-api-28324082

[![CI/CD](https://github.com/matheuspaes777/back-end-frameworks/actions/workflows/ci-cd.yml/badge.svg)](https://github.com/matheuspaes777/back-end-frameworks/actions/workflows/ci-cd.yml)

API REST de chamados (tickets) desenvolvida na disciplina **Back-end Frameworks – UNG**.

- **Aluno:** Matheus Thiago Paes de Barros
- **Aula:** 9
- **Stack:** Java 17, Spring Boot 3.3, Spring Web, Spring Data JPA, Bean Validation, H2 (dev), PostgreSQL (prod)

## Estrutura

```
br.com.ung.chamados
├── domain        Chamado (entidade), StatusChamado, PrioridadeChamado
├── repository    ChamadoRepository (Spring Data JPA)
├── dto           ChamadoRequest, ChamadoResponse
├── service       ChamadoService
├── controller    ChamadoController (/api/v1/chamados)
└── exception     ChamadoNaoEncontradoException, GlobalExceptionHandler (@RestControllerAdvice)
```

## Endpoints

| Método | Caminho              | Descrição                              | Resposta                 |
|--------|----------------------|----------------------------------------|--------------------------|
| GET    | /api/v1/chamados        | Lista todos os chamados                | 200 OK                   |
| GET    | /api/v1/chamados/{id}   | Busca um chamado pelo id               | 200 OK / 404 Not Found   |
| POST   | /api/v1/chamados        | Cria um chamado (status ABERTO)        | 201 Created / 400        |
| PUT    | /api/v1/chamados/{id}   | Atualiza titulo, descricao e prioridade | 200 OK / 400 / 404       |
| DELETE | /api/v1/chamados/{id}   | Exclui um chamado                      | 204 No Content / 404     |

O status não é alterado pelo PUT.

### Corpo do POST e do PUT (`ChamadoRequest`)

```json
{
  "titulo": "Impressora sem conexão",
  "descricao": "Setor financeiro não consegue imprimir",
  "prioridade": "ALTA"
}
```

Validação (Bean Validation):

- `titulo`: obrigatório, máximo 120 caracteres.
- `descricao`: opcional, máximo 1000 caracteres.
- `prioridade`: obrigatória. Valores: `BAIXA`, `MEDIA`, `ALTA`.
- `status` (somente leitura na resposta): `ABERTO`, `EM_ANDAMENTO`, `FECHADO`.

### Formato de erro

Erros usam `application/problem+json` (ProblemDetail). Validação retorna 400 com os campos inválidos em `campos`:

```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Dados inválidos",
  "campos": { "titulo": "titulo é obrigatório" }
}
```

Recurso inexistente retorna 404 com `detail` = `Chamado não encontrado: id 99`.

## Como executar (perfil dev, H2 em memória)

```bash
mvn spring-boot:run
```

- API: http://localhost:8080/api/v1/chamados
- Console H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:chamados`, usuário `sa`, senha vazia)

## Exemplos de requisições

Os exemplos usam `curl`. No Windows, use `curl.exe` no PowerShell e aspas duplas dentro do JSON, como abaixo.

**Criar (201 Created)**

```bash
curl -i -X POST http://localhost:8080/api/v1/chamados \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Teste","descricao":"Primeiro chamado","prioridade":"MEDIA"}'
```

**Listar (200 OK)**

```bash
curl -i http://localhost:8080/api/v1/chamados
```

**Buscar por id (200 OK, ou 404 se não existir)**

```bash
curl -i http://localhost:8080/api/v1/chamados/1
```

**Atualizar (200 OK)**

```bash
curl -i -X PUT http://localhost:8080/api/v1/chamados/1 \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Teste editado","descricao":"Agora com detalhes","prioridade":"ALTA"}'
```

**Excluir (204 No Content, ou 404 se não existir)**

```bash
curl -i -X DELETE http://localhost:8080/api/v1/chamados/1
```

**Validação inválida (400 Bad Request)**

```bash
curl -i -X POST http://localhost:8080/api/v1/chamados \
  -H "Content-Type: application/json" \
  -d '{"titulo":"","prioridade":null}'
```

## Documentação da API (Swagger UI)

Com a aplicação rodando, acesse:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Especificação OpenAPI (JSON): http://localhost:8080/v3/api-docs

A documentação é gerada pelo springdoc-openapi (`springdoc-openapi-starter-webmvc-ui`) e fica disponível nos perfis dev e prod.

## Perfis

| Perfil | Arquivo                          | Banco                              |
|--------|----------------------------------|------------------------------------|
| dev    | `application-dev.properties`     | H2 em memória (padrão)             |
| prod   | `application-prod.properties`    | PostgreSQL via variáveis de ambiente |

## Rodar com Docker (Docker Compose)

Sobe a API e o PostgreSQL 16 juntos. As credenciais vêm de um arquivo `.env`, que não vai para o Git.

```bash
cp .env.example .env          # PowerShell: copy .env.example .env
# edite .env e troque POSTGRES_PASSWORD
docker compose up -d --build
curl -i http://localhost:8080/actuator/health
docker compose down           # o volume pgdata é mantido
```

- API: http://localhost:8080/api/v1/chamados
- Health check: http://localhost:8080/actuator/health
- O container roda com o perfil `prod`, como usuário não-root. O `HEALTHCHECK` do Dockerfile consulta `/actuator/health`.
- Só build da imagem: `docker build -t chamados-api-28324082 .`

## Perfil de produção (PostgreSQL)

As credenciais são lidas de variáveis de ambiente. Nunca grave senhas reais no repositório.

```bash
export DB_URL=jdbc:postgresql://localhost:5432/chamados
export DB_USERNAME=seu_usuario
export DB_PASSWORD=sua_senha
java -jar target/chamados-api-28324082-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

No PowerShell use `$env:DB_URL = "..."` no lugar de `export`.

## Testes e cobertura

Pré-requisitos: JDK 17 e Maven 3.9+.

```bash
# Somente testes (unitários + integração)
mvn test

# Build completo: testes + relatório de cobertura JaCoCo (fase verify)
mvn clean verify
```

Relatórios gerados em `target/`:

- Testes: `target/surefire-reports/` (arquivos `.txt` e `.xml` por classe de teste)
- Cobertura: `target/site/jacoco/index.html` (abra no navegador)

Suítes:

- `service/ChamadoServiceTest`: testes unitários das regras de negócio com JUnit 5 e Mockito (repositório mockado). Regras cobertas: status `ABERTO` na criação, PUT que nunca altera o status, preservação da data de criação, exceção `ChamadoNaoEncontradoException` em buscar/atualizar/excluir sem persistência indevida.
- `controller/ChamadoControllerTest`: testes de integração com MockMvc contra o perfil dev (H2), cobrindo todos os endpoints de `/api/v1/chamados` (GET lista, GET por id, POST, PUT, DELETE) com seus códigos (200, 201, 204, 400, 404), a validação de campos e os endpoints de documentação (`/v3/api-docs`, `/swagger-ui.html`).
- Cada teste de integração roda em transação que é desfeita ao final.
- `HealthEndpointTest`: `/actuator/health` responde 200 com `status: UP`.

### Integração contínua (GitHub Actions)

O workflow `.github/workflows/ci-cd.yml` roda em push para `main`/`aula11` e em pull requests para `main`. Ele executa `mvn -B clean verify`, publica `target/surefire-reports/` e `target/site/jacoco/` como artefato `relatorios-testes-e-cobertura` (aba *Actions* de cada execução) e tem dois jobs:

1. **build-test:** `mvn -B verify` e build da imagem Docker.
2. **deploy:** só em push para `main`, depois do build-test. Dispara o deploy do Render se o secret `RENDER_DEPLOY_HOOK_URL` estiver configurado; se não estiver, o passo é pulado com uma mensagem.

## Deploy

Instruções completas para Render e Railway (variáveis de ambiente, comando de build e start, health check) estão em [docs/DEPLOY.md](docs/DEPLOY.md).

Resumo: o deploy usa o `Dockerfile`. Variáveis obrigatórias: `SPRING_PROFILES_ACTIVE=prod`, `DB_URL` (no formato `jdbc:postgresql://...`), `DB_USERNAME` e `DB_PASSWORD`. Opcionais: `DDL_AUTO` (padrão `update`) e `PORT` (injetada pela plataforma). O health check da plataforma aponta para `/actuator/health`.

## Checklist DevOps

- [x] Build reproduzível: Maven, Java 17 fixo no `pom.xml`.
- [x] Imagem Docker multi-stage, JRE em vez de JDK, usuário não-root, versões de imagem fixadas.
- [x] `.dockerignore` e `.gitignore` excluem `target/`, `.env` e arquivos de IDE.
- [x] Configuração por variáveis de ambiente no perfil `prod`; nenhuma credencial real no repositório.
- [x] `.env.example` com placeholders versionado; `.env` ignorado.
- [x] Health check em `/actuator/health`, com detalhes ocultos; usado pelo Docker e pela plataforma.
- [x] Testes automatizados no CI (`mvn verify`), com JaCoCo.
- [x] Deploy condicional: só em `main`, e só se o secret existir.
- [ ] Schema versionado com Flyway ou Liquibase; hoje usa `ddl-auto=update` em prod.
- [ ] Scan de vulnerabilidades (dependências e imagem) no CI.
- [ ] Logs e monitoramento centralizados.
- [ ] Rollback documentado (redeploy da imagem anterior pela plataforma).

## Documentação do projeto

- [Requisitos funcionais e não funcionais](docs/requisitos.md)
- [Arquitetura em camadas, tecnologias e fluxo de requisição](docs/arquitetura.md)
- [ADR-001 – Uso do Spring Boot](docs/adr-001-spring-boot.md)
- [Riscos técnicos e mitigações](docs/riscos.md)
- [Matriz de rastreabilidade (requisitos × endpoints × testes)](docs/matriz-rastreabilidade.md)
- [Deploy em Render e Railway](docs/DEPLOY.md)

## Observações

- Lombok não foi adicionado; os getters e setters são escritos à mão.
- Os dados do perfil dev são apagados ao parar a aplicação.
