# autenticacao Specification

## Purpose

Define como uma pessoa se identifica no wib: entrada por provedor de identidade externo, exigência de e-mail verificado, conta única por pessoa, ciclo de vida da sessão e acesso ao usuário atual pelas demais partes do sistema.

## Requirements

### Requirement: Entrada via provedor de identidade
O sistema MUST delegar a autenticação ao provedor de identidade externo, oferecendo entrada por e-mail+senha e por conta Google. O wib MUST NOT receber, armazenar nem validar senhas.

#### Scenario: Iniciar login
- **WHEN** um visitante não autenticado aciona "Entrar"
- **THEN** o navegador é redirecionado à página de login do provedor, que oferece e-mail+senha e Google

#### Scenario: Login concluído
- **WHEN** a pessoa conclui o login no provedor com e-mail verificado
- **THEN** o navegador retorna ao wib com uma sessão autenticada e é levado à página inicial da aplicação

#### Scenario: Login cancelado ou recusado pelo provedor
- **WHEN** o provedor retorna um erro ou a pessoa cancela o login
- **THEN** nenhuma sessão autenticada é criada e a tela de entrada exibe uma mensagem de falha no login

### Requirement: E-mail verificado obrigatório
O sistema MUST recusar acesso a identidades cujo e-mail não esteja verificado no provedor, sem criar usuário nem sessão autenticada.

#### Scenario: E-mail não verificado
- **WHEN** a pessoa conclui o login no provedor com um e-mail ainda não verificado
- **THEN** nenhuma sessão autenticada é criada, nenhum usuário é cadastrado no wib e a tela de entrada informa que é preciso verificar o e-mail antes de entrar

#### Scenario: E-mail verificado depois
- **WHEN** a mesma pessoa verifica o e-mail e entra novamente
- **THEN** o login é concluído normalmente

### Requirement: Cadastro no primeiro acesso
O sistema MUST cadastrar automaticamente o usuário no primeiro login bem-sucedido, atribuindo um identificador interno próprio do wib, independente do identificador do provedor.

#### Scenario: Primeiro login
- **WHEN** uma identidade verificada que o wib nunca viu conclui o login
- **THEN** um novo usuário é cadastrado com identificador interno, e-mail e nome vindos do provedor

#### Scenario: Login recorrente
- **WHEN** uma identidade já cadastrada conclui o login
- **THEN** nenhum novo usuário é criado, o identificador interno permanece o mesmo e e-mail e nome são atualizados com os valores atuais do provedor

### Requirement: Conta única por pessoa
O sistema MUST tratar como o mesmo usuário as formas de entrada (e-mail+senha e Google) que compartilham o mesmo e-mail verificado. Identidades com e-mail não verificado MUST NOT ser vinculadas.

#### Scenario: Segunda forma de entrada com o mesmo e-mail
- **WHEN** um usuário já cadastrado que entrou por Google entra pela primeira vez por e-mail+senha com o mesmo e-mail, já verificado
- **THEN** a sessão pertence ao usuário já existente e nenhum novo usuário é criado

#### Scenario: Ordem inversa
- **WHEN** um usuário já cadastrado que entrou por e-mail+senha entra pela primeira vez com Google usando o mesmo e-mail
- **THEN** a sessão pertence ao usuário já existente e nenhum novo usuário é criado

#### Scenario: Mesmo e-mail sem verificação
- **WHEN** alguém cria uma conta por e-mail+senha com o e-mail de um usuário existente, sem verificá-lo
- **THEN** essa conta não é vinculada ao usuário existente e não obtém acesso ao wib

#### Scenario: Falha ao vincular
- **WHEN** o login deveria vincular a forma de entrada a um usuário existente, mas o vínculo não pode ser concluído
- **THEN** o login é recusado, nenhum novo usuário é cadastrado e a tela de entrada exibe a mensagem de falha no login, permitindo tentar novamente

