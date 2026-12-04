import type { FormEvent } from 'react'
import { csrfToken } from '../api'
import type { User } from './auth-context'

/** Cabeçalho da área logada: quem está logado e o botão "Sair". */
export function UserHeader({ user }: { user: User }) {
  // O token é lido no envio, não na renderização: o cookie XSRF-TOKEN pode ter sido renovado desde então.
  function fillCsrf(event: FormEvent<HTMLFormElement>) {
    const field = event.currentTarget.elements.namedItem('_csrf') as HTMLInputElement
    field.value = csrfToken() ?? ''
  }

  return (
    <header className="user-header">
      <span className="brand">wib</span>
      <span className="user-name" title={user.email}>
        {user.name ?? user.email}
      </span>
      {/* POST por formulário, não fetch: o logout redireciona ao Auth0 (design D3). */}
      <form method="post" action="/api/auth/logout" onSubmit={fillCsrf}>
        <input type="hidden" name="_csrf" />
        <button type="submit" className="button secondary">
          Sair
        </button>
      </form>
    </header>
  )
}
