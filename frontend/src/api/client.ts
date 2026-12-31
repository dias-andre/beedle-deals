export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

export const SESSION_EXPIRED = 'session-expired'

function readCsrfToken() {
  const match = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]*)/)
  return match ? decodeURIComponent(match[1]) : null
}

// The backend issues the CSRF cookie on any request, so a cheap GET is enough to get one.
async function getCsrfToken() {
  if (!readCsrfToken()) {
    await fetch('/api/v1/auth/me', { credentials: 'include' })
  }
  return readCsrfToken()
}

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  body?: unknown
}

export async function apiRequest(path: string, { method = 'GET', body }: RequestOptions = {}) {
  const requestHeaders = new Headers()
  if (body !== undefined) {
    requestHeaders.set('Content-Type', 'application/json')
  }
  if (method !== 'GET') {
    const token = await getCsrfToken()
    if (token) requestHeaders.set('X-XSRF-TOKEN', token)
  }

  const response = await fetch(`/api/v1${path}`, {
    method,
    credentials: 'include',
    headers: requestHeaders,
    body: body === undefined ? undefined : JSON.stringify(body),
  })

  if (!response.ok) {
    // On these two, a 401 means wrong credentials.
    if (response.status === 401 && path !== '/auth/login' && path !== '/auth/setup') {
      window.dispatchEvent(new Event(SESSION_EXPIRED))
    }
    // Errors raised by Spring Security come with an empty body.
    const error = await response.json().catch(() => null)
    throw new ApiError(response.status, error?.message ?? `Request failed (${response.status})`)
  }
  return response
}

export async function apiGet<T>(path: string): Promise<T> {
  return (await apiRequest(path)).json()
}

/** A POST whose answer matters. */
export async function apiSend<T>(path: string, body: unknown): Promise<T> {
  return (await apiRequest(path, { method: 'POST', body })).json()
}

export function errorMessage(failure: unknown) {
  return failure instanceof ApiError ? failure.message : 'Could not reach the server. Check that the API is running.'
}
