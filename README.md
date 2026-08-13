# VanBora Responsável API

Backend Spring Boot para o perfil **Responsável** (guardião) do app VanBora,
o serviço de transporte escolar. É a metade "responsável" da divisão do
antigo monólito `VanBora/backend` em dois produtos full-stack independentes:

- `vanbora-responsavel-api` (este projeto) — perfil Responsável.
- `vanbora-transportador-api` — perfil Transportador (trimmed a partir do
  mesmo monólito, mantido em paralelo).

Ambas as APIs compartilham o **mesmo banco de dados MySQL**. Identidade e
autenticação (entidade `User`, JWT, `CurrentUserProvider` etc.) vêm da
biblioteca compartilhada `vanbora-shared-core` (`com.vanbora:vanbora-shared-core`),
que é a fonte única da verdade para esse núcleo — não é duplicada aqui.

## Schema do banco — importante

Esta API **nunca altera o schema do banco**. `spring.jpa.hibernate.ddl-auto`
está fixado em `validate`: a aplicação falha ao iniciar se o mapeamento JPA
não bater com as tabelas existentes, em vez de tentar alterá-las.

Toda mudança de schema (novas tabelas/colunas, migrations) deve ser feita
exclusivamente através das migrations Flyway da `vanbora-transportador-api`,
que é a dona do schema. Depois de uma migration lá, replique o mapeamento das
entidades JPA aqui (se esta API também usar a tabela afetada).

## Como rodar

Pré-requisitos: Java 21 e um MySQL acessível (schema `vanbora`, ou deixe o
`createDatabaseIfNotExist=true` da URL padrão criar o schema vazio — mas as
tabelas em si só existem depois que a `vanbora-transportador-api`, dona do
Flyway, rodar as migrations).

```bash
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`.

### Variáveis de ambiente

Todas têm um default de desenvolvimento (ver `src/main/resources/application.yml`)
e devem ser as MESMAS nas duas APIs em produção, já que compartilham banco e
tokens:

| Variável | Default (dev) | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/vanbora?...` | URL JDBC do MySQL compartilhado |
| `DB_USERNAME` | `vanbora` | Usuário do banco |
| `DB_PASSWORD` | `Vanbora@123` | Senha do banco |
| `SERVER_PORT` | `8081` | Porta HTTP (a `vanbora-transportador-api` usa `8080`, para rodar as duas juntas localmente) |
| `VANBORA_JWT_SECRET` | `vanbora-dev-secret-change-me-please-0123456789-abcdefghij` | Segredo HMAC do JWT — precisa ser IGUAL nas duas APIs para os tokens serem intercambiáveis |
| `VANBORA_JWT_EXPIRATION` | `86400000` (24h) | Validade do token em ms |
| `VANBORA_UPLOADS_DIR` | `uploads` | Diretório local para fotos/anexos enviados |
| `VANBORA_PAYMENTS_PROVIDER` | `simulated` | Gateway de pagamento (`simulated` ou `mercadopago`) |
| `MERCADOPAGO_ACCESS_TOKEN` | (vazio) | Token do Mercado Pago, se `VANBORA_PAYMENTS_PROVIDER=mercadopago` |
| `VANBORA_FEE_*` | ver `application.yml` | Taxas administrativas/gateway, fidelidade, multa |

## O que este serviço expõe

- `POST /api/auth/register/guardian`, `POST /api/auth/login`, `GET /api/auth/me`
- `POST/GET/DELETE /api/account/**` — troca de senha, consentimento LGPD, push token
- `GET/PUT/POST/DELETE /api/guardians/me/**` — perfil, dependentes, dashboard,
  presença/faltas, rastreamento em tempo real, pagamentos
- `GET/POST/DELETE /api/guardians/me/payment-methods/**`
- `POST /api/guardians/me/transporters/{id}/reviews` — avaliação do transportador
- `GET/PUT/DELETE /api/guardians/me/notices/**` — mural de avisos (reações/comentários)
- `POST /api/hire-requests/**`, `GET/POST /api/guardians/me/contracts/**` — contratação e contrato
- `GET/POST /api/conversations/**` + WebSocket `/ws` (STOMP) — chat em tempo real
- `GET /api/schools` — busca no catálogo de escolas (somente leitura)
- `GET /api/config/fees` — taxas públicas do app

Endpoints de gestão do transportador (cadastro de escola, avisos autorais,
dashboard financeiro, rotas, perfil do transportador) **não existem aqui** —
vivem na `vanbora-transportador-api`.

## Porta

Padrão `8081` (variável `SERVER_PORT`), para rodar lado a lado com a
`vanbora-transportador-api` (`8080`) em desenvolvimento local.
