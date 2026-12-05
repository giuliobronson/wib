# CSRF com token cru no cookie, sem `csrf.spa()`

Requisições que alteram estado exigem token CSRF. O backend emite o cookie `XSRF-TOKEN` (`CookieCsrfTokenRepository.withHttpOnlyFalse()`), e a SPA devolve o valor no header `X-XSRF-TOKEN`, ou no campo `_csrf` do formulário de logout. O handler é o `CsrfTokenRequestAttributeHandler` simples, com `csrfRequestAttributeName = null`, para o cookie ser emitido em qualquer requisição.

O `csrf.spa()` do Spring Security foi evitado de propósito. Ele exige o token mascarado (XOR) no campo `_csrf`, mas a SPA só tem o valor cru do cookie. O mascaramento protege tokens renderizados no corpo da resposta (BREACH), e aqui o token só trafega no cookie. Não "corrija" isso para `csrf.spa()` sem mudar o formulário de logout.

## Considered Options

- **Só `SameSite=Lax`**: frágil contra subdomínios do mesmo site e contra GETs que alteram estado.
- **Fetch Metadata**: não cobre requisições do mesmo site.
