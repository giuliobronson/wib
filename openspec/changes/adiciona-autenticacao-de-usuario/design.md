# Design

## Context

Motivação em `proposal.md` (Why); comportamento esperado em `specs/autenticacao/spec.md`.

Estado atual relevante:

- Backend Spring Boot 4.1 + Spring Modulith 2.1, ainda sem módulos de domínio. Não há Spring Security. `WebConfig` prefixa todo `@RestController` com `/api`.
- SPA React e API ficam **na mesma origem**: em produção o `Dockerfile` copia o build do frontend para `static/` do Spring Boot; em desenvolvimento o Vite (`:5173`) faz proxy **apenas de `/api`** para `:8080`.
- `spring-modulith-starter-jpa` já está no `pom.xml`, mas nada cria a tabela `event_publication`; não há ferramenta de migração e `ddl-auto` está no padrão (`none`).
- Testes do backend exigem o PostgreSQL do `compose.yaml` no ar. O frontend só tem `lint` e `build` (sem testes).

## Goals / Non-Goals

**Goals:**
- Fluxo de login totalmente conduzido pelo backend (padrão BFF), sem SDK de autenticação no navegador.
- Rotas de autenticação sob `/api/auth/**`, para funcionarem com o proxy do Vite sem alterá-lo.
- Expor aos demais módulos um "usuário atual" com identificador interno, sem que eles conheçam Auth0, OIDC ou Spring Security.
- Schema do banco 100% versionado pelo Flyway desde a primeira tabela.

**Non-Goals:**
- Chamar APIs do Auth0 em nome do usuário (nenhum access/refresh token é guardado).
- Automatizar a configuração do tenant Auth0 (Deploy CLI/Terraform); será manual e documentada.
- Testcontainers ou mudança na estratégia de testes atual.
- Roteamento no frontend (react-router); a "rota protegida" é renderização condicional.

## Decisions

### D1. Auth0 como provedor, aplicação do tipo Regular Web App
Confidential client: o client secret fica só no backend; fluxo authorization code com PKCE conduzido pelo `oauth2Login` do Spring Security.
*Alternativas*: Zitadel Cloud (melhor portabilidade, plano grátis menor), Cognito (sem exportação de hashes de senha), Firebase (fluxo pensado para SDK no navegador, incompatível com BFF). Auth0 venceu por plano grátis, maturidade e documentação para Spring.

### D2. Sessão stateful com Spring Session JDBC
A sessão é a prova de identidade; o Auth0 só é usado no login. O ID token é lido uma vez no callback e descartado, assim como access/refresh tokens.
- Cookie `SESSION`, `HttpOnly`, `Secure`, `SameSite=Lax`, `Path=/`.
- Troca do id de sessão no login (proteção de *session fixation*, padrão do Spring Security).
- **Inatividade: 30 min** (`spring.session.timeout`). **Vida máxima: 24 h**, via filtro que compara o `creationTime` da sessão e a invalida se ultrapassado (Spring Session não oferece vida máxima nativamente). Ambos configuráveis por propriedade.
- Repositório do `OAuth2AuthorizedClient` não é usado para persistir tokens: após o callback, a sessão guarda apenas o principal do wib (ver D5).

*Alternativa considerada*: stateless com access token do Auth0 em cookie + refresh token rotativo. Descartada: exigia refresh coordenado (single-flight, Web Locks, reuse interval), repositórios custom para state/PKCE e não oferecia logout imediato. O Postgres já existe, então sessão no banco não adiciona infraestrutura e escala horizontalmente.

### D3. Rotas de autenticação sob `/api/auth`
```
GET  /api/auth/login              -> inicia o fluxo (authorization endpoint base URI)
GET  /api/auth/callback/auth0     -> redirect URI registrado no Auth0
POST /api/auth/logout             -> invalida a sessão e redireciona ao logout do Auth0
GET  /api/me                      -> usuário atual
```
Login e logout são **navegações de topo** (link e `<form method="post">`), nunca `fetch`: os redirects para o domínio do Auth0 seriam bloqueados por CORS em `fetch`.
O backend monta as URLs de callback e de logout a partir dos headers `X-Forwarded-*` (`server.forward-headers-strategy=framework`). Em dev, o proxy do Vite troca o `Host` pelo do backend (`localhost:8080`), então é configurado com `xfwd: true` para enviar `X-Forwarded-Host: localhost:5173`. Assim o `redirect_uri` gerado por `{baseUrl}` aponta para o Vite e o callback volta pelo proxy. Em produção, o proxy TLS envia os mesmos headers.

