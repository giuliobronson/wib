# Vínculo de contas no wib por e-mail verificado

No Auth0, cada forma de entrada (e-mail+senha e Google) é um usuário separado. O próprio wib junta, num único usuário, as identidades com o mesmo e-mail verificado. Identidade com e-mail não verificado nunca entra nem é vinculada. Quando o vínculo não pode ser concluído, inclusive quando há mais de um usuário com aquele e-mail, o login é recusado e a transação é desfeita inteira, sem gravar usuário parcial.

## Considered Options

- **Vincular no Auth0**, com uma Action post-login e `api.authentication.setPrimaryUser`: descartado. Em auth0.com/pricing (consultado em 2026-11-29), o plano Free lista "Account Linking: Not available".
- **Manter contas separadas por forma de entrada**: confunde o usuário, que veria dados diferentes conforme o botão em que clicasse.

## Consequences

- O vínculo confia no `email_verified` do provedor. Um provedor que marque e-mails como verificados sem checar permitiria tomar a conta de outra pessoa. Por isso, toda nova forma de entrada precisa ser avaliada antes de ser ativada.
- Não há lock entre a busca por e-mail e a gravação. Dois primeiros logins simultâneos com o mesmo e-mail, por formas de entrada diferentes, criam dois usuários, que precisam ser juntados à mão no banco. Se isso virar problema, um `pg_advisory_xact_lock(hashtext(lower(email)))` antes da busca elimina a corrida.
