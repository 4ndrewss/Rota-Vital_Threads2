# 🔄 CI/CD, deploy e rollback (E3)

A esteira está em [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) e roda no GitHub
Actions em todo PR para a `main` e em todo push na `main`. Os estágios são encadeados (`needs:`):
se um falha, os seguintes não começam.

1. **`1. Build e Testes`**: roda `./mvnw -B verify` (Java 21 Temurin, cache do Maven) com a suíte
   completa, incluindo os cenários Cucumber, e publica o artefato `relatorios-de-teste`.
2. **`2. Validação do container`**: roda em paralelo ao anterior e valida o build do `Dockerfile`
   (`docker build`, sem publicar).
3. **`3. Publicação da imagem (GHCR)`**: só em push na `main`, depois dos dois anteriores. Publica
   `ghcr.io/4ndrewss/rota-vital` com as tags `latest` e `<sha-curto>`.
4. **`4. Deploy Automatizado (Render)`**: só em push na `main`, depois dos três anteriores. Chama o
   Deploy Hook do Render com `ref=<SHA completo>`, e o Render reconstrói exatamente o commit aprovado.
   O Auto-Deploy do Render fica desligado, então só sobe o que passou na esteira. Depois do hook:
   - **Aguarda o deploy ficar live:** com o secret `RENDER_API_KEY`, consulta a API do Render
     (`GET /v1/services/<srv>/deploys/<dep>`) a cada 15 s, por até 20 min, e reprova em
     `build_failed`, `update_failed`, `pre_deploy_failed`, `canceled` ou `deactivated`. Sem o secret,
     o job emite um *warning* e pula esta etapa.
   - **Smoke test da URL pública:** `GET /estoque/bolsas` (contexto de Estoque) e
     `GET /historico?pagina=0&limite=1` (ambos consultando o PostgreSQL) precisam responder 200 em
     até 10 min, tempo que cobre o "acordar" do plano gratuito. Se qualquer um falhar, o job reprova.

As execuções da `main` são serializadas; execuções manuais usam outro grupo de concorrência.

> **Limite conhecido:** sem o `RENDER_API_KEY`, o smoke test pode acertar a versão anterior,
> porque o Render só troca de versão quando a nova sobe. Ele prova que a URL pública está no
> ar, mas não que o commit novo está no ar. O `/actuator/health` existe, mas só escuta em
> `127.0.0.1:8081` dentro do container (de propósito) e não é acessível pela URL pública.

## API pública

| Caminho | O que faz |
| :--- | :--- |
| https://rota-vital-api.onrender.com | Não há página inicial; a aplicação disponibiliza uma API. |
| https://rota-vital-api.onrender.com/historico | Retorna a primeira página, com até 20 registros, dos mais recentes para os mais antigos. |
| https://rota-vital-api.onrender.com/historico?pagina=0&limite=20 | Histórico paginado: retorna até 20 registros da primeira página. `pagina` começa em 0 e aceita valores até 10000; `limite` define os itens por página e aceita de 1 a 100. |
| https://rota-vital-api.onrender.com/estatisticas/sequencial?tamanho=100000 | Cálculo sequencial: processa 100000 requisições simuladas (`tamanho`) em uma única thread e retorna as estatísticas calculadas. |
| https://rota-vital-api.onrender.com/estatisticas/paralelo?tamanho=100000&threads=4 | Cálculo paralelo: processa 100000 requisições simuladas (`tamanho`) usando 4 threads (`threads`) e retorna as estatísticas calculadas. |

### Roteiro de validação manual (curl)

```bash
B=https://rota-vital-api.onrender.com
curl -X POST $B/estoque/bolsas -H 'Content-Type: application/json' -d '{"tipoSanguineo":"O-","validade":"2027-06-30"}'   # 201
curl $B/estoque/bolsas                                                                                                        # 200
curl $B/estoque/bolsas/<id>                                                                                                   # 200
curl -X POST $B/estoque/bolsas/<id>/reservas -H 'Content-Type: application/json' -d '{"requisicaoId":"req-1"}'                # 200
curl -X POST $B/estoque/bolsas/<id>/reservas -H 'Content-Type: application/json' -d '{"requisicaoId":"req-2"}'                # 409 já reservada
curl -X POST $B/estoque/bolsas -H 'Content-Type: application/json' -d '{"tipoSanguineo":"A+","validade":"2020-01-01"}'        # 201 (bolsa vencida)
curl -X POST $B/estoque/bolsas/<id-vencida>/reservas -H 'Content-Type: application/json' -d '{"requisicaoId":"req-3"}'        # 422 vencida
curl $B/estoque/bolsas/00000000-0000-0000-0000-000000000000                                                                   # 404
curl "$B/estatisticas/paralelo?tamanho=100000&threads=4"                                                                      # 200
curl "$B/historico?pagina=0&limite=2"                                                                                         # 200
```

