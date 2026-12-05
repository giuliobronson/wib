# Frontend

React + TypeScript + Vite, estilizado com Tailwind CSS v4.

## Estrutura de pastas

```
src/
├── main.tsx           ponto de entrada (referenciado pelo index.html)
├── index.css          único arquivo CSS: Tailwind, tema (cores, modo escuro) e estilos base
├── assets/            imagens e SVGs usados pelos componentes (ex.: logo.svg)
├── app/               montagem do app: App.tsx, providers, escolha da tela
├── components/        interface reutilizável sem regra de negócio (ex.: Button)
├── lib/               código compartilhado sem interface (ex.: api.ts)
└── features/
    └── <feature>/     uma funcionalidade (ex.: auth), espelhando os módulos do backend
        ├── index.ts   API pública da feature
        └── ...
```

Regras:

- **Organização por feature.** Cada funcionalidade tem sua pasta em `features/`, como os módulos do backend. Código usado por mais de uma feature vai para `components/` (se for interface) ou `lib/` (se não for).
- **A feature fica plana até crescer.** Quando um mesmo tipo de arquivo passar de 3 ou 4 dentro da feature, só esse tipo ganha subpasta (`components/`, `hooks/`...). É diferente do backend, onde as subpastas são obrigatórias: no Java elas também controlam visibilidade, aqui não.
- **Fronteira entre features por combinado.** De fora de uma feature, importe só do `index.ts` dela (`../features/auth`), nunca de arquivos internos (`../features/auth/LoginScreen`). Não há lint para isso: respeite ao escrever código. Dentro da feature, os arquivos importam uns dos outros diretamente (`./authContext`), nunca pelo próprio `index.ts`, para não criar import circular.
- **Imports relativos**, sem alias como `@/`.
- **Nomes de arquivo**: PascalCase para componentes (`LoginScreen.tsx`), camelCase para o resto (`authContext.ts`, `api.ts`).

## Estilos

**Siga o [guia visual](docs/guia-visual.md) em qualquer tela ou componente.** Ele define tom, tokens, tipografia, layout e componentes. Na dúvida, prefira o mais sóbrio.

Como o guia está implementado:

- **Tailwind direto no JSX.** Não crie arquivos CSS por componente. Estilo repetido vira componente em `components/` (ex.: `Button`, `LinkButton`, `PageHeader`, `Notice`), não classe CSS.
- **Só as cores do guia.** Os tokens ficam em `:root` no `index.css` e são as únicas cores do Tailwind: `bg`, `ink`, `mut`, `rule`, `soft`, `teal`, `red`, `fld`, `on` (ex.: `text-mut`, `bg-teal`, `border-rule`). A paleta padrão do Tailwind foi removida, então `text-red-500` não existe. O tema escuro vem do `light-dark()` dos tokens, então nenhum componente precisa de `dark:`. Hexadecimal solto só para as cores de classe de ativo.
- **Fontes:** `font-sans` (Inter) é o padrão. `font-serif` (Libre Caslon Text) só para títulos e números grandes. `h1`, `h2` e `h3` já vêm estilizados no `index.css`.
- **Container:** a classe `page` aplica a largura máxima e as margens laterais do guia.
- **`@theme inline`** (usado nas cores) não cria variáveis CSS. O que for lido com `var()` no CSS, como as fontes, precisa ficar num `@theme` normal.
- O reset do Tailwind usa `box-sizing: border-box`: `max-w-*` e `w-*` incluem o padding.

## Imagens e marca

| Onde | O quê |
|---|---|
| `public/` | Arquivos acessados por URL fixa, fora do React: hoje só o `favicon.svg`. O Vite serve esses arquivos sem alterar nada. |
| `src/assets/` | Imagens usadas pelos componentes. Elas são importadas, então um arquivo faltando quebra o build, e o nome ganha hash, o que evita cache antigo. |

- **SVGs que mudam com o tema** são importados como componente com `?react` (vite-plugin-svgr) e usam as cores dos tokens dentro do arquivo, com `style="fill: var(--ink)"`. Não use o atributo `fill="var(...)"`, porque nem todo navegador aceita `var()` em atributo. Exemplo: `import Logo from '../assets/logo.svg?react'`. Um arquivo só serve para claro e escuro.
- **Imagens que não mudam de cor** são importadas como URL (`import foto from '../assets/foto.png'`) e usadas em `<img src={foto}>`.
- **Marca:** o nome é **WiB**. O cabeçalho usa o `Logo` (`assets/logo.svg`, W e B em `--ink`, "i" em `--teal`) no lugar do texto da marca em Inter que o guia descreve. O `favicon.svg` traz o ícone teal no tema claro e o ícone branco no escuro, trocando por media query dentro do SVG. Por ficar em `public/`, ele usa hexadecimal e não os tokens.

## Verificação

`npm run lint` e `npm run build`. Não há testes automatizados no frontend ainda.
