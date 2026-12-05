# Proposal

## Why

O wib ainda não tem nenhuma noção de usuário: qualquer pessoa que acesse a aplicação veria os mesmos dados, o que é inaceitável para um app que vai guardar orçamento, carteira de investimentos e conexões bancárias (Pluggy). Hoje há um único usuário, mas o produto será aberto para cadastro público, então a identidade precisa nascer multiusuário antes de qualquer módulo de domínio ser construído — cada módulo futuro dependerá de "quem é o usuário atual".

## What Changes

- Login delegado ao **Auth0** (OIDC authorization code), com duas formas de entrada: **e-mail+senha** e **Google**. Cadastro, verificação de e-mail e recuperação de senha ficam a cargo do Auth0.
- **Vínculo de contas** desde o primeiro dia: a mesma pessoa entrando por e-mail+senha ou Google, com o mesmo e-mail verificado, é um único usuário no wib.
- Acesso ao wib exige **e-mail verificado**; logins com e-mail não verificado são recusados com mensagem orientando a verificação.
- **Sessão stateful** no servidor, persistida no PostgreSQL; o navegador recebe apenas um cookie com identificador opaco (`HttpOnly`, `Secure`, `SameSite=Lax`). Nenhum token do Auth0 é guardado no navegador nem após o login.
- Sessão expira por inatividade e por tempo máximo de vida; logout encerra a sessão no wib imediatamente e também a sessão no Auth0.
- Proteção contra **CSRF** em todas as requisições que alteram estado.
- Cadastro do usuário no wib feito automaticamente no primeiro login, com identificador interno próprio (independente do provedor).
- Endpoint `GET /api/me` retornando o usuário autenticado; requisições não autenticadas a `/api/**` recebem `401`.
- Frontend: tela de entrada (botão "Entrar"), exibição do usuário logado com botão "Sair", e retorno à tela de entrada quando a sessão expira.
- Adoção do **Flyway** como ferramenta de migração do banco, incluindo o schema das sessões e o registro de eventos do Spring Modulith (que hoje não é criado por ninguém).
- Novo módulo Spring Modulith `auth`.

## Capabilities

### New Capabilities
- `autenticacao`: identidade do usuário no wib — entrada via provedor externo, exigência de e-mail verificado, vínculo de contas, cadastro no primeiro acesso, ciclo de vida da sessão (expiração e logout), proteção CSRF e consulta do usuário atual.

### Modified Capabilities
<!-- Nenhuma: não há specs existentes no projeto. -->

## Impact

- **Backend**: novas dependências (Spring Security com OAuth2 Client, Spring Session JDBC, Flyway + suporte a PostgreSQL); novo pacote/módulo `auth`; configuração de segurança global (todas as rotas `/api/**` passam a exigir autenticação, exceto as de login); `application.properties` ganha `ddl-auto=validate` e configuração de sessão/Flyway.
- **Banco**: primeiras migrações versionadas — tabelas de sessão, `event_publication` do Modulith, `users` e `identities`.
- **Frontend**: `App.tsx` deixa de ser o template do Vite; novo wrapper de `fetch` (header CSRF, tratamento de `401`).
- **Configuração/operação**: novas variáveis de ambiente do Auth0 (`backend/.env.example`, README, `docker run` de produção); tenant Auth0 configurado manualmente (aplicação, conexões, URLs de callback/logout); README documenta o passo a passo.
- **Fora de escopo**: tela de perfil, exclusão de conta, "deslogar todos os dispositivos", MFA, papéis/administração.
