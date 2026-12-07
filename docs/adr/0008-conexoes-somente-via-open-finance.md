# Conexões somente via Open Finance

O wib conecta instituições pela Pluggy usando apenas conectores Open Finance. O usuário autoriza no app da instituição, sem que o wib ou a Pluggy guardem a senha dele. Cada usuário pode ter no máximo uma conexão por conector: ao abrir o widget, o wib esconde os conectores com que o usuário já tem uma conexão. Como o consentimento do Open Finance vale para o CPF naquela instituição, uma segunda conexão com o mesmo conector seria a mesma autorização repetida, e as posições apareceriam em dobro.

## Considered Options

- **Conectores diretos (login e senha)**: funcionam sem o recurso premium da Pluggy e cobrem instituições sem Open Finance, como Modal Mais e Necton (investimentos). Foram descartados porque a Pluggy guardaria a senha do usuário e a conexão cairia a cada troca de senha ou pedido de MFA.
- **Diretos e Open Finance juntos**: cobrem mais instituições, mas a mesma conta pode chegar pelos dois conectores. A Pluggy não liga um investimento a uma conta, então só daria para detectar a duplicata depois de conectar, comparando números de conta, e apagando a conexão recém-criada.

## Consequences

- O Open Finance é recurso premium da Pluggy e precisa estar habilitado no plano.
- Instituições sem conector Open Finance (assim como as estrangeiras, como a Nomad) não são conectadas: o usuário informa à mão a quantidade de cada ativo que tem lá (#1).
- Conectores diferentes da mesma instituição (como "BTGPactual" e "BTGPactual Investimentos") podem coexistir, porque cobrem produtos diferentes.
- Consentimentos têm prazo e podem ser revogados no app da instituição. Os dois casos aparecem como conexão que precisa ser reconectada.
