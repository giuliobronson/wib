import { useState } from 'react'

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
    <main className="login">
      <h1>wib</h1>
      <p>Orçamento e carteira de investimentos.</p>
      {error && (
        <p className="login-error" role="alert">
          {error}
        </p>
      )}
      {/* Navegação de topo, não fetch: o login passa pelo domínio do Auth0 (design D3). */}
      <a className="button" href="/api/auth/login">
        Entrar
      </a>
    </main>
  )
}
