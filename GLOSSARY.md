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
