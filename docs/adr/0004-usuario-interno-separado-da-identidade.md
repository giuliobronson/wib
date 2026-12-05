# Usuário interno separado da identidade do provedor

O wib cadastra o usuário no primeiro login, com um identificador interno (`users.id`, UUID) independente do `sub` do Auth0. Cada forma de entrada é uma identidade separada (`identities`, com `auth0_sub` único), e um usuário pode ter várias. Tabelas de domínio referenciam sempre `users.id`, nunca `auth0_sub`. Isso permite juntar formas de entrada num único usuário ([ADR-0005](./0005-vinculo-de-contas-por-email-verificado.md)) e trocar de provedor sem migrar os dados de domínio.

## Consequences

`users.email` não é único: o e-mail pode mudar no provedor e é atualizado a cada login. A busca por e-mail não diferencia maiúsculas de minúsculas.
