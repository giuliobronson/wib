import { useEffect, useState, type ReactNode } from 'react'
import { api, onUnauthorized } from '../../lib/api'
import { AuthContext, type AuthState, type User } from './authContext'

/**
 * Descobre quem está logado chamando GET /api/me ao iniciar, e volta para
 * "anonymous" sempre que qualquer requisição receber 401 (design D10).
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>({ status: 'loading' })

  useEffect(() => onUnauthorized(() => setState({ status: 'anonymous' })), [])

  useEffect(() => {
    let active = true
    api('/api/me')
      .then(async (response) => {
        if (!active) return
        if (response.ok) {
          const user = (await response.json()) as User
          if (active) setState({ status: 'authenticated', user })
        } else {
          setState({ status: 'anonymous' })
        }
      })
      .catch(() => {
        // Backend fora do ar: sem sessão comprovada, mostra a tela de entrada.
        if (active) setState({ status: 'anonymous' })
      })
    return () => {
      active = false
    }
  }, [])

  return <AuthContext value={state}>{children}</AuthContext>
}
