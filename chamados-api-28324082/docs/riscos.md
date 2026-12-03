# Riscos técnicos – chamados-api-28324082

**Aluno:** Matheus Thiago Paes de Barros

Escala usada: **Probabilidade** (Baixa, Média, Alta) × **Impacto** (Baixo, Médio, Alto). Severidade alta = impacto alto com probabilidade média ou alta.

| ID  | Risco                                                                 | Prob. | Impacto | Severidade | Mitigação                                                                                                  | Estado            |
|-----|-----------------------------------------------------------------------|-------|---------|------------|------------------------------------------------------------------------------------------------------------|-------------------|
| R01 | API sem autenticação: qualquer cliente lê, altera e exclui chamados. | Alta  | Alto    | **Alta**   | Adicionar Spring Security com autenticação (ex.: JWT ou HTTP Basic) e autorização por papel.              | Aberto (fora do escopo) |
| R02 | Credenciais de banco em texto no repositório ou em logs.              | Média | Alto    | **Alta**   | Credenciais só por variáveis de ambiente (já adotado em `prod`); secrets na plataforma; `grep` antes de publicar; nunca versionar `.env`. | Mitigado parcialmente |
| R03 | Dados do perfil `dev` (H2 em memória) perdidos ao reiniciar.          | Alta  | Baixo   | Baixa      | Uso restrito a desenvolvimento e testes; documentado no README.                                              | Aceito            |
| R04 | `ddl-auto=update` em produção altera o schema sem controle de versão. | Média | Alto    | **Alta**   | Adotar Flyway ou Liquibase com migrações versionadas; em produção usar `validate` quando o schema estabilizar (variável `DDL_AUTO`). | Aberto |
| R05 | Listagem (`GET /api/chamados`) sem paginação: resposta cresce sem limite. | Média | Médio  | Média      | Usar `Pageable` do Spring Data e retornar `Page`, com tamanho máximo definido.                              | Aberto            |
| R06 | Swagger UI e OpenAPI expostos em produção, revelando a estrutura da API. | Média | Baixo | Baixa      | Desabilitar `springdoc` em `prod` ou protegê-lo com autenticação, quando houver segurança.                   | Aberto            |
| R07 | Atualizações concorrentes sobrescrevem alterações (*lost update*).     | Baixa | Médio   | Baixa      | Adicionar coluna `@Version` na entidade para controle otimista.                                              | Aberto            |
| R08 | `spring.jpa.open-in-view` habilitado: consultas executadas durante a renderização e aviso no log. | Média | Baixo | Baixa | Definir `spring.jpa.open-in-view=false` e garantir que o service retorne DTOs já montados (o código atual já faz isso). | Aberto |
| R09 | Erro genérico (500) pode vazar detalhes internos.                     | Baixa | Médio   | Baixa      | O `GlobalExceptionHandler` já devolve mensagem genérica e registra o erro em log; manter o padrão.          | Mitigado          |
| R10 | Versão do Spring Boot (3.3.x) pode sair de suporte.                  | Média | Médio   | Média      | Verificar a página de suporte do Spring Boot e planejar atualização para uma linha suportada.               | Aberto            |
| R11 | Testes desatualizados ou quebrados por mudanças em andamento no repositório. | Média | Médio | Média | Rodar `mvn clean test` antes de cada commit; manter a matriz de rastreabilidade atualizada.                 | Em monitoramento  |
| R12 | Artefatos antigos em `target/` podem executar testes que não existem mais em `src/`. | Média | Baixo | Baixa | Executar `mvn clean test`; `target/` já está no `.gitignore`.                                                |
| R13 | Health check (`/actuator/health`) exposto sem controle de acesso.     | Baixa | Baixo   | Baixa      | Mostrar apenas `status` (configuração atual não expõe detalhes); reavaliar junto com R01.                    | Mitigado          |
| R14 | Falha de conexão com o PostgreSQL no deploy impede a aplicação de subir. | Média | Alto | **Alta**   | Health check configurado nas plataformas; variáveis de ambiente validadas no deploy; logs de inicialização revisados. | Mitigado parcialmente |
| R15 | Trabalho em paralelo no mesmo repositório (arquivos alterados enquanto a documentação era gerada). | Média | Médio | Média | Combinar uma branch por tarefa; revisar `git status` e o diff antes de cada commit.                         | Em monitoramento  |

## Ações prioritárias

1. **R01** – autenticação é o maior gap de segurança e deve ser a próxima entrega.
2. **R04** – migrações versionadas antes de qualquer uso real do perfil `prod`.
3. **R05** – paginação antes de a base crescer.
