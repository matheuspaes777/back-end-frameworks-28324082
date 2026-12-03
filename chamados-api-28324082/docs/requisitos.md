# Requisitos – API de Chamados

**Projeto:** chamados-api-28324082
**Aluno:** Matheus Thiago Paes de Barros
**Disciplina:** Back-end Frameworks – UNG

Este documento descreve o que a API de Chamados (tickets) deve fazer e as qualidades que ela deve ter. Cada requisito tem um identificador (RF = funcional, RNF = não funcional) usado na [matriz de rastreabilidade](matriz-rastreabilidade.md).

---

## 1. Contexto e escopo

A API permite registrar, consultar, editar e excluir **chamados**: pedidos de suporte com título, descrição, prioridade e status. Ela é um serviço REST em JSON, consumido por qualquer cliente HTTP (navegador, Postman, curl, outro sistema).

**Dentro do escopo:** CRUD de chamados, validação de entrada, tratamento padronizado de erros, documentação OpenAPI, perfis de execução (dev e prod).

**Fora do escopo atual:** autenticação e autorização de usuários, transições de status (`EM_ANDAMENTO`, `FECHADO`), anexos, histórico de alterações, notificações.

## 2. Entidade Chamado

| Campo        | Tipo                 | Regra                                                      |
|--------------|----------------------|------------------------------------------------------------|
| `id`         | inteiro longo        | Gerado pelo banco (auto incremento)                        |
| `titulo`     | texto                | Obrigatório, máximo 120 caracteres                         |
| `descricao`  | texto                | Opcional, máximo 1000 caracteres                           |
| `status`     | enum `StatusChamado` | `ABERTO`, `EM_ANDAMENTO`, `FECHADO`. Definido pelo sistema |
| `prioridade` | enum `PrioridadeChamado` | Obrigatória: `BAIXA`, `MEDIA`, `ALTA`                  |
| `dataCriacao`| data e hora          | Definida na criação; não muda em atualizações              |

## 3. Requisitos funcionais

| ID    | Requisito                                                                                              | Prioridade |
|-------|--------------------------------------------------------------------------------------------------------|------------|
| RF01  | O sistema deve permitir **criar** um chamado informando título, descrição e prioridade.               | Alta       |
| RF02  | Todo chamado criado deve nascer com status `ABERTO`, e o cliente não pode definir o status na criação. | Alta       |
| RF03  | O sistema deve **listar** todos os chamados.                                                           | Alta       |
| RF04  | O sistema deve permitir **buscar um chamado pelo id**. Se não existir, deve responder 404.             | Alta       |
| RF05  | O sistema deve permitir **atualizar** título, descrição e prioridade de um chamado existente. O status não é alterado por esta operação. | Alta |
| RF06  | Atualização de chamado inexistente deve responder 404.                                                 | Alta       |
| RF07  | O sistema deve permitir **excluir** um chamado existente, respondendo 204. Chamado inexistente responde 404. | Alta  |
| RF08  | Requisições com dados inválidos (título vazio ou longo, descrição longa, prioridade ausente ou desconhecida, JSON malformado) devem responder 400 com a lista dos campos inválidos. | Alta |
| RF09  | Erros devem seguir o formato *ProblemDetail* (`application/problem+json`).                             | Média      |
| RF10  | A API deve expor sua documentação OpenAPI e uma interface Swagger UI.                                  | Média      |
| RF11  | A API deve expor um endpoint de *health check* (`/actuator/health`).                                   | Média      |

## 4. Requisitos não funcionais

| ID     | Categoria         | Requisito                                                                                                                                  |
|--------|-------------------|--------------------------------------------------------------------------------------------------------------------------------------------|
| RNF01  | Tecnologia        | Java 17 e Spring Boot 3.3.x (pom.xml: Spring Boot 3.3.5).                                                                                  |
| RNF02  | Persistência      | Dados persistidos via JPA/Hibernate. Perfil dev usa H2 em memória; perfil prod usa PostgreSQL.                                              |
| RNF03  | Configuração      | Os perfis `dev` e `prod` devem ser selecionáveis sem alterar código. Credenciais de produção vêm de variáveis de ambiente, nunca do repositório. |
| RNF04  | Segurança         | Nenhum segredo versionado. Entradas validadas na borda (Bean Validation). *Atenção:* a API ainda não tem autenticação (ver riscos).       |
| RNF05  | Qualidade de código | Camadas separadas (controller, service, repository, domínio), DTOs como `record`, tratamento centralizado de exceções.                     |
| RNF06  | Testabilidade     | Testes automatizados com JUnit 5 e MockMvc cobrindo o CRUD, a validação, o service e a documentação, executados por `mvn test`.           |
| RNF07  | Manutenibilidade  | Código e documentação em português. Dependências gerenciadas pelo Maven.                                                                   |
| RNF08  | Desempenho        | Respostas de consulta em tempo aceitável para volumes pequenos. *Limitação:* a listagem ainda não é paginada.                              |
| RNF09  | Portabilidade     | Execução via `java -jar` ou `mvn spring-boot:run`, sem depender de servidor externo. Implantação descrita em `docs/DEPLOY.md`.            |
| RNF10  | Observabilidade   | Health check disponível para plataformas de deploy (Render, Railway).                                                                      |
| RNF11  | Formato           | Todas as respostas e erros em JSON, em UTF-8.                                                                                              |

## 5. Regras de negócio

1. Um chamado novo sempre começa como `ABERTO`, mesmo que o cliente envie outro valor em `status`. O campo é ignorado na entrada.
2. A atualização (PUT) substitui título, descrição e prioridade. Ela não altera `status` nem `dataCriacao`.
3. Um chamado excluído não pode mais ser lido, atualizado ou excluído de novo; essas operações respondem 404.
