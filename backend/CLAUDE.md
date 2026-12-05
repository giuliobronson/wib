# Backend

## Estrutura de pacotes dos módulos

Cada módulo (pacote direto abaixo de `io.github.giuliobronson.wib`, verificado pelo Spring Modulith em `ModularityTests`) segue esta estrutura em camadas:

```
<modulo>/
├── <ApiPublica>.java          o que outros módulos podem usar (ex.: auth/CurrentUser)
└── internal/                  invisível para outros módulos
    ├── controllers/           entrada HTTP (@RestController)
    ├── services/              casos de uso; orquestram domain e repositories
    ├── repositories/          persistência (Spring Data)
    ├── domain/
    │   ├── entities/          entidades JPA e suas regras
    │   └── exceptions/        exceções de negócio
    └── infrastructure/
        └── <integracao>/      integração com um framework ou serviço externo
                               (ex.: security/ para Spring Security + Auth0),
                               incluindo a @Configuration dela
```

Regras:

- **Sempre use as subpastas**, mesmo com um único arquivo ou uma única integração (`domain/entities/`, `infrastructure/security/`). Crie só as camadas que o módulo precisa.
- **`domain` não depende de framework** além de JPA. Não depende de Spring Security, servlet ou HTTP. Erros de negócio são exceções próprias em `domain/exceptions/`. Quem traduz para o formato externo é a camada de fora. Por exemplo, `AmbiguousEmailException` vira `LoginError.LOGIN_FAILED` no `WibOidcUserService`.
- **As dependências vão de fora para dentro**: `controllers`/`infrastructure` → `services` → `repositories`/`domain`. `services` não conhece tipos de `infrastructure`. Ele devolve entidades, e a infraestrutura as converte (por exemplo, `User` → `AuthenticatedUser`).
- **Uma integração que cresce é dividida por assunto**, com a `@Configuration` na raiz da integração montando as subpastas. Por exemplo, `infrastructure/security/` tem `SecurityConfig` na raiz, `oidc/` (login, callback, falhas e logout com a Auth0) e `session/` (principal, usuário atual e expiração). As dependências entre subpastas vão num sentido só (`oidc → session`), e as subpastas nunca dependem da `@Configuration`. Valores que ela define, como rotas, são passados pelo construtor (ex.: `new Auth0LogoutSuccessHandler(clients, REGISTRATION_ID)`). Não crie classes só de constantes.
- **A configuração fica junto do que configura.** A `@Configuration` e as `@ConfigurationProperties` de uma integração ficam na pasta dela em `infrastructure/`, para que as classes que ela monta continuem package-private. Configuração geral da aplicação (ex.: `WebConfig`) fica no pacote raiz.
- **Visibilidade**: só é `public` o que outra camada usa. Em `infrastructure/`, o que só é usado dentro da própria pasta fica package-private (ex.: `LoginError`, `SessionCurrentUser`).
- **Nomes**: os pacotes de camada ficam no plural (`controllers`, `services`, `repositories`). Classes seguem o sufixo da camada (`*Controller`, `*Service`, `*Repository`).
- **Os testes espelham o pacote** da classe principal que testam. Testes de integração de um fluxo ficam no pacote da camada que o implementa (ex.: login em `infrastructure/security/`).
