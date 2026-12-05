# wib

Aplicativo simplificado de orçamento e gestão de carteira de investimentos.

## Stack

| Parte | Tecnologia |
|---|---|
| Backend | Java 25, Spring Boot 4, Spring Modulith, Maven (wrapper incluso) |
| Frontend | React + TypeScript, Vite, Node 26 |
| Banco de dados | PostgreSQL 18, migrações com Flyway |
| Autenticação | [Auth0](https://auth0.com) (OIDC), sessão no servidor com Spring Session JDBC |
| Integração bancária | [Pluggy](https://pluggy.ai) |

## Estrutura

```
wib/
├── backend/    API Spring Boot
├── frontend/   SPA React
└── docs/       ADRs (docs/adr/) e configuração das skills de agente (docs/agents/)
```

## Pré-requisitos

- **Java 25**
- **Node 26** via [nvm](https://github.com/nvm-sh/nvm) (a versão está fixada em `frontend/.nvmrc`)
- **Docker** com Docker Compose (para o PostgreSQL)

O Maven não precisa ser instalado: use o `./mvnw` dentro de `backend/`.

## Configuração

Cada aplicação tem o próprio `.env`, que não é versionado. Copie os exemplos e preencha:

```bash
cp backend/.env.example backend/.env
```

> Segredos (como as credenciais da Pluggy e do Auth0) ficam **apenas** no backend. Variáveis do frontend (`VITE_*`) são públicas e vão para o navegador.

| Variável | Descrição |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com o PostgreSQL (os valores do exemplo batem com o `compose.yaml`) |
| `AUTH0_ISSUER_URI` | `https://<domain do Auth0>/`, **com a barra no final** (precisa ser igual ao `issuer` do Auth0) |
| `AUTH0_CLIENT_ID`, `AUTH0_CLIENT_SECRET` | Credenciais da aplicação no Auth0 |
| `PLUGGY_CLIENT_ID`, `PLUGGY_CLIENT_SECRET`, `PLUGGY_API_KEY` | Credenciais da Pluggy |

A sessão expira após 30 minutos sem uso e, em qualquer caso, 24 horas após o login. Os dois limites podem ser alterados com `SPRING_SESSION_TIMEOUT` e `WIB_SESSION_MAX_LIFETIME` (por exemplo, `1h`).

### Auth0

O login é feito pelo Auth0. O backend conduz todo o fluxo e o navegador só recebe o cookie de sessão. O tenant é configurado à mão, uma vez por ambiente:

1. Crie uma conta em [auth0.com](https://auth0.com) e um tenant (o plano Free basta).
2. Em **Applications → Applications → Create Application**, escolha **Regular Web Applications**.
3. Na aba **Settings** da aplicação, preencha:
   - **Allowed Callback URLs**: `http://localhost:5173/api/auth/callback/auth0`
   - **Allowed Logout URLs**: `http://localhost:5173/`

   Em produção, acrescente as URLs equivalentes do domínio real, separadas por vírgula: `https://<domínio>/api/auth/callback/auth0` e `https://<domínio>/`.
4. Na aba **Connections** da aplicação, deixe ativas apenas **Username-Password-Authentication** (e-mail e senha) e **google-oauth2** (Google).
   - Para produção, configure em **Authentication → Social → google-oauth2** um Client ID/Secret próprio do Google Cloud. As chaves de desenvolvimento do Auth0 servem só para testes.
5. Confira se o e-mail de verificação está ativo em **Branding → Email Templates → Verification Email**. O wib recusa contas com e-mail não verificado.
6. Confira se o Auth0 expõe o endpoint de logout:

   ```bash
   curl -s https://<domain>/.well-known/openid-configuration | grep end_session_endpoint
   ```

   Se não aparecer nada, ative a descoberta do endpoint de logout (RP-Initiated Logout) em **Settings → Advanced** do tenant.
7. Copie **Domain**, **Client ID** e **Client Secret** da aplicação para o `backend/.env` (`AUTH0_ISSUER_URI=https://<domain>/`, `AUTH0_CLIENT_ID`, `AUTH0_CLIENT_SECRET`).

Não é preciso configurar vínculo de contas (Account Linking) nem Actions no Auth0. Quem entra por e-mail+senha e por Google com o mesmo e-mail verificado vira um único usuário, e esse vínculo é feito pelo próprio wib.

## Rodando em desenvolvimento

**Banco de dados** (PostgreSQL 18, porta 5432), a partir da raiz do repositório:

```bash
docker compose up -d     # liga o banco
docker compose stop      # desliga, mantendo os dados
docker compose down -v   # apaga o container e os dados
```

**Backend** (porta 8080, requer o banco no ar):

```bash
cd backend
./mvnw spring-boot:run
```

**Frontend** (porta 5173):

```bash
cd frontend
nvm use
npm install
npm run dev
```

Acesse http://localhost:5173 (não a porta 8080: as URLs registradas no Auth0 apontam para o Vite). Em desenvolvimento, o Vite repassa as requisições para `/api` ao backend em `localhost:8080`, inclusive o login e o callback do Auth0, então não é preciso configurar CORS.

## Banco de dados e migrações

O schema é todo versionado pelo [Flyway](https://flywaydb.org), que aplica as migrações pendentes quando o backend sobe. O Hibernate só valida o schema (`ddl-auto=validate`) e nunca o altera.

As migrações ficam em `backend/src/main/resources/db/migration/`, uma pasta por módulo:

```
db/migration/
├── shared/   tabelas de infraestrutura (Spring Session, eventos do Spring Modulith)
└── auth/     usuários e identidades
```

- Nome: `V<aaaammdd>_<nnnn>__<descricao>.sql`, por exemplo `V20261128_0003__users_and_identities.sql`. A versão é global entre as pastas.
- Um módulo novo ganha a própria pasta, que precisa ser incluída em `spring.flyway.locations` no `application.properties`.
- **Nunca altere uma migração já aplicada**, nem só os comentários: o Flyway compara checksums e o backend deixa de subir. Para mudar o schema, crie uma migração nova. Em desenvolvimento, se precisar recomeçar do zero, apague o banco com `docker compose down -v`.

## Imagem de produção

O `Dockerfile` na raiz gera uma imagem única: o build do frontend é servido pelo próprio Spring Boot, então SPA e `/api` ficam na mesma origem. A configuração vem por variáveis de ambiente (as mesmas do `backend/.env.example`).

```bash
docker build -t wib .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://<host>:5432/wib -e DB_USER=wib -e DB_PASSWORD=... \
  -e AUTH0_ISSUER_URI=https://<domain>/ -e AUTH0_CLIENT_ID=... -e AUTH0_CLIENT_SECRET=... \
  -e PLUGGY_CLIENT_ID=... -e PLUGGY_CLIENT_SECRET=... -e PLUGGY_API_KEY=... \
  wib
```

A aplicação precisa ficar atrás de um proxy com HTTPS. O cookie de sessão é `Secure`, e as URLs de callback e logout do Auth0 são montadas a partir dos headers `X-Forwarded-Proto` e `X-Forwarded-Host` que o proxy envia. Registre essas URLs de produção no Auth0 (passo 3 da seção [Auth0](#auth0)).

Health check: `GET /actuator/health`.

## Testes

```bash
cd backend && ./mvnw test      # requer o banco no ar e o backend/.env preenchido; inclui a verificação de módulos do Spring Modulith
cd frontend && npm run lint
```