### Requirement: Sessão por cookie opaco
O sistema MUST manter a sessão no servidor e entregar ao navegador apenas um identificador opaco em cookie `HttpOnly`, `Secure` e `SameSite=Lax`. Nenhum token do provedor MUST chegar ao navegador.

#### Scenario: Cookie após login
- **WHEN** o login é concluído
- **THEN** o navegador recebe um cookie de sessão `HttpOnly`, `Secure` e `SameSite=Lax`, e nenhuma resposta contém tokens do provedor

#### Scenario: Identificador renovado no login
- **WHEN** um navegador que já tinha um cookie de sessão conclui o login
- **THEN** o identificador de sessão após o login é diferente do anterior

### Requirement: Expiração da sessão
O sistema MUST encerrar a sessão após um período de inatividade e após um tempo máximo de vida, o que ocorrer primeiro.

#### Scenario: Inatividade
- **WHEN** uma sessão fica sem requisições por mais que o tempo de inatividade configurado
- **THEN** a próxima requisição a `/api/**` protegida recebe `401`

#### Scenario: Tempo máximo de vida
- **WHEN** uma sessão em uso contínuo ultrapassa o tempo máximo de vida configurado
- **THEN** a próxima requisição a `/api/**` protegida recebe `401`

### Requirement: Logout
O sistema MUST encerrar imediatamente a sessão no wib ao fazer logout e redirecionar o navegador para encerrar também a sessão no provedor, retornando depois ao wib.

#### Scenario: Sair
- **WHEN** o usuário autenticado aciona "Sair"
- **THEN** a sessão é invalidada no servidor, o navegador passa pelo logout do provedor e retorna à tela de entrada do wib

#### Scenario: Cookie antigo após logout
- **WHEN** uma requisição a `/api/**` protegida é feita com o cookie de uma sessão encerrada por logout
- **THEN** a resposta é `401`

### Requirement: API protegida
O sistema MUST exigir sessão autenticada em todas as rotas `/api/**`, exceto as necessárias para iniciar e concluir o login, respondendo `401` sem redirecionamento quando não houver sessão.

#### Scenario: Requisição sem sessão
- **WHEN** uma requisição a `/api/me` é feita sem sessão válida
- **THEN** a resposta é `401` com corpo vazio ou JSON, sem redirecionamento para a página de login

### Requirement: Proteção contra CSRF
O sistema MUST rejeitar requisições autenticadas que alterem estado (métodos diferentes de GET, HEAD, OPTIONS) sem um token CSRF válido.

#### Scenario: Sem token CSRF
- **WHEN** uma requisição POST autenticada a `/api/**` é feita sem o token CSRF
- **THEN** a resposta é `403` e nenhuma alteração é feita

#### Scenario: Com token CSRF
- **WHEN** o frontend faz uma requisição POST autenticada enviando o token CSRF fornecido pelo wib
- **THEN** a requisição é processada normalmente

### Requirement: Consulta do usuário atual
O sistema MUST expor `GET /api/me`, que retorna o identificador interno, o e-mail e o nome do usuário da sessão.

#### Scenario: Usuário autenticado
- **WHEN** um usuário autenticado chama `GET /api/me`
- **THEN** a resposta é `200` com `id` (identificador interno), `email` e `name`, sem expor o identificador do provedor

### Requirement: Experiência no frontend
O frontend MUST exibir a tela de entrada quando não houver sessão, exibir o usuário logado com opção de sair quando houver, e voltar à tela de entrada quando uma requisição receber `401`.

#### Scenario: Visitante sem sessão
- **WHEN** alguém sem sessão abre o wib
- **THEN** vê a tela de entrada com o botão "Entrar"

#### Scenario: Usuário logado
- **WHEN** um usuário autenticado abre o wib
- **THEN** vê seu nome ou e-mail e o botão "Sair"

#### Scenario: Sessão expira durante o uso
- **WHEN** uma requisição do frontend recebe `401`
- **THEN** o frontend exibe a tela de entrada
