# Deploy da chamados-api-28324082

A aplicação é empacotada pelo `Dockerfile` (multi-stage, JRE 17, usuário não-root). Tanto o Render quanto o Railway fazem build a partir dele. Os valores abaixo são **placeholders**: configure os reais no painel da plataforma, nunca no repositório.

## Variáveis de ambiente (ambas as plataformas)

| Variável | Valor | Obrigatória | Observação |
|---|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` | sim | Já vem definida no Dockerfile; repita para deixar explícito |
| `DB_URL` | `jdbc:postgresql://<host>:<porta>/<banco>` | sim | Prefixo `jdbc:` obrigatório |
| `DB_USERNAME` | `<usuario-do-banco>` | sim | Placeholder |
| `DB_PASSWORD` | `<senha-do-banco>` | sim | Secret na plataforma |
| `DDL_AUTO` | `update` (padrão) ou `validate` | não | Use `validate` quando o schema estiver estável |
| `PORT` | injetada pela plataforma | não | Lida por `server.port=${PORT:8080}` |

## Comando de build e start

- **Build (Docker):** o próprio `Dockerfile`. Não há comando separado.
- **Comando de build manual, sem Docker:** `mvn -B -DskipTests package`
- **Start manual:** `java -jar target/chamados-api-28324082-0.0.1-SNAPSHOT.jar`
- **Health check:** `GET /actuator/health` retorna `{"status":"UP"}`.

## Render

1. Crie um **PostgreSQL** (Render Postgres) e copie a *Internal Database URL* (`postgres://usuario:senha@host:5432/banco`).
2. Converta para o formato JDBC: `DB_URL=jdbc:postgresql://<host>:5432/<banco>`, com `DB_USERNAME` e `DB_PASSWORD` separados.
3. Crie um **Web Service** apontando para o repositório.
   - Runtime: **Docker** (usa o `Dockerfile`).
   - Health Check Path: `/actuator/health`.
4. Preencha as variáveis da tabela acima.
5. Em **Settings → Deploy Hook**, copie a URL do hook.
6. No GitHub, em **Settings → Secrets and variables → Actions**, crie o secret `RENDER_DEPLOY_HOOK_URL` com essa URL. Sem ele, o job de deploy do CI é pulado sem erro.

## Railway

1. No projeto, adicione o plugin **PostgreSQL**.
2. Adicione um serviço a partir do repositório. O Railway detecta o `Dockerfile` automaticamente.
3. Em **Variables**, use referências ao serviço do banco (sintaxe `${{Servico.VARIAVEL}}` conforme a [documentação de variáveis do Railway](https://docs.railway.com/variables)):

   ```
   SPRING_PROFILES_ACTIVE=prod
   DB_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
   DB_USERNAME=${{Postgres.PGUSER}}
   DB_PASSWORD=${{Postgres.PGPASSWORD}}
   ```

4. Em **Settings → Networking**, gere um domínio público.
5. Em **Settings → Healthcheck Path**, informe `/actuator/health`.

## Testar depois do deploy

```bash
curl -i https://<seu-servico>/actuator/health
curl -i https://<seu-servico>/api/chamados
```

## Checklist antes de publicar

- [ ] Nenhuma credencial real no repositório (`grep -r "password" src/` só deve mostrar placeholders).
- [ ] `.env` fora do Git; apenas `.env.example` versionado.
- [ ] CI verde na branch.
- [ ] `DB_PASSWORD` cadastrado como secret na plataforma, não como texto visível.
- [ ] Health check configurado para `/actuator/health`.