### D4. Respostas da API: 401 em vez de redirect
`authenticationEntryPoint` para `/api/**` retorna `401` (`HttpStatusEntryPoint`). Falhas de login (erro do provedor, cancelamento, e-mail não verificado) redirecionam para `/?error=<code>` (`login-failed`, `email-not-verified`), que a SPA traduz em mensagem.

### D5. Cadastro no primeiro login e principal do wib
Um `OidcUserService` customizado, após o Spring validar o ID token:
1. Se `email_verified != true` → lança `OAuth2AuthenticationException("email-not-verified")` (sem cadastro, sem sessão autenticada).
2. Resolve o usuário a partir da identidade (`sub`), cadastrando ou vinculando conforme D6, e atualiza `email`, `name` e `last_login_at`.
3. Retorna um principal do wib (`AuthenticatedUser`: id interno, e-mail, name) que também implementa `OidcUser`, para que só ele (e não tokens) vá para a sessão serializada.

Tabelas `users` e `identities` (um usuário tem uma identidade por forma de entrada):
```
users
id               uuid        PK
email            text        NOT NULL      -- sem UNIQUE: pode mudar no provedor
name             text
created_at       timestamptz NOT NULL
last_login_at    timestamptz NOT NULL
-- índice em lower(email)

identities
id               uuid        PK
user_id          uuid        NOT NULL REFERENCES users(id)
auth0_sub        text        UNIQUE NOT NULL
email            text        NOT NULL
created_at       timestamptz NOT NULL
last_login_at    timestamptz NOT NULL
-- índice em user_id
```
Tabelas de domínio futuras referenciam `users.id`, nunca `auth0_sub`.

### D6. Vínculo de contas no wib por e-mail verificado
No Auth0, cada forma de entrada continua sendo um usuário separado, com `sub` próprio. O wib junta as identidades com o mesmo e-mail verificado num único `users`.

O `OidcUserService` (D5) resolve o usuário numa única transação:
1. Só chega aqui identidade com `email_verified = true` (D5, passo 1). Identidade não verificada nunca é vinculada.
2. Procura `identities` por `auth0_sub`. Se achar, a sessão pertence ao `user_id` dela; atualiza `email` e `last_login_at` da identidade e `email`, `name` e `last_login_at` do usuário.
3. Se não achar, procura `users` por `lower(email) = lower(<e-mail do login>)`:
   - nenhum: cria o usuário e a identidade (primeiro login);
   - um: cria a identidade ligada a ele (vínculo);
   - mais de um: não escolhe. Recusa com `OAuth2AuthenticationException("login-failed")` e registra o erro.
4. **Falha no vínculo nega o login.** Qualquer erro desfaz a transação inteira, e o login cai no fluxo de falha de D4 (`/?error=login-failed`). Nenhum usuário parcial é gravado.

Não há lock entre o passo 3 e a gravação. O `UNIQUE` em `auth0_sub` cobre a corrida de um mesmo `sub`, mas dois primeiros logins simultâneos com o mesmo e-mail por formas de entrada diferentes podem criar dois usuários (ver Risks).

O vínculo confia no `email_verified` do provedor. Na conexão e-mail+senha do Auth0 ele só fica `true` depois da verificação. No Google, vem verificado pelo próprio Google.

*Alternativas*:
- Vínculo no Auth0, com Action post-login e `api.authentication.setPrimaryUser`: descartado. Em auth0.com/pricing (consultado em 2026-11-29), o plano Free lista "Account Linking: Not available"; o recurso só vem a partir do Essentials. O tenant atual está em free trial, então um teste lá poderia depender de um recurso que deixa de existir quando o trial acabar.
- Aceitar contas separadas por provedor: confunde o usuário.

### D7. CSRF: padrão do Spring Security, configuração para SPA
`CookieCsrfTokenRepository.withHttpOnlyFalse()`: o backend emite o cookie `XSRF-TOKEN`; o wrapper de `fetch` lê o cookie e envia `X-XSRF-TOKEN` em métodos que alteram estado. O formulário de logout envia o mesmo valor no campo `_csrf`.
O handler é o `CsrfTokenRequestAttributeHandler` simples, com `csrfRequestAttributeName = null`. O nome nulo carrega o token em toda requisição, então o cookie é emitido sem filtro extra (ex.: em `GET /api/me`). O `csrf.spa()` do Spring Security não é usado: ele exige token mascarado (XOR) no campo `_csrf`, e a SPA só tem o valor cru do cookie. O mascaramento protege tokens renderizados no corpo da resposta (BREACH); aqui o token só trafega no cookie.
*Alternativas*: só `SameSite=Lax` (frágil a subdomínios same-site e GETs que mudam estado); Fetch Metadata (não cobre same-site).

