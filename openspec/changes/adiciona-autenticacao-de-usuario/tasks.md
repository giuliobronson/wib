# Tasks

## 1. Auth0 (verificação e configuração do tenant)

- [x] 1.1 Confirmar no auth0.com/pricing e na documentação de Actions que o plano grátis permite Actions post-login chamando a Management API e `api.authentication.setPrimaryUser`; registrar a conclusão no design (D6) e, se não permitir, parar e rever D6 com o usuário antes de seguir
- [x] 1.2 Criar tenant e aplicação Regular Web App com conexões e-mail+senha (verificação de e-mail ativa) e Google; registrar callback `http://localhost:5173/api/auth/callback/auth0` e URL de logout `http://localhost:5173/`; verificar acessando o discovery `https://<tenant>/.well-known/openid-configuration` e confirmando `end_session_endpoint`

## 2. Dependências e Flyway

- [x] 2.1 Adicionar ao `pom.xml` Spring Security, OAuth2 Client, Spring Session JDBC, Flyway e `flyway-database-postgresql`, usando os nomes de starters do Boot 4.1; verificar com `./mvnw -q dependency:tree` e `./mvnw compile`
- [x] 2.2 Criar `db/migration/shared/V20261128_0001__spring_session.sql` a partir do `schema-postgresql.sql` do Spring Session e `V20261128_0002__modulith_events.sql` com a `event_publication` do Modulith 2.1; configurar `spring.flyway.locations`, `ddl-auto=validate` e `spring.session.jdbc.initialize-schema=never`; verificar que a aplicação sobe sem erros e `flyway_schema_history` lista as duas versões
- [x] 2.3 Atualizar `backend/.env.example` com `AUTH0_ISSUER_URI`, `AUTH0_CLIENT_ID`, `AUTH0_CLIENT_SECRET` e mapear em `application.properties` (registration `auth0`, scopes `openid profile email`); verificar que a aplicação sobe lendo o `.env`

## 3. Módulo `auth`: usuários e cadastro no primeiro login

- [x] 3.1 Criar `db/migration/auth/V20261128_0003__users_and_identities.sql` conforme D5 e as entidades/repositórios de `users` e `identities` em `auth.internal`; verificar com `ddl-auto=validate` subindo e com testes de repositório (busca de identidade por `auth0_sub` e de usuário por e-mail sem diferenciar maiúsculas)
- [x] 3.2 Implementar o `OidcUserService` customizado (recusa `email_verified != true`, cadastro de usuário e identidade, atualização no login recorrente, principal `AuthenticatedUser` sem tokens); verificar com testes cobrindo os cenários "Primeiro login", "Login recorrente" e "E-mail não verificado" da spec
- [x] 3.3 Implementar o vínculo por e-mail verificado conforme D6 (busca por `lower(email)`, `pg_advisory_xact_lock`, recusa com mais de um candidato, tudo numa transação); verificar com testes de integração no PostgreSQL cobrindo "Segunda forma de entrada com o mesmo e-mail", "Ordem inversa", "Mesmo e-mail sem verificação" e "Falha ao vincular" (mais de um candidato e erro no banco desfazendo a transação, sem usuário novo gravado)
- [x] 3.4 Expor `CurrentUser` no pacote público `auth`; verificar que `ModularityTests` passa

## 4. Segurança web, sessão e endpoints

- [x] 4.1 Configurar `SecurityFilterChain`: `/api/auth/**` público, demais `/api/**` autenticados, entry point `401` para `/api/**`, `oauth2Login` com base URI `/api/auth/login` e redirection `/api/auth/callback/*`, falhas para `/?error=<code>`; liberar arquivos estáticos da SPA; verificar com testes MockMvc: `/api/me` sem sessão → `401` sem redirect, `/api/auth/login` → `302` para o Auth0
- [x] 4.2 Configurar cookie de sessão (`HttpOnly`, `Secure`, `SameSite=Lax`), timeout de inatividade de 30 min e filtro de vida máxima de 24 h (ambos por propriedade), e `server.forward-headers-strategy=framework`; verificar com testes de "Inatividade" e "Tempo máximo de vida" (sessão com `creationTime`/`lastAccessedTime` manipulados → `401`)
- [x] 4.3 Configurar CSRF para SPA (D7), incluindo emissão do cookie `XSRF-TOKEN`; verificar com testes MockMvc: POST autenticado sem token → `403`, com token → processado
- [x] 4.4 Implementar `GET /api/me` e `POST /api/auth/logout` (invalida sessão e redireciona ao `end_session_endpoint` do Auth0 com retorno ao wib); verificar com testes MockMvc usando `oidcLogin()`: `/api/me` retorna `id`, `email`, `name` sem `sub`; após logout a sessão antiga recebe `401`

## 5. Frontend

- [ ] 5.1 Criar `src/api.ts` (fetch com `credentials`, header `X-XSRF-TOKEN` em métodos não-GET, notificação de `401`); verificar com `npm run lint` e `npm run build`
- [ ] 5.2 Criar `AuthProvider`, `LoginScreen` (link "Entrar", mensagens para `?error=login-failed` e `?error=email-not-verified`) e cabeçalho autenticado com formulário POST "Sair" contendo `_csrf`; substituir o template em `App.tsx` e remover assets do template não usados; verificar com `npm run lint` e `npm run build`

## 6. Documentação e verificação integrada

- [ ] 6.1 Atualizar o README: seção de configuração do Auth0 (passo a passo do grupo 1), novas variáveis no `.env` e no `docker run` de produção, Flyway e pastas de migração; verificar seguindo o README do zero num clone limpo até o login funcionar
- [ ] 6.2 Teste manual ponta a ponta em dev (Vite + backend + Auth0): login por e-mail+senha e por Google com o mesmo e-mail resultando no mesmo `id` em `/api/me`; conta com e-mail não verificado recusada com mensagem; logout volta à tela de entrada e o Auth0 pede login de novo; cookie `SESSION` com as flags corretas no DevTools
- [ ] 6.3 Rodar `./mvnw test` e `npm run lint` e confirmar que tudo passa
