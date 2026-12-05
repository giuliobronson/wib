# Login conduzido pelo backend

O fluxo OIDC é conduzido inteiramente pelo backend (padrão BFF), sem SDK de autenticação no navegador. As rotas ficam sob `/api/auth/**` para passarem pelo mesmo proxy do Vite que já atende `/api`. Login e logout são navegações de topo (um link e um `<form method="post">`), nunca `fetch`, porque os redirecionamentos para o domínio do Auth0 seriam bloqueados por CORS.

## Consequences

O backend monta as URLs de callback e de logout a partir dos headers `X-Forwarded-*` (`server.forward-headers-strategy=framework`). Em desenvolvimento, o proxy do Vite usa `xfwd: true` para que essas URLs apontem para `localhost:5173`, e não para a porta do backend. Em produção, o proxy com TLS precisa enviar os mesmos headers. Sem isso, o `redirect_uri` não bate com o registrado no Auth0.
