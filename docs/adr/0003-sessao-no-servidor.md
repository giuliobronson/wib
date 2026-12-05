# Sessão no servidor, sem tokens do provedor

A sessão do wib fica no PostgreSQL (Spring Session JDBC) e o navegador recebe só um identificador opaco em cookie `HttpOnly`, `Secure` e `SameSite=Lax`. O Auth0 é usado apenas no login: o ID token é lido uma vez no callback e descartado junto com os access e refresh tokens. A sessão guarda somente o principal do wib.

## Considered Options

- **Stateless, com access token do Auth0 em cookie e refresh token rotativo**: descartado. Exigia refresh coordenado entre abas, repositórios próprios para state e PKCE, e não permitia logout imediato. Como o PostgreSQL já existe, a sessão no banco não acrescenta infraestrutura e funciona com mais de uma instância.

## Consequences

- A sessão expira após 30 min de inatividade e, de qualquer forma, 24 h após o login. O Spring Session não tem vida máxima nativa, então ela é aplicada por um filtro próprio que compara o `creationTime`.
- Bloquear um usuário no Auth0 não derruba as sessões ativas no wib. A vida máxima de 24 h limita essa janela.
- Guardar só o principal do wib evita quebrar a desserialização das sessões quando o Spring Security muda de versão. Se quebrar mesmo assim, invalidar as sessões é aceitável: o usuário só precisa entrar de novo.
