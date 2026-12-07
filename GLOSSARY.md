# wib

Aplicativo de orçamento e gestão de carteira de investimentos.

## Language

### Identidade

**Usuário**:
Uma pessoa cadastrada no wib, com identificador interno próprio. Todos os dados de domínio pertencem a um usuário.
_Avoid_: conta, cliente

**Identidade**:
Uma forma de entrada de um usuário no provedor (por exemplo, o login pelo Google), identificada pelo `sub` do provedor. Um usuário pode ter várias.
_Avoid_: conta, login

**Forma de entrada**:
O meio pelo qual a pessoa se autentica: e-mail+senha ou Google.
_Avoid_: conexão, provedor social

**Vínculo**:
Associação de uma identidade nova a um usuário existente que tem o mesmo e-mail verificado.
_Avoid_: merge, account linking

### Carteira

**Instituição**:
Uma corretora ou banco onde o usuário tem investimentos.
_Avoid_: conector, corretora (como termo genérico)

**Conexão**:
A ligação autorizada entre um usuário e uma instituição, por meio da qual o wib lê os investimentos que ele tem lá. Um usuário pode ter várias. Pode precisar ser reconectada quando a instituição deixa de aceitar o acesso.
_Avoid_: item, integração

**Sincronização**:
A leitura dos investimentos de uma conexão, que passam a ser exatamente o que a instituição informou: o que sumiu ou foi totalmente resgatado deixa de existir no wib.
_Avoid_: importação, atualização (como substantivo)

**Investimento**:
O que o usuário tem de um instrumento em uma conexão (quantidade, saldo, moeda, data de referência), como a instituição informou.
_Avoid_: posição, aplicação

**Posição**:
Quanto o usuário tem de um ativo. Para um ativo que vem das conexões, é a soma dos investimentos do mesmo instrumento em todas elas, reconhecido pelo ticker; um investimento sem ticker é uma posição por si só. Para um ativo fora das conexões, é a quantidade que o usuário informa à mão, que é substituída pela das conexões quando o ticker passa a aparecer nelas.
_Avoid_: percentual, alocação

**Saldo**:
O valor bruto de um investimento ou posição, antes de impostos e taxas. É o valor usado por padrão.
_Avoid_: valor, patrimônio

**Saldo líquido**:
O valor de um investimento ou posição depois de impostos e taxas, como o usuário receberia ao resgatar. Apenas exibido, quando o usuário pede.
