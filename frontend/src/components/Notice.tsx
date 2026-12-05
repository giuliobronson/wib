import type { ReactNode } from 'react'

/** Aviso do guia visual: régua vermelha à esquerda e fundo levemente avermelhado. */
export function Notice({ children }: { children: ReactNode }) {
  return (
    <p
      role="alert"
      className="border-l-3 border-red bg-[color-mix(in_srgb,var(--red)_8%,transparent)] px-3 py-2 text-[14px]"
    >
      {children}
    </p>
  )
}
