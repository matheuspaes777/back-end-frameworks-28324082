# Matriz de rastreabilidade – chamados-api-28324082

**Aluno:** Matheus Thiago Paes de Barros

Relaciona cada requisito de [requisitos.md](requisitos.md) aos endpoints que o implementam e aos testes que o verificam.

Os testes estão em `src/test/java/br/com/ung/chamados/`:

- `controller/ChamadoControllerTest` – testes de API com MockMvc, em classes aninhadas por operação (`Criar`, `Listar`, `BuscarPorId`, `Atualizar`, `Excluir`, `Documentacao`);
- `service/ChamadoServiceTest` – testes unitários da camada de serviço;
- `ChamadoControllerTest` (pacote raiz) – CRUD básico e validação;
- `HealthEndpointTest` – health check.

## 1. Requisitos × endpoints × testes

| Requisito | Descrição resumida                          | Endpoint(s)                          | Código HTTP esperado          | Testes que verificam                                                                                                   |
|-----------|---------------------------------------------|--------------------------------------|-------------------------------|------------------------------------------------------------------------------------------------------------------------|
| RF01      | Criar chamado                               | `POST /api/chamados`                 | 201                           | `Criar.retorna201ComStatusAbertoEId`; `ChamadoControllerTest.crudCompletoRetornaStatusCorretos`                        |
| RF02      | Status inicial `ABERTO`, cliente não define | `POST /api/chamados`                 | 201                           | `Criar.retorna201ComStatusAbertoEId`; `Criar.ignoraStatusEnviadoPeloCliente`; `ChamadoServiceTest.criar_sempreDefineStatusAbertoIndependentementeDaEntrada` |
| RF03      | Listar chamados                             | `GET /api/chamados`                  | 200                           | `Listar.retorna200ComArrayDeChamados`; `ChamadoServiceTest.listar_retornaTodosOsChamadosConvertidosParaResponse`; `ChamadoServiceTest.listar_quandoNaoHaChamados_retornaListaVazia` |
| RF04      | Buscar por id                               | `GET /api/chamados/{id}`             | 200 / 404                     | `BuscarPorId.quandoExiste_retorna200`; `BuscarPorId.quandoNaoExiste_retorna404ComDetalhe`; `BuscarPorId.idNaoNumerico_retorna400`; `ChamadoServiceTest.buscarPorId_quandoExiste_retornaChamadoComTodosOsCampos`; `ChamadoServiceTest.buscarPorId_quandoNaoExiste_lancaExcecao` |
| RF05      | Atualizar sem alterar status                | `PUT /api/chamados/{id}`             | 200                           | `Atualizar.retorna200ESemAlterarStatus`; `ChamadoServiceTest.atualizar_alteraCamposMasNaoOStatus`; `ChamadoServiceTest.atualizar_preservaDataCriacao`; `ChamadoControllerTest.crudCompletoRetornaStatusCorretos` |
| RF06      | Atualizar inexistente → 404                 | `PUT /api/chamados/{id}`             | 404                           | `Atualizar.quandoNaoExiste_retorna404`; `ChamadoControllerTest.crudCompletoRetornaStatusCorretos`                      |
| RF07      | Excluir chamado                             | `DELETE /api/chamados/{id}`          | 204 / 404                     | `Excluir.retorna204_eDepoisBuscaRetorna404`; `Excluir.quandoNaoExiste_retorna404`                                     |
| RF08      | Validação de entrada → 400 com campos       | `POST` e `PUT /api/chamados`         | 400                           | `Criar.tituloVazio_retorna400ComCamposInvalidos`; `Criar.semPrioridade_retorna400ComCampoPrioridade`; `Criar.tituloComMaisDe120Caracteres_retorna400`; `Criar.descricaoComMaisDe1000Caracteres_retorna400`; `Criar.prioridadeDesconhecida_retorna400`; `Criar.jsonMalformado_retorna400`; `Atualizar.comDadosInvalidos_retorna400`; `ChamadoControllerTest.validacaoRetornaBadRequestComCampos` |
| RF09      | Erros em ProblemDetail                      | Todos                                | 400 / 404 / 500               | `Criar.tituloVazio_retorna400ComCamposInvalidos`; `BuscarPorId.quandoNaoExiste_retorna404ComDetalhe`                  |
| RF10      | OpenAPI e Swagger UI                        | `/v3/api-docs`, `/swagger-ui.html`   | 200 / redirecionamento        | `Documentacao.openApiEstaDisponivel`; `Documentacao.swaggerUiRedirecionaParaAInterface`                              |
| RF11      | Health check                                | `GET /actuator/health`               | 200 (`status` = `UP`)         | `HealthEndpointTest.healthRetornaUp`                                                                                   |

## 2. Requisitos não funcionais × verificação

| Requisito | Como é verificado                                                                                  | Situação                                              |
|-----------|----------------------------------------------------------------------------------------------------|-------------------------------------------------------|
| RNF01     | `pom.xml` (`java.version` 17; `spring-boot-starter-parent` 3.3.5)                                  | Verificado por build                                  |
| RNF02     | Testes rodam com H2 (perfil `dev`); PostgreSQL só é verificado em execução manual ou no deploy     | Parcial                                               |
| RNF03     | `application.properties`, `application-dev.properties`, `application-prod.properties`             | Verificado por inspeção                               |
| RNF04     | Bean Validation em `ChamadoRequest`; ausência de segredos no repositório (`grep`)                 | Parcial: sem autenticação (R01)                       |
| RNF05     | Estrutura de pacotes (ver `arquitetura.md`)                                                       | Verificado por inspeção                               |
| RNF06     | `mvn test` executa a suíte completa                                                                | Verificado por execução                               |
| RNF08     | Não há teste de carga                                                                              | Não verificado (R05)                                  |
| RNF09     | `mvn spring-boot:run` e `java -jar`                                                               | Verificado manualmente                                |
| RNF10     | `HealthEndpointTest`                                                                              | Verificado por teste                                  |
| RNF11     | Respostas com `application/json` e `application/problem+json`                                     | Verificado pelos testes de API                        |

## 3. Requisitos sem cobertura integral

- **Listagem paginada** – não implementada (R05).
- **Autenticação e autorização** – fora do escopo atual (R01).
- **Transições de status** (`EM_ANDAMENTO`, `FECHADO`) – não há endpoint para alterar o status; o requisito de fluxo ficou para uma próxima entrega.
- **Controle de concorrência** – sem `@Version` (R07).

Para manter esta matriz honesta, ela deve ser revisada sempre que um endpoint ou teste for adicionado ou removido.
