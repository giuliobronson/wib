// Wrapper de fetch para a API do wib (design D7 e D10).
// A sessão vai no cookie SESSION (HttpOnly), enviado pelo próprio navegador.
// Métodos que alteram estado levam o token CSRF lido do cookie XSRF-TOKEN.

const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS'])

export class ApiError extends Error {
  readonly status: number

  constructor(status: number, path: string) {
    super(`${path} respondeu ${status}`)
    this.name = 'ApiError'
    this.status = status
  }
}

type UnauthorizedListener = () => void

const unauthorizedListeners = new Set<UnauthorizedListener>()

/** Avisa quando qualquer requisição recebe 401 (sessão ausente ou expirada). Retorna a função que cancela o aviso. */
export function onUnauthorized(listener: UnauthorizedListener): () => void {
  unauthorizedListeners.add(listener)
  return () => {
    unauthorizedListeners.delete(listener)
  }
}

/** Token CSRF emitido pelo backend no cookie XSRF-TOKEN. */
export function csrfToken(): string | undefined {
  const cookie = document.cookie.split('; ').find((c) => c.startsWith('XSRF-TOKEN='))
  return cookie ? decodeURIComponent(cookie.slice('XSRF-TOKEN='.length)) : undefined
}

export async function api(path: string, init: RequestInit = {}): Promise<Response> {
  const method = (init.method ?? 'GET').toUpperCase()
  const headers = new Headers(init.headers)
  if (!SAFE_METHODS.has(method)) {
    const token = csrfToken()
    if (token) {
      headers.set('X-XSRF-TOKEN', token)
    }
  }

  const response = await fetch(path, { ...init, method, headers, credentials: 'same-origin' })
  if (response.status === 401) {
    unauthorizedListeners.forEach((listener) => listener())
  }
  return response
}

/** Como {@link api}, mas exige resposta 2xx e devolve o corpo JSON. */
export async function apiJson<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await api(path, init)
  if (!response.ok) {
    throw new ApiError(response.status, path)
  }
  return (await response.json()) as T
}