Nos dois cálculos, a API tenta registrar no PostgreSQL do Render os dados da execução
(tipo, tamanho, quantidade de threads, tempo de processamento e data/hora). O campo
`historicoRegistrado` da resposta informa se a gravação funcionou; quando não funciona,
o cálculo ainda é retornado, acompanhado do campo `aviso`.

## Variáveis e segredos

Nenhum valor fica no repositório. A aplicação lê tudo do ambiente (`application.properties` usa
`${DB_URL}`, `${DB_USER}`, `${DB_PASSWORD}` e `${PORT}`).

| Onde | Nome | Obrigatório | Para quê |
| :--- | :--- | :--- | :--- |
| GitHub → *Settings → Secrets and variables → Actions* | `RENDER_DEPLOY_HOOK_URL` | sim | URL do Deploy Hook do serviço (já contém `?key=...`) |
| GitHub → *Settings → Secrets and variables → Actions* | `RENDER_API_KEY` | recomendado | chave da API do Render para confirmar que o deploy ficou `live` |
| GitHub (automático) | `GITHUB_TOKEN` | — | publicar no GHCR (`packages: write`) |
| Render → *Environment* | `DB_URL` | sim | JDBC do PostgreSQL do Render (`jdbc:postgresql://<host>:5432/<banco>`) |
| Render → *Environment* | `DB_USER`, `DB_PASSWORD` | sim | credenciais do PostgreSQL |
| Render → *Environment* | `PORT` | sim | porta HTTP da API (`8080`) |
| Render → *Environment* | `JAVA_TOOL_OPTIONS` | não | opções da JVM (ex.: `-XX:MaxRAMPercentage=75`) |

Os padrões do `application.properties` (`localhost` e o usuário `rotavital`) servem só para
desenvolvimento local. Em produção, se uma variável faltar, a API não sobe (não conecta ao banco).
O deploy falha no Render, que mantém a versão anterior no ar. Com o `RENDER_API_KEY`, a esteira
reprova nesse caso.

## Rollback

1. **Painel do Render (sem build):** serviço `rota-vital-api` → *Events* → deploy estável →
   **Rollback to this deploy**.
2. **Commit específico no Render:** em *Manual Deploy → Deploy a specific commit*, informe o SHA
   completo de um commit estável (o mesmo `ref` que a esteira envia pelo hook).
3. **Git:** reverta pelo fluxo normal; após o merge, a esteira publica a versão revertida.

   ```bash
   git checkout main && git pull
   git checkout -b fix/rollback-versao-anterior
   git revert <SHA_DO_COMMIT_COM_PROBLEMA> --no-edit
   git push -u origin fix/rollback-versao-anterior
   ```

## Evidências

- Esteira vermelha barrando imagem e deploy ([run](https://github.com/4ndrewss/Rota-Vital_Threads2/actions/runs/39083877310)): [print](./evidencias/e3-pipeline-vermelho.png)
- Esteira verde na `main` publicando no GHCR e no Render ([run](https://github.com/4ndrewss/Rota-Vital_Threads2/actions/runs/39092940462)): [print](./evidencias/e3-pipeline-verde.png)
- PR com checks e revisão ([PR #6](https://github.com/4ndrewss/Rota-Vital_Threads2/pull/6)): [print](./evidencias/e3-pr-pipeline.png)
- Proteção da `main` com `1. Build e Testes` obrigatório: [regra](./evidencias/e3-branch-protection.png) · [PR bloqueado](./evidencias/e3-pr-branch-protegida.png)
- API pública gravando no PostgreSQL em nuvem: [print](./evidencias/e3-api-publica.png)
