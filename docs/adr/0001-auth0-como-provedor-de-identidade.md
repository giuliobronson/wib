# Auth0 como provedor de identidade

O wib não guarda nem valida senhas: a autenticação é delegada ao Auth0 (OIDC, aplicação do tipo Regular Web App, com client secret só no backend), com entrada por e-mail+senha e por Google. O Auth0 venceu pelo plano grátis, pela maturidade e pela documentação para Spring.

## Considered Options

- **Zitadel Cloud**: mais portável, mas com plano grátis menor.
- **Cognito**: não permite exportar os hashes de senha, o que prende os usuários ao provedor.
- **Firebase Auth**: o fluxo é pensado para um SDK no navegador, incompatível com o login conduzido pelo backend ([ADR-0002](./0002-login-conduzido-pelo-backend.md)).

## Consequences

O Auth0 também só exporta hashes de senha via suporte. Para limitar o acoplamento, o backend conhece apenas `issuer-uri`, client id e client secret, e o domínio usa um identificador interno próprio em vez do `sub` do Auth0 ([ADR-0004](./0004-usuario-interno-separado-da-identidade.md)). O tenant é configurado à mão, conforme o README.
