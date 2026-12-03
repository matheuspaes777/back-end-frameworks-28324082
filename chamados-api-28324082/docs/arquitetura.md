# Arquitetura – chamados-api-28324082

**Aluno:** Matheus Thiago Paes de Barros

## 1. Visão geral

A API segue uma **arquitetura em camadas** clássica de aplicações Spring: cada camada conhece apenas a camada imediatamente abaixo dela. O fluxo de dependência é sempre de cima para baixo, e o domínio não depende de HTTP.

```
┌──────────────────────────────────────────────────────────────┐
│  Cliente HTTP (navegador, Postman, curl, Swagger UI)         │
└───────────────────────────────┬──────────────────────────────┘
                                │ JSON / HTTP
┌───────────────────────────────▼──────────────────────────────┐
│  Camada de apresentação   controller/ChamadoController       │
│  DTOs: dto/ChamadoRequest, dto/ChamadoResponse               │
│  Tratamento de erros: exception/GlobalExceptionHandler       │
└───────────────────────────────┬──────────────────────────────┘
                                │ chamadas Java
┌───────────────────────────────▼──────────────────────────────┐
│  Camada de serviço        service/ChamadoService             │
│  Regras de negócio e transações (@Transactional)             │
└───────────────────────────────┬──────────────────────────────┘
                                │ Spring Data JPA
┌───────────────────────────────▼──────────────────────────────┐
│  Camada de persistência   repository/ChamadoRepository       │
│  Interface JpaRepository<Chamado, Long>                      │
└───────────────────────────────┬──────────────────────────────┘
                                │ JPA / Hibernate
┌───────────────────────────────▼──────────────────────────────┐
│  Domínio                  domain/Chamado (entidade JPA),     │
│                           StatusChamado, PrioridadeChamado   │
└───────────────────────────────┬──────────────────────────────┘
                                │ JDBC
┌───────────────────────────────▼──────────────────────────────┐
│  Banco de dados   dev: H2 em memória  |  prod: PostgreSQL    │
└──────────────────────────────────────────────────────────────┘
```

## 2. Responsabilidade de cada pacote

| Pacote        | Classes                                                        | Responsabilidade                                                                 |
|---------------|----------------------------------------------------------------|----------------------------------------------------------------------------------|
| `controller`  | `ChamadoController`                                            | Mapeia rotas `/api/chamados`, valida o corpo com `@Valid`, define o código HTTP. |
| `dto`         | `ChamadoRequest`, `ChamadoResponse`                            | Contratos de entrada e saída. Não expõem a entidade diretamente.                 |
| `service`     | `ChamadoService`                                               | Regras de negócio: status inicial `ABERTO`, atualização sem mudar status, busca com 404. |
| `repository`  | `ChamadoRepository`                                            | Acesso a dados via Spring Data JPA.                                              |
| `domain`      | `Chamado`, `StatusChamado`, `PrioridadeChamado`                | Entidade mapeada para a tabela `chamados` e enums de estado e prioridade.        |
| `exception`   | `ChamadoNaoEncontradoException`, `GlobalExceptionHandler`      | Exceção de domínio e conversão de erros em `ProblemDetail` (`@RestControllerAdvice`). |
| raiz          | `ChamadosApiApplication`                                       | Ponto de entrada (`@SpringBootApplication`).                                     |

## 3. Tecnologias

| Tecnologia                         | Versão       | Uso                                                       |
|------------------------------------|--------------|-----------------------------------------------------------|
| Java                              | 17           | Linguagem (records, enums, `Stream.toList()`).            |
| Spring Boot                       | 3.3.5        | Framework base, auto-configuração, parent do Maven.       |
| Spring Web (MVC)                  | gerenciado   | Controllers REST e serialização JSON (Jackson).           |
| Spring Data JPA / Hibernate       | gerenciado   | Persistência e repositório.                               |
| Bean Validation (Jakarta)         | gerenciado   | Validação declarativa de `ChamadoRequest`.                |
| Spring Boot Actuator              | gerenciado   | Endpoint `/actuator/health`.                              |
| springdoc-openapi                 | 2.6.0        | Documentação OpenAPI e Swagger UI.                        |
| H2                                | gerenciado   | Banco em memória no perfil `dev`.                         |
| PostgreSQL (driver)               | gerenciado   | Banco no perfil `prod`.                                   |
| JUnit 5, MockMvc, Spring Test     | gerenciado   | Testes automatizados.                                     |
| JaCoCo                            | 0.8.12       | Cobertura de testes.                                      |
| Maven                             | 3.9.x        | Build, dependências e execução.                           |

## 4. Perfis de execução

| Aspecto            | `dev` (padrão)                          | `prod`                                      |
|--------------------|-----------------------------------------|---------------------------------------------|
| Banco              | H2 em memória (`jdbc:h2:mem:chamados`)  | PostgreSQL via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| Schema             | `create-drop` (recriado a cada start)   | `update`                                    |
| Console H2         | Habilitado em `/h2-console`             | Desabilitado                                |
| SQL no log         | Visível                                 | Oculto                                      |

A seleção é feita por `spring.profiles.active` (padrão `dev`, definido em `application.properties`).

## 5. Fluxo de uma requisição

Exemplo: `POST /api/chamados` com corpo `{"titulo":"Impressora","prioridade":"ALTA"}`.

```
1. Cliente envia POST /api/chamados (Content-Type: application/json)
2. DispatcherServlet encaminha para ChamadoController.criar(...)
3. Jackson desserializa o JSON em ChamadoRequest
   - JSON inválido ou enum desconhecido  → HttpMessageNotReadableException → 400
4. @Valid aplica as regras do record
   - Falha em titulo/prioridade         → MethodArgumentNotValidException → 400 com "campos"
5. ChamadoService.criar(request) (transação de escrita)
   - Cria Chamado com status ABERTO e dataCriacao = agora
6. ChamadoRepository.save(...) → INSERT via Hibernate
7. ChamadoResponse.from(entidade) monta o DTO de saída
8. Controller responde 201 Created com o JSON do chamado
```

Chamado inexistente em GET, PUT ou DELETE segue outro caminho: `ChamadoService.buscarEntidade` lança `ChamadoNaoEncontradoException`, e o `GlobalExceptionHandler` responde 404 com `ProblemDetail`.

## 6. Tratamento de erros

| Situação                                 | Exceção                                  | Resposta                                   |
|------------------------------------------|------------------------------------------|--------------------------------------------|
| Campo inválido                           | `MethodArgumentNotValidException`        | 400, `detail` = "Dados inválidos", `campos` |
| JSON malformado ou enum desconhecido     | `HttpMessageNotReadableException`        | 400                                        |
| Chamado não encontrado                   | `ChamadoNaoEncontradoException`          | 404, `detail` com o id                      |
| Erro inesperado                          | `Exception` (genérico)                   | 500, mensagem genérica, erro registrado em log |

## 7. Diagrama de implantação (textual)

```
[ Navegador / cliente ] ──HTTP──► [ chamados-api (JAR ou container) ]
                                          │
                       ┌──────────────────┴───────────────────┐
                       │ dev: H2 em memória (dentro do JVM)   │
                       │ prod: PostgreSQL (serviço separado)  │
                       └──────────────────────────────────────┘
                 GET /actuator/health  ◄── plataforma de deploy (health check)
```

Para instruções de implantação em Render e Railway, veja [DEPLOY.md](../DEPLOY.md).
