import type { FormEvent } from 'react'
import { Button } from '../../components/Button'
import { PageHeader } from '../../components/PageHeader'
import { csrfToken } from '../../lib/api'
import type { User } from './authContext'

/** Cabeçalho da área logada: quem está logado e o botão "Sair". */
export function UserHeader({ user }: { user: User }) {
  // O token é lido no envio, não na renderização: o cookie XSRF-TOKEN pode ter sido renovado desde então.
  function fillCsrf(event: FormEvent<HTMLFormElement>) {
    const field = event.currentTarget.elements.namedItem('_csrf') as HTMLInputElement
    field.value = csrfToken() ?? ''
  }

  return (
    <PageHeader>
      <span className="truncate text-[13px] text-mut" title={user.email}>
        {user.name ?? user.email}
      </span>
      {/* POST por formulário, não fetch: o logout redireciona ao Auth0 (design D3). */}
      <form method="post" action="/api/auth/logout" onSubmit={fillCsrf} className="m-0">
        <input type="hidden" name="_csrf" />
        <Button type="submit" variant="link">
          Sair
        </Button>
      </form>
    </PageHeader>
  )
}
