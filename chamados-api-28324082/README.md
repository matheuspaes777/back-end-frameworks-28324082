# chamados-api-28324082 – Aula 5

Aluno: Matheus Thiago Paes de Barros – RA 28324082 – Back-end Frameworks (UNG)

Primeira versão da API de Gestão de Chamados, com Spring Boot 3, Java 17 e H2 no perfil de desenvolvimento.

Camadas: `controller`, `service`, `repository`, `domain` e `dto`.

## Executar

```bash
mvn spring-boot:run
```

## Endpoints

| Método | Caminho           | Descrição          |
|--------|-------------------|--------------------|
| GET    | /api/chamados     | Lista os chamados  |
| POST   | /api/chamados     | Cria um chamado    |

Exemplo:

```bash
curl -i -X POST http://localhost:8080/api/chamados -H "Content-Type: application/json" \
  -d '{"titulo":"Teste","descricao":"Primeiro chamado","prioridade":"MEDIA"}'
```
