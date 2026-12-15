// Consumer of C-002 (docs/agents/CONTRACTS.md): the app's HTTP API. Session in a cookie,
// CSRF token from the XSRF-TOKEN cookie sent back as X-XSRF-TOKEN (D-005).

export type Role = 'ABONAT' | 'ADMIN'
export type Account = { email: string; role: Role }

export type LoginResult =
  | { kind: 'ok'; account: Account }
  | { kind: 'invalid' }
  | { kind: 'limited'; retryAfterSeconds: number }
  | { kind: 'failed' }

function csrfCookie(): string | undefined {
  return document.cookie
    .split('; ')
    .find((c) => c.startsWith('XSRF-TOKEN='))
    ?.slice('XSRF-TOKEN='.length)
}

async function csrfToken(): Promise<string> {
  let token = csrfCookie()
  if (!token) {
    await fetch('/api/auth/csrf', { credentials: 'same-origin' })
    token = csrfCookie()
  }
  if (!token) throw new Error('No XSRF-TOKEN cookie after GET /api/auth/csrf')
  return decodeURIComponent(token)
}

async function post(path: string, body?: unknown): Promise<Response> {
  const headers: Record<string, string> = { 'X-XSRF-TOKEN': await csrfToken() }
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  return fetch(path, {
    method: 'POST',
    credentials: 'same-origin',
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

/** The logged-in account, or null for a vizitator (401). Throws on any other answer. */
export async function me(): Promise<Account | null> {
  const response = await fetch('/api/me', { credentials: 'same-origin' })
  if (response.status === 401) return null
  if (!response.ok) throw new Error(`GET /api/me: ${response.status}`)
  return (await response.json()) as Account
}

export async function login(email: string, password: string): Promise<LoginResult> {
  let response: Response
  try {
    response = await post('/api/auth/login', { email, password })
  } catch {
    return { kind: 'failed' }
  }
  if (response.ok) return { kind: 'ok', account: (await response.json()) as Account }
  if (response.status === 401) return { kind: 'invalid' }
  if (response.status === 429) {
    const body = (await response.json()) as { retryAfterSeconds: number }
    return { kind: 'limited', retryAfterSeconds: body.retryAfterSeconds }
  }
  return { kind: 'failed' }
}

export async function logout(): Promise<boolean> {
  try {
    return (await post('/api/auth/logout')).ok
  } catch {
    return false
  }
}
