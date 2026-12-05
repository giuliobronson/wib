import type { ReactNode } from 'react'
import Logo from '../assets/logo.svg?react'

/** Cabeçalho das telas: logo à esquerda e, à direita, o status ou as ações recebidas em `children`. */
export function PageHeader({ children }: { children?: ReactNode }) {
  return (
    <header className="border-b border-rule">
      <div className="page flex min-h-16 items-center gap-4">
        <Logo className="h-[22px] w-auto" />
        <div className="ml-auto flex items-center gap-2">{children}</div>
      </div>
    </header>
  )
}
