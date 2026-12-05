import { useState } from 'react'
import { LinkButton } from '../../components/Button'
import { Notice } from '../../components/Notice'
import { PageHeader } from '../../components/PageHeader'

// Códigos que o backend envia em /?error=<code> quando o login falha (LoginError no backend).
const ERROR_MESSAGES: Record<string, string> = {
  'login-failed': 'Não foi possível entrar. Tente novamente.',
  'email-not-verified':
    'Seu e-mail ainda não foi verificado. Abra o link de confirmação que enviamos e entre de novo.',
}

/** Lê o erro de login da URL uma única vez e o tira da barra de endereço. */
function takeLoginError(): string | null {
  const url = new URL(window.location.href)
  const code = url.searchParams.get('error')
  if (code === null) return null
  url.searchParams.delete('error')
  window.history.replaceState(null, '', url)
  return ERROR_MESSAGES[code] ?? ERROR_MESSAGES['login-failed']
}

export function LoginScreen() {
  const [error] = useState(takeLoginError)

  return (
    <>
      <PageHeader />
      <main className="page flex flex-col items-start gap-6 pt-[26px] pb-12">
        <h1>Entre para acompanhar seu orçamento e sua carteira.</h1>
        {error && <Notice>{error}</Notice>}
        {/* Navegação de topo, não fetch: o login passa pelo domínio do Auth0 (design D3). */}
        <LinkButton href="/api/auth/login">Entrar</LinkButton>
      </main>
    </>
  )
}
