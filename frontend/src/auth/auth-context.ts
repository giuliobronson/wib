import { createContext, useContext } from 'react'

/** Resposta de GET /api/me. */
export interface User {
  id: string
  email: string
  name: string | null
}

export type AuthState =
  | { status: 'loading' }
  | { status: 'anonymous' }
  | { status: 'authenticated'; user: User }

export const AuthContext = createContext<AuthState | null>(null)

export function useAuth(): AuthState {
  const state = useContext(AuthContext)
  if (state === null) {
    throw new Error('useAuth precisa estar dentro de <AuthProvider>')
  }
  return state
}
