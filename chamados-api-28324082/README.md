# chamados-api-28324082 – Aula 7

Aluno: Matheus Thiago Paes de Barros – RA 28324082 – Back-end Frameworks (UNG)

Qualidade e documentação: perfis `dev` e `prod`, documentação OpenAPI/Swagger, testes unitários de service (JUnit 5 + Mockito) e testes de integração com MockMvc.

## Executar

```bash
mvn spring-boot:run                              # perfil dev (H2 em memória)
java -jar target/chamados-api-28324082-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod   # exige DB_URL, DB_USERNAME e DB_PASSWORD
```

## Documentação da API

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Testes

```bash
mvn test
```

- `service/ChamadoServiceTest`: regras de negócio com Mockito.
- `controller/ChamadoControllerTest`: CRUD, validação e documentação via MockMvc.

## Endpoints

Os mesmos da aula 6, em `/api/chamados` e `/api/chamados/{id}`.

## Documentação do projeto (aula 8)

Os artefatos de planejamento ficam na pasta [`docs/`](docs/):

- [Requisitos funcionais e não funcionais](docs/requisitos.md)
- [Arquitetura em camadas](docs/arquitetura.md)
- [ADR-001: uso do Spring Boot](docs/adr-001-spring-boot.md)
- [Riscos técnicos](docs/riscos.md)
- [Matriz de rastreabilidade](docs/matriz-rastreabilidade.md)
