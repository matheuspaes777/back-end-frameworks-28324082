# ADR-001 – Uso do Spring Boot como framework da API

- **Status:** Aceita
- **Data:** 2026-12-02
- **Autor:** Matheus Thiago Paes de Barros
- **Projeto:** chamados-api-28324082

## Contexto

A disciplina Back-end Frameworks exige uma API REST em Java com persistência em banco relacional, validação de entrada, testes automatizados e implantação em nuvem. O projeto é pequeno (uma entidade, um CRUD), mas precisa demonstrar boas práticas de arquitetura em camadas e ser facilmente executável por outros alunos e por plataformas como Render e Railway.

Precisamos decidir **qual framework usar** para:

- expor endpoints REST com serialização JSON;
- mapear entidades para banco relacional;
- validar entradas de forma declarativa;
- tratar erros de forma padronizada;
- configurar ambientes (dev e prod) sem mudar código;
- gerar documentação e expor *health check*.

## Decisão

Usar **Spring Boot 3.3.x** (projeto atual: 3.3.5) com Java 17, incluindo os starters:

- `spring-boot-starter-web` – Spring MVC e Jackson;
- `spring-boot-starter-data-jpa` – JPA, Hibernate e Spring Data;
- `spring-boot-starter-validation` – Bean Validation;
- `spring-boot-starter-actuator` – health check;
- `springdoc-openapi-starter-webmvc-ui` (2.6.0) – OpenAPI e Swagger UI;
- `spring-boot-starter-test` – JUnit 5, MockMvc, AssertJ.

A configuração de ambiente usa perfis (`dev` com H2, `prod` com PostgreSQL), e as credenciais de produção são lidas de variáveis de ambiente.

## Consequências

**Positivas**

- Auto-configuração reduz o código de infraestrutura: não há `DataSource`, `EntityManagerFactory` nem conversor JSON escritos à mão.
- Padrões amplamente conhecidos e documentados, o que facilita a leitura por outros alunos e por professores.
- `@RestControllerAdvice` e `ProblemDetail` padronizam os erros sem código repetido.
- Perfis e variáveis de ambiente resolvem dev/prod sem alterar o código.
- Ecossistema pronto para deploy: health check via Actuator, build em JAR executável, suporte a Docker.
- `@SpringBootTest` e `MockMvc` permitem testar a API inteira em memória.

**Negativas e custos**

- Muitas convenções implícitas (auto-configuração, proxies de transação), que podem confundir quem está começando.
- Tempo de inicialização maior e consumo de memória maior que frameworks minimalistas.
- Dependência de um ciclo de versões: é preciso acompanhar atualizações e o fim de suporte de cada linha (ex.: 3.3.x).
- O `spring.jpa.open-in-view` está habilitado por padrão e gera aviso no log; precisa ser tratado em uma revisão futura.

## Alternativas consideradas

| Alternativa                         | Prós                                                                 | Contras                                                                                  | Motivo de não escolher                                                     |
|-------------------------------------|----------------------------------------------------------------------|------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|
| **Quarkus**                         | Inicialização rápida, bom para contêineres e native image.           | Menos presente em material de disciplina; mais configuração específica para o aluno.     | Curva de aprendizado e material de apoio menor na disciplina.              |
| **Jakarta EE puro (servidor de app)** | Padrão da especificação, sem framework proprietário.                | Muito código de infraestrutura; configuração de servidor mais trabalhosa.                | Escopo do projeto não justifica a complexidade de configuração.            |
| **Micronaut**                       | Compilação antecipada, baixo consumo de memória.                     | Ecossistema menor no contexto da disciplina; mais anotações específicas.                 | Mesmo motivo do Quarkus.                                                   |
| **Javalin / Spark (microframeworks)** | Muito simples, pouca mágica.                                        | Sem ORM integrado, validação e documentação próprias; precisaria montar tudo manualmente. | Obrigaria a reimplementar o que o Spring já oferece.                       |
| **Node.js com Express/NestJS**      | Stack única com o front-end, ecossistema grande.                     | Fora da linguagem exigida pela disciplina (Java).                                        | Requisito da disciplina.                                                   |

## Revisão

Esta decisão deve ser revisitada se:

- o projeto crescer a ponto de exigir microsserviços com inicialização muito rápida (avaliar Quarkus ou Micronaut);
- a linha 3.3.x sair de suporte e a atualização para uma linha mais recente exigir mudanças relevantes.