### D8. Módulo Modulith `auth`
```
io.github.giuliobronson.wib.auth            <- API pública do módulo
    CurrentUser            (interface/serviço: id, email, name do usuário da requisição)
io.github.giuliobronson.wib.auth.internal   <- config de segurança, OidcUserService,
                                               entidades/repositórios de users e identities,
                                               controllers
```
Outros módulos dependem apenas de `CurrentUser`. `ModularityTests` valida a fronteira.
Nenhum evento é publicado nesta change; a tabela `event_publication` é criada porque o starter JPA do Modulith registra a entidade e `ddl-auto=validate` falharia sem ela.

### D9. Flyway
- Dependências: starter do Flyway do Boot 4 + `flyway-database-postgresql`.
- `spring.jpa.hibernate.ddl-auto=validate`; `spring.session.jdbc.initialize-schema=never`.
- Pastas por módulo e versões por timestamp (a numeração é global entre pastas):
```
db/migration/shared/V20261128_0001__spring_session.sql     (schema-postgresql.sql do Spring Session)
db/migration/shared/V20261128_0002__modulith_events.sql   (event_publication)
db/migration/auth/V20261128_0003__users_and_identities.sql
```
`spring.flyway.locations=classpath:db/migration/shared,classpath:db/migration/auth`.
*Alternativa*: Liquibase — abstração multi-banco e rollback declarativo não agregam com um único Postgres.

### D10. Frontend
- `api.ts`: wrapper de `fetch` com `credentials: 'same-origin'`, header `X-XSRF-TOKEN` em métodos não-GET e notificação de `401`.
- `AuthProvider` (contexto React): chama `GET /api/me` ao iniciar; estados `carregando | anonimo | autenticado`; volta para `anonimo` em qualquer `401`.
- `LoginScreen`: link "Entrar" para `/api/auth/login`; lê `?error=` e exibe a mensagem correspondente.
- Cabeçalho autenticado: nome/e-mail + formulário POST "Sair".
- O template do Vite em `App.tsx` é substituído.

## Risks / Trade-offs

- [Bloquear um usuário no Auth0 não derruba sessões ativas no wib] → vida máxima de 24 h limita a janela; "deslogar todos" fica para change futura.
- [Exportação de hashes de senha do Auth0 só via suporte] → acoplamento ao Auth0 limitado a `issuer-uri` e client id/secret; `users.id` interno isola o domínio do `sub`.
- [Sem lock no vínculo (D6), dois primeiros logins simultâneos com o mesmo e-mail por formas de entrada diferentes (Google e e-mail+senha no mesmo instante) criam dois usuários. A partir daí, uma nova forma de entrada com esse e-mail cai no caso "mais de um candidato" e é recusada; as identidades já cadastradas continuam entrando, cada uma no seu usuário] → cenário improvável com um usuário por pessoa entrando à mão; se acontecer, os usuários duplicados são juntados manualmente no banco. Um `pg_advisory_xact_lock(hashtext(lower(email)))` antes da busca por e-mail elimina a corrida, se for preciso no futuro.
- [Vínculo por e-mail confia no `email_verified` do provedor; um provedor que marque e-mails como verificados sem checar permitiria tomar a conta de outra pessoa] → hoje só há e-mail+senha do Auth0 (com verificação ativa) e Google; qualquer nova conexão precisa ser avaliada antes de entrar.
- [Cookie `Secure` em `http://localhost` no dev] → navegadores modernos tratam `localhost` como contexto seguro; se algum não aceitar, tornar `secure` configurável por perfil.
- [Sessão serializada com objetos do Spring Security quebra entre versões] → a sessão guarda só o principal do wib (D5); em upgrade, invalidar sessões é aceitável (usuário só refaz login).
- [Tabelas de sessão crescem] → limpeza periódica do Spring Session JDBC (cron padrão) habilitada.
- [Nomes de starters no Boot 4 modularizado] → confirmar na documentação do Boot 4.1 em vez de copiar de tutoriais antigos.
- [Schema da `event_publication` para o starter JPA do Modulith 2.1] → derivar da documentação/esquema oficial do Modulith 2.1 e confirmar com `ddl-auto=validate` subindo a aplicação.

## Migration Plan

1. Criar e configurar o tenant Auth0 (aplicação, conexões, URLs) conforme README.
2. Preencher as novas variáveis no `.env` / ambiente de produção.
3. Deploy: Flyway aplica as migrações na subida. Não há dados existentes a migrar.
4. Rollback: reverter o deploy; as tabelas criadas não são usadas pela versão anterior e podem permanecer.
