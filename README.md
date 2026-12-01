# 🏥 Rota Vital

[![CI/CD Pipeline](https://github.com/4ndrewss/Rota-Vital_Threads2/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/4ndrewss/Rota-Vital_Threads2/actions/workflows/ci.yml)

API em Java 21 + Spring Boot para cadastro e reserva de bolsas de sangue, atendimento de
requisições hospitalares e emissão de guias de transporte. Também gera requisições sintéticas,
calcula estatísticas por hospital de forma sequencial ou paralela (com N threads) e guarda o
histórico das execuções no PostgreSQL. Roda em container e é publicada automaticamente pela esteira de CI/CD.

🔗 **API pública:** <https://rota-vital-api.onrender.com>

## 👥 Integrantes

| Integrante | GitHub |
|---|---|
| Andrews Queiroz | [@4ndrewss](https://github.com/4ndrewss) |
| Caio Gilles | [@CaioGilles](https://github.com/CaioGilles) |
| Enzo Amorim | [@ENZOBRS](https://github.com/ENZOBRS) |
| Gabriela Bayo | [@gabibayo](https://github.com/gabibayo) |
| Glauco Santos | [@glaucosantos002](https://github.com/glaucosantos002) |
| Gustavo Veloso | [@velosogustavo](https://github.com/velosogustavo) |

## 🚀 Como executar

**Com Docker** (recomendado, sobe API + PostgreSQL):

```bash
cp .env.example .env
docker compose up -d --build
curl "localhost:8080/estatisticas/paralelo?tamanho=100000&threads=4"
```

**No Windows (PowerShell):** use `Copy-Item .env.example .env` no lugar de `cp` e
execute `docker compose up -d --build` normalmente.

**Sem Docker:** suba um PostgreSQL em `localhost:5432` e rode `./mvnw spring-boot:run`
(`mvnw.cmd` no Windows). Passo a passo na seção 2 do [CONTRIBUTING](./CONTRIBUTING.md#2-rodando-localmente).

| Documento | Conteúdo |
| --- | --- |
| [docs/docker.md](./docs/docker.md) | comandos, variáveis do `.env` e decisões do container |
| [docs/api.md](./docs/api.md) | endpoints, formato da resposta, erros e limites de recursos |
| [docs/deploy.md](./docs/deploy.md) | pipeline CI/CD, segredos, rollback e evidências da E3 |
| [docs/pi-tdd.md](./docs/pi-tdd.md) | histórias H1–H3, tarefas e relato do TDD |
| [docs/arquitetura/](./docs/arquitetura/) | planejamento da Parte 2, mapa de contextos e ADRs |

## 🧪 Testes

```bash
./mvnw test
./mvnw -B -Dtest=ValidadorParametrosTest test
```

No Windows, execute `.\mvnw.cmd test` no PowerShell.

Há testes unitários (regras e validação), de integração (repositório com H2), de aceitação
(endpoints HTTP, histórico e limites) e cenários BDD em Cucumber (`src/test/resources/features`,
executados pelo `RunCucumberTest`).

## ⚙️ Esteira (CI)

O [workflow](./.github/workflows/ci.yml) roda em todo PR para a `main` e em todo push na `main`.
Qualquer etapa que falhe deixa a esteira vermelha.

| Check | O que faz |
| --- | --- |
| `1. Build e Testes` | `./mvnw -B verify` no Java 21 (com cache do Maven): unitários, integração (H2), aceitação e Cucumber. Publica o artefato `relatorios-de-teste` (surefire + HTML/JSON/JUnit do Cucumber), mesmo quando falha |
| `2. Validação do container` | `docker build` do `Dockerfile`, sem publicar a imagem |
| `3. Publicação da imagem (GHCR)` | só em push na `main`, depois dos dois acima: publica `ghcr.io/4ndrewss/rota-vital` |
| `4. Deploy Automatizado (Render)` | só em push na `main`, depois dos três acima: aciona o deploy do commit aprovado, espera o Render publicá-lo quando `RENDER_API_KEY` está configurada e reprova se `GET /estoque/bolsas` e `GET /historico` na URL pública não responderem 200 em 10 min |

Para reproduzir localmente:

```bash
./mvnw -B verify "-Dcucumber.plugin=html:target/cucumber-reports/cucumber.html,json:target/cucumber-reports/cucumber.json,junit:target/cucumber-reports/cucumber.xml"
docker build -t rota-vital:ci .
```

## 🌐 Deploy

Cada merge na `main` que passa pelos checks `1` e `2` vai sozinho para <https://rota-vital-api.onrender.com>.
A imagem é publicada no GHCR, o Deploy Hook do Render recebe o SHA do commit e a esteira confere a
URL pública no fim. Não existe deploy manual no fluxo normal.

- **Variáveis** (sem valores no repositório): no Render, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `PORT` e
  `JAVA_TOOL_OPTIONS` (opcional); no GitHub Secrets, `RENDER_DEPLOY_HOOK_URL` e `RENDER_API_KEY`.
- **Reverter:** no painel do Render, *Events → deploy estável → Rollback to this deploy*. Também dá
  para usar `git revert` num PR, e a esteira publica a versão revertida.

Passo a passo, tabela de variáveis e limites da verificação em [docs/deploy.md](./docs/deploy.md).

## 🗂️ Estrutura

Árvore real de pacotes e arquivos Java da `main` na entrega da Fase 7. Os arquivos
`package-info.java` foram omitidos dos pacotes que já possuem classes; nos pacotes vazios,
foram mantidos para indicar sua existência.

```text
src/main/java/io/github/_ndrewss/rota_vital/
├── compartilhado/
│   ├── apresentacao/
│   │   ├── ApiExceptionHandler.java
│   │   └── LimiteRequisicoesFilter.java
│   ├── dados/
│   │   └── package-info.java
│   └── negocio/
│       ├── aplicacao/
│       │   └── RelogioConfiguracao.java
│       └── dominio/
│           └── package-info.java
├── estatistica/
│   ├── apresentacao/
│   │   ├── EstatisticaController.java
│   │   └── HistoricoController.java
│   ├── dados/
│   │   ├── ExecucaoHistoricoRepository.java
│   │   └── GeradorRequisicoes.java
│   └── negocio/
│       ├── aplicacao/
│       │   ├── EstatisticaService.java
│       │   ├── HistoricoService.java
│       │   └── ValidadorParametros.java
│       └── dominio/
│           ├── EstatisticaHospital.java
│           └── ExecucaoHistorico.java
├── estoque/
│   ├── apresentacao/
│   │   └── EstoqueController.java
│   ├── dados/
│   │   ├── BolsaJpa.java
│   │   ├── BolsaJpaSpringRepository.java
│   │   ├── BolsaMapper.java
│   │   └── BolsaRepositoryJpa.java
│   └── negocio/
│       ├── aplicacao/
│       │   ├── ConsultarBolsas.java
│       │   ├── RegistrarBolsa.java
│       │   ├── ReservaDeBolsas.java
│       │   ├── ReservaDeBolsasEstoque.java
│       │   ├── ReservarBolsa.java
│       │   └── ResultadoReserva.java
│       └── dominio/
│           ├── Bolsa.java
│           ├── BolsaJaReservada.java
│           ├── BolsaNaoEncontrada.java
│           ├── BolsaRepository.java
│           ├── BolsaVencida.java
│           ├── Reserva.java
│           ├── TipoSanguineo.java
│           └── Validade.java
├── expedicao/
│   ├── apresentacao/
│   │   └── ExpedicaoController.java
│   ├── dados/
│   │   └── GuiaTransporteRepositoryEmMemoria.java
│   └── negocio/
│       ├── aplicacao/
│       │   └── EmitirGuia.java
│       └── dominio/
│           ├── GuiaTransporte.java
│           └── GuiaTransporteRepository.java
├── requisicao/
│   ├── apresentacao/
│   │   └── RequisicaoController.java
│   ├── dados/
│   │   ├── RequisicaoJpa.java
│   │   ├── RequisicaoJpaSpringRepository.java
│   │   ├── RequisicaoMapper.java
│   │   └── RequisicaoRepositoryJpa.java
│   └── negocio/
│       ├── aplicacao/
│       │   ├── AtenderRequisicao.java
│       │   └── CriarRequisicao.java
│       └── dominio/
│           ├── Requisicao.java
│           ├── RequisicaoRepository.java
│           └── StatusRequisicao.java
└── RotaVitalApplication.java
```

Os testes em `src/test/java/` seguem a organização por contexto; os cenários BDD ficam
em `src/test/resources/features/`.

## 🏛️ Arquitetura e dependências entre contextos

O Rota Vital é um **monolito modular**: uma única aplicação Spring Boot, com quatro
contextos de negócio e um pacote `compartilhado` para recursos comuns. Cada contexto
possui três camadas lógicas:

| Camada | Responsabilidade |
| --- | --- |
| `apresentacao` | Controllers REST e conversão de requisições e respostas HTTP. |
| `negocio` | `aplicacao`: casos de uso e serviços; `dominio`: entidades, regras de negócio, objetos de valor e contratos de repositório. |
| `dados` | Implementações de repositórios, mapeamento de persistência e geração de dados sintéticos. |

| Contexto | Responsabilidade |
| --- | --- |
| Estoque | Cadastro, consulta e reserva de bolsas de sangue, com validação de tipo sanguíneo e validade. |
| Requisição | Criação, consulta e atendimento de pedidos hospitalares, coordenando a reserva e a emissão da guia. |
| Expedição | Emissão e consulta de guias de transporte das bolsas reservadas. |
| Estatística | Cálculo sequencial e paralelo de estatísticas por hospital e registro do histórico das execuções. |

A aplicação e suas camadas rodam juntas; o PostgreSQL fica em outro container no ambiente
local (Docker Compose). Nos testes, utiliza-se H2 em memória.

### Agregado Bolsa (Estoque)

A raiz do agregado é `Bolsa`, em `estoque/negocio/dominio`, que controla as mudanças de
estado de uma bolsa de sangue. Seus componentes são:

- `Bolsa`: entidade identificada por UUID, com tipo, validade e reserva opcional; não possui setters.
- `Reserva`: objeto imutável que associa a bolsa ao identificador de uma requisição.
- `TipoSanguineo`: objeto de valor imutável que valida os oito tipos ABO/Rh.
- `Validade`: objeto de valor imutável que verifica o vencimento da bolsa.

O método `reservar` impede a reserva de uma bolsa já reservada ou vencida. Uma bolsa
pode ser reservada no próprio dia da validade; vence somente no dia seguinte.
`BolsaRepository` é o contrato de persistência no domínio, não um componente do agregado.
Sua implementação, `BolsaRepositoryJpa`, fica em `estoque/dados`, junto de `BolsaJpa`,
`BolsaMapper` e `BolsaJpaSpringRepository`. O domínio do Estoque não depende de Spring
nem de JPA. O `ApiExceptionHandler` traduz dados inválidos em HTTP 400, bolsa inexistente
em 404, já reservada em 409 e vencida em 422.

### Dependências entre contextos

- **Requisição → Estoque:** `AtenderRequisicao` usa o contrato `ReservaDeBolsas` e recebe
  `ResultadoReserva`, sem acessar diretamente as tabelas de bolsas.
- **Requisição → Expedição:** após reservar as bolsas, `AtenderRequisicao` chama
  `EmitirGuia` e recebe a `GuiaTransporte` antes de concluir o atendimento.
- **Estatística → Requisição:** `GeradorRequisicoes` cria requisições sintéticas em memória;
  `EstatisticaService` consulta seus dados para os cálculos, sem modificar requisições
  existentes. A Requisição não depende da Estatística. Como `Requisicao` ainda possui
  setters públicos, a restrição de não alterar seus dados é uma convenção do projeto.

O pacote `compartilhado` concentra o tratamento de erros HTTP, os limites de requisições
e a configuração do relógio (`Clock`). Seu `ApiExceptionHandler` conhece as exceções do Estoque.

### Dependências entre camadas

- `negocio/dominio` não importa apresentação, aplicação, dados ou Spring Web. O domínio
  de Estatística mantém a entidade JPA `ExecucaoHistorico`.
- `apresentacao` usa aplicação e domínio. `EstatisticaController` também acessa
  `GeradorRequisicoes`, da camada de dados.
- `negocio/aplicacao` usa o domínio e seus contratos. `HistoricoService` também acessa
  `ExecucaoHistoricoRepository`, em dados, e utiliza `ResponseStatusException` do Spring Web.
- `dados` depende do domínio para implementar os contratos e mapear os objetos persistidos.

### Diferenças em relação ao plano da Parte 2

- O plano da Seção C previa o pacote `br.cesar.rotavital`; foi mantido o pacote base
  original `io.github._ndrewss.rota_vital`. A árvore acima registra os nomes realmente
  implementados, incluindo os serviços de Estatística, os mappers e os repositórios JPA.

- A Expedição possui uma implementação mínima: `GuiaTransporteRepositoryEmMemoria`
  armazena as guias em memória, sem tabela adicional no PostgreSQL. As guias são perdidas
  ao reiniciar a aplicação. O plano previa um repositório JPA para esse contexto.

- O sistema permanece um monolito modular. A separação por contextos prepara uma futura
  extração de microsserviços, conforme a Seção D: Estoque, Requisição (com Estatística
  como módulo interno) e Expedição, com bancos separados e comunicação REST. Filas e
  eventos foram planejados como evolução futura, não como parte da implementação atual.

- O atendimento atual é coordenado por `AtenderRequisicao`, por chamadas locais. Se uma
  reserva falhar, a requisição volta a ficar pendente e a guia não é emitida; não há
  compensação automática das bolsas já reservadas em pedidos com múltiplas bolsas, nem
  a saga distribuída prevista na Seção D. Para demonstração, recomenda-se uma bolsa por
  requisição.

O planejamento e os ADRs estão em [docs/arquitetura/](./docs/arquitetura/), incluindo
o [mapa de contextos](./docs/arquitetura/Mapa_de_contextos.png) e o
[documento final da Parte 2](./docs/arquitetura/Rota_Vital_U2_Parte2_Documento_Final.pdf).

Execução local e testes: veja [Como executar](#-como-executar) (`docker compose up -d --build`)
e [Testes](#-testes) (`./mvnw test`). A API pública está configurada em
<https://rota-vital-api.onrender.com>; detalhes em [docs/deploy.md](./docs/deploy.md).

## 🗺️ Story map do PI

Da esquerda para a direita, o fluxo de uso; de cima para baixo, a prioridade.

| | Gerar massa de dados | Processar | Comparar desempenho | Histórico |
| --- | --- | --- | --- | --- |
| **Antes do PI** | gerar N requisições | sequencial e paralelo | tempo gasto em ms | entidade e repositório, sem uso |
| **Release 1 (este PI)** | — | **H1** validar `tamanho` e `threads` | — | **H2** registrar execução · **H3** consultar histórico |
| **Release 2 (ideias)** | semente fixa | limites por perfil de uso | comparação entre execuções | filtrar histórico por tipo |

## 📁 Evidências

| Etapa | Onde |
| --- | --- |
| **E1 — Container** | [compose ps](./docs/evidencias/e1-compose-ps.png) · [healthcheck](./docs/evidencias/e1-api-health.png) · [requisição](./docs/evidencias/e1-api-sequencial.png) |
| **E2 — TDD e testes** | [docs/pi-tdd.md](./docs/pi-tdd.md) · [testes](./src/test/java/) · [Actions](https://github.com/4ndrewss/Rota-Vital_Threads2/actions) |
| **E3 — Deploy** | [docs/deploy.md](./docs/deploy.md#evidências) |

## 🧭 Decisões

| Decisão | Escolha | Por quê |
| --- | --- | --- |
| Imagem | `eclipse-temurin:21` multi-stage (JDK no build, JRE alpine na execução) + `postgres:16-alpine` | imagem final ~390 MB (vs ~950 MB), sem JDK/código-fonte, usuário não-root |
| Dados | PostgreSQL em volume nomeado (Compose) e gerenciado (Render) | histórico sobrevive a reinícios e rebuilds |
| Testes | JUnit 5 + MockMvc + H2 | suíte roda em segundos no build e no CI, sem banco externo |
| Branches | GitHub Flow (`main` protegida + PRs) | simples, com revisão e check verde antes do merge |
| CI/CD | GitHub Actions (testes → GHCR → deploy) + Render | integrado ao repo, imagens por SHA, deploy só com esteira verde |
| Segredos | `.env` fora do Git + GitHub Secrets + variáveis do Render | nenhuma senha ou hook no repositório ou na imagem |

## 🤖 Uso de IA

Declaração exigida pelo [CONTRIBUTING](./CONTRIBUTING.md#9-uso-de-ia); as contribuições
devem ser revisadas pelo grupo antes do commit.

- **Claude (Claude Code):** testes, código, workflow de CI e documentação inicial do PI. Prompt e
  limites em [docs/pi-tdd.md](./docs/pi-tdd.md#uso-de-ia). Também enxugou este README e separou os
  detalhes em `docs/` (prompt: *"enxugar a documentação o máximo possível e remover o que era da entrega de Threads 2"*).
  Fez também a reorganização dos pacotes por contexto, com a seção de arquitetura deste README
  (prompt: *"Você vai executar quatro cartões de refatoração do projeto rota-vital (Java, Spring, Maven).
  O objetivo é reorganizar os pacotes em contextos, sem mudar nenhum comportamento."*).
  Implementou o domínio do Estoque com TDD, cartões #07 a #12, com commits test/feat/refactor
  (prompt: *"Você vai executar a Fase 2 do projeto rota-vital: o domínio do Estoque, com TDD.
  São os cartões #07 a #12."*).
  Estendeu a esteira na Fase 5: `./mvnw -B verify` com Cucumber, artefato com os relatórios de teste,
  job separado de validação do container e esta seção de CI (prompt: *"Você vai executar a Fase 5
  (Esteira) do projeto rota-vital: integração contínua com GitHub Actions."*).
  Na Fase 6, auditou o deploy (needs, segredos, variáveis), acrescentou ao job de deploy a espera pelo
  Render e o smoke test da URL pública, testou a API pública com curl e documentou deploy, variáveis e
  rollback (prompt: *"Você vai executar a Fase 6 (Deploy) do projeto rota-vital: cada merge na main
  deve chegar sozinho a um ambiente público, só com a esteira verde."*).

- **CodeRabbit Coding Agent:** limites de recursos, paginação, Javadoc e as correções de concorrência
  e deploy por commit (*"separar as execuções manuais e enviar o commit exato pelo parâmetro ref"*).

- **Gemini (Antigravity):** pipeline CI/CD e documentação de decisões e rollback (*"Estruturar o
  pipeline completo de CI/CD no GitHub Actions (build e testes -> imagem Docker no GHCR com tags
  latest e SHA -> deploy via Deploy Hook no Render com segredos do GitHub Secrets) e documentar
  decisões e rollback no README"*).

- **ChatGPT:** atualização do README para o card #25 da Fase 7, com base nos arquivos
  das branches `main` e `fase07/readme-e-entrega` e no planejamento da Parte 2. Prompt:
  *"Documentar os quatro contextos e suas três camadas com a árvore real da main, o agregado
  Bolsa, as diferenças em relação ao plano, os comandos de execução e testes, a documentação
  de arquitetura e o deploy, preservando as contribuições existentes."* A alteração é apenas
  documental e foi revisada pelo grupo.

**Ferramenta, finalidade e validação**

| Ferramenta | Finalidade | Como foi validado |
| --- | --- | --- |
| Claude (chat) | planejamento das fases, organização dos cards no Trello e revisão de código e do README | sugestões conferidas pelo grupo antes de aplicar; o que virou código ou README passou pela esteira e pela revisão do PR |
| Claude (Claude Code) | Fases 1 e 2: pacotes por contexto e domínio do Estoque com TDD (#03 a #12) | commits `test:` vermelhos seguidos de `feat:` verdes; `./mvnw test` rodado pelo grupo e revisão do PR antes do merge |
| Gemini | Fases 3 e 4: integração entre Estoque, Requisição e Expedição (#13 a #19) e cenários BDD com Cucumber | cenários Cucumber e testes rodando no `./mvnw -B verify` da esteira e revisão do PR #16 antes do merge |
| Claude (Claude Code) | Fase 5: esteira com `verify`, Cucumber, relatórios e validação do container | PR com a esteira verde e um PR de teste com a esteira vermelha ([evidências](./docs/deploy.md#evidências)) |
| Claude (Claude Code) | Fase 6: espera pelo Render, smoke test da URL pública e docs de deploy | execução verde do job de deploy e `curl` na API pública (`GET /estoque/bolsas` e `GET /historico` com 200) |
| Claude (Claude Code) | Fase 7: conferência de `docs/arquitetura/` e desta seção de Uso de IA | leitura pelo grupo, links e arquivos conferidos no PR #19 |
| ChatGPT | Fase 7: seção de Arquitetura do README (card #25) | conferência com a árvore real da `main` e revisão do grupo no PR #19 |

**Validação:** `./mvnw -B verify` na esteira a cada PR e conferência manual pelo grupo antes do merge.

Usamos apenas dados sintéticos: a massa de requisições é gerada pelo `GeradorRequisicoes` e as
bolsas dos testes e da demonstração são fictícias. Nenhum dado real de paciente, doador ou hospital
foi enviado às ferramentas de IA.

## 📋 Gestão e Organização

* A Gestão do nosso projeto você pode acompanhar no [Trello da nossa equipe.](https://trello.com/b/nTGVCC8F/rota-vitalinfra).
* Fluxo de branches e commits no [CONTRIBUTING](./CONTRIBUTING.md).
* Convenções: tempos em milissegundos, código e comentários em português, indentação com tab.

![Quadro do Trello da equipe](./docs/evidencias/trello-quadro.png)
