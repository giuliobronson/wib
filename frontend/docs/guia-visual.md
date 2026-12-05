# Guia visual — Carteira Cerrado

Referência obrigatória para qualquer tela do front. Antes de criar ou alterar um componente, siga este arquivo. Na dúvida, prefira o mais sóbrio.

## Tom

Ferramenta de dinheiro: calma e exata, como um boletim de banco central. Pouca decoração, muita informação legível. Fundo branco, tinta quase preta, um único azul-petróleo conduzindo a interface, e uma cor fixa por classe de ativo. Hierarquia vem de tipografia, réguas finas e espaço, não de sombras, gradientes ou cartões coloridos.

**Não usar:** sombras (box-shadow), gradientes, cantos muito arredondados (máx. 4px; toast 6px), ícones decorativos, emojis, fundos coloridos em seções, negrito em parágrafos inteiros, animações além de transições curtas.

## Tokens (copiar como estão)

```css
:root {
  color-scheme: light dark;
  --bg:   light-dark(#ffffff, #0d1416);  /* fundo */
  --ink:  light-dark(#14161a, #e6eceb);  /* texto principal, réguas fortes */
  --mut:  light-dark(#5b6266, #9aa6a6);  /* texto secundário, rótulos */
  --rule: light-dark(#d9dddf, #26343a);  /* réguas e bordas finas */
  --soft: light-dark(#eef3f3, #152328);  /* trilhos, linhas de grupo */
  --teal: light-dark(#0b5d63, #4fb3ad);  /* cor de ação/destaque — a única cor da UI */
  --red:  light-dark(#b42318, #f0806f);  /* erro, excesso, valores negativos, excluir */
  --fld:  light-dark(#ffffff, #0f1a1d);  /* fundo de campo */
  --on:   light-dark(#ffffff, #0d1416);  /* texto sobre --teal / --red */
}
:root[data-theme=light] { color-scheme: light; }
:root[data-theme=dark]  { color-scheme: dark; }
```

Se o projeto usa Tailwind, registre esses tokens no tema (`colors: { bg: 'var(--bg)', ink: 'var(--ink)', ... }`) e use só eles. Nenhuma cor hexadecimal solta nos componentes, exceto as cores de classe abaixo.

### Cores por classe de ativo (fixas, nunca reutilizar para outra coisa)

| Classe | Cor |
|---|---|
| Ações Nacionais | `#0b5d63` |
| Ações Internacionais | `#2f6fd6` |
| Fundos Imobiliários | `#d9731a` |
| REITs | `#b5487a` |
| Criptomoedas | `#d4a514` |
| Renda Fixa | `#4f8a35` |
| Renda Fixa Internacional | `#6b6fa8` |

Sempre que uma classe aparece (barra, rosca, linha de tabela, legenda), ela leva um ponto (`.dot`, 11px, círculo) ou preenchimento na sua cor. Para ativos dentro de uma classe (fatias de rosca), usar a sequência: `#0b5d63 #2f6fd6 #d9731a #b5487a #d4a514 #4f8a35 #6b6fa8 #8a5a2b #2a9d8f #c2410c`.

## Tipografia

```html
<link href="https://fonts.googleapis.com/css2?family=Libre+Caslon+Text:wght@400;700&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
```

- **Libre Caslon Text (400)** — só para títulos e números grandes: `h1`, `h2`, valores de destaque (patrimônio, nota, total), campo do aporte, centro das roscas.
- **Inter** — todo o resto: corpo 16px/1.55, rótulos 13px em `--mut`, tabelas 14px, botões 600 15px.
- Números sempre com `font-variant-numeric: tabular-nums` e `white-space: nowrap`.

| Elemento | Estilo |
|---|---|
| h1 | Caslon 400, `clamp(30px, 4.2vw, 46px)`/1.08, `letter-spacing: -.02em`, `max-width: 24ch`, `text-wrap: balance` |
| h2 | Caslon 400, 26px/1.15 |
| h3 | Inter 600, 16px |
| Número de destaque | Caslon 400, `clamp(24px, 2.6vw, 30px)` com rótulo Inter 13px `--mut` em cima |
| Número gigante (nota) | Caslon 400, 72px/1 |
| Rótulo / nota de rodapé | Inter 13–14px, `--mut` |

O **h1 é a conclusão da tela**, não o nome dela. Ex.: "R$ 5.000 vão para DIVO11, ITUB3 e EGIE3", não "Aporte". Atualize-o com os dados.

## Layout

