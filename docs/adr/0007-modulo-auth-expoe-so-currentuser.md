# Módulo `auth` expõe só `CurrentUser`

A autenticação é o módulo Spring Modulith `auth`. A única API pública é `CurrentUser` (id interno, e-mail e nome do usuário da requisição). Configuração de segurança, cadastro, entidades e controllers ficam em `auth.internal`. Os outros módulos não conhecem Auth0, OIDC nem Spring Security, e o `ModularityTests` garante essa fronteira.

## Consequences

A tabela `event_publication` do Spring Modulith existe mesmo sem nenhum evento publicado: o starter JPA do Modulith registra a entidade, e com `ddl-auto=validate` a aplicação não subiria sem a tabela.
