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
4. **`4. Deploy Automatizado (Render)`**: só na `main`. Chama o Deploy Hook do Render com
   `ref=<SHA completo>`, e o Render reconstrói exatamente o commit aprovado. O Auto-Deploy do
   Render fica desligado, então só sobe o que passou na esteira.

As execuções da `main` são serializadas; execuções manuais usam outro grupo de concorrência.

## API pública

| Caminho | O que faz |
| :--- | :--- |
| https://rota-vital-api.onrender.com | Não há página inicial; a aplicação disponibiliza uma API. |
| https://rota-vital-api.onrender.com/historico | Retorna a primeira página, com até 20 registros, dos mais recentes para os mais antigos. |
| https://rota-vital-api.onrender.com/historico?pagina=0&limite=20 | Histórico paginado: retorna até 20 registros da primeira página. `pagina` começa em 0 e aceita valores até 10000; `limite` define os itens por página e aceita de 1 a 100. |
| https://rota-vital-api.onrender.com/estatisticas/sequencial?tamanho=100000 | Cálculo sequencial: processa 100000 requisições simuladas (`tamanho`) em uma única thread e retorna as estatísticas calculadas. |
| https://rota-vital-api.onrender.com/estatisticas/paralelo?tamanho=100000&threads=4 | Cálculo paralelo: processa 100000 requisições simuladas (`tamanho`) usando 4 threads (`threads`) e retorna as estatísticas calculadas. |

Nos dois cálculos, a API tenta registrar no PostgreSQL do Render os dados da execução
(tipo, tamanho, quantidade de threads, tempo de processamento e data/hora). O campo
`historicoRegistrado` da resposta informa se a gravação funcionou; quando não funciona,
o cálculo ainda é retornado, acompanhado do campo `aviso`.

## Segredos

| Onde | O quê |
| :--- | :--- |
| GitHub → *Settings → Secrets and variables → Actions* | `RENDER_DEPLOY_HOOK_URL` (URL do hook com `?key=...`) |
| GitHub (automático) | `GITHUB_TOKEN` com `packages: write` para publicar no GHCR |
| Render → *Environment Variables* | `DB_URL`, `DB_USER`, `DB_PASSWORD`, `PORT=8080`, `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75` |

## Rollback

1. **Painel do Render (sem build):** serviço `rota-vital-api` → *Events* → deploy estável →
   **Rollback to this deploy**.
2. **Commit específico no Render:** faça deploy informando o SHA completo de um commit estável.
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