- Container: `max-width: 1240px; margin: 0 auto; padding: 0 max(4vw, 16px)`.
- Cabeçalho: faixa de 6px `--teal` no topo da página (`border-top`), marca em Inter 600 `--teal` à esquerda, status em 13px `--mut` à direita.
- Primeira dobra no desktop: grid 2/3 + 1/3. Coluna lateral separada por régua vertical de 1px `--rule` (não cartão).
- Seções separadas por réguas de 1px `--rule` e espaço (26px em cima, 48px embaixo), nunca por fundos diferentes.
- `*{box-sizing:border-box; min-width:0}`, `body{overflow-x:clip}`.
- Breakpoints: ≤800px tudo vira 1 coluna (régua lateral vira régua superior; elementos sticky viram estáticos); ≤600px linhas de grid empilham o controle/barra na segunda linha, tabelas a 13px com padding 6px 5px.

## Componentes

**Navegação por abas** — links Inter 600 `--mut`, padding 12px 14px, borda inferior 3px transparente; ativa: texto `--ink` e borda `--teal`. Barra com régua inferior `--rule`, `position: sticky; top: 0` com fundo `--bg`.

**Botões** — altura mínima 44px, padding 0 16px, raio 4px.
- Primário: fundo e borda `--teal`, texto `--on`.
- Secundário (`.sec`): fundo transparente, borda e texto `--teal`.
- Link (`.lnk`): sem borda/fundo, texto `--teal`, peso 500; destrutivo em `--red`.
- Hover: `filter: brightness(1.08)`. Foco: `outline: 2px solid var(--teal); outline-offset: 1px`.

**Campos** — Inter 16px, fundo `--fld`, borda 1px `--rule`, raio 4px, padding 9px 10px, altura mín. 44px. Rótulo acima em 13px `--mut`. Campo principal da tela (ex.: valor do aporte) em Caslon 28px com borda 2px `--teal`.

**Controle Sim/Não (segmentado)** — caixa com borda `--rule`, botões sem raio interno; selecionado "Sim" em `--teal`, "Não" em `--red`, texto `--on`.

**Barras de classe** — grid `11.5em | 1fr | 8.5em`. Trilho 22px em `--soft`, raio 3px. Preenchimento sólido na cor da classe = hoje; mesma cor com `opacity: .38` = depois do aporte; meta = traço vertical 3px `--ink` que ultrapassa o trilho 5px em cima e embaixo. Valor à direita "x% / meta%", em `--red` quando passa da meta. Legenda acima em 13px `--mut` com amostras 14×10px.

**Figuras laterais** — bloco com régua inferior: rótulo 13px `--mut` + número Caslon.

**Tabelas** — largura total, colapsadas, 14px. Cabeçalho 13px 600 `--mut`, régua inferior 1px `--ink`. Células com régua 1px `--rule`, padding 8px. Números alinhados à direita, primeira coluna à esquerda. Linha de grupo: 600 com fundo `--soft`. Positivo em `--teal` 600; negativo em `--red`. Envolver em `overflow-x: auto`.

**Cartões** (só para resumo por classe) — borda 1px `--rule` + borda superior 4px na cor da classe, padding 14px, sem sombra.

**Painel fixo** (ex.: nota) — borda 1px `--rule`, topo 4px `--teal`, padding 16px, `position: sticky; top: 64px` no desktop.

**Roscas** — SVG 200×200, raio 78, traço 34, começando em −90°, centro com valor em Caslon 26 e legenda 13px `--mut`. Sem rótulos nas fatias; legenda em lista com ponto + nome + % à direita.

**Aviso** — `border-left: 3px solid var(--red)`, padding 8px 12px, fundo `color-mix(in srgb, var(--red) 8%, transparent)`, 14px.

**Toast** — fixo embaixo ao centro, fundo `--ink`, texto `--bg`, raio 6px, com ação "Desfazer". Toda ação destrutiva usa toast com desfazer em vez de diálogo de confirmação.

## Formatação

- Moeda: `toLocaleString("pt-BR", {style: "currency", currency: "BRL"})`.
- Percentual: 1 casa decimal, vírgula (`25,0%`).
- Entrada numérica aceita "1.234,56", "R$" e "%".
- Textos de interface curtos, em português, no imperativo ou como afirmação direta. Explicações do cálculo em nota 14px `--mut` no fim da seção.

## Acessibilidade e movimento

- Alvos de toque ≥ 44px (links de tabela ≥ 36px).
- Todo campo com rótulo; gráficos SVG com `role="img"` e `aria-label`; botões de alternância com `aria-pressed`.
- Transições só em barras (`.35s ease`) e só dentro de `@media (prefers-reduced-motion: no-preference)`.
- Tema claro/escuro automático via `light-dark()`; nunca fixar cor fora dos tokens.
