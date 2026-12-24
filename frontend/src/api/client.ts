export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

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
  method?: 'GET' | 'POST'
  body?: unknown
  headers?: Record<string, string>
}

export async function apiRequest(path: string, { method = 'GET', body, headers = {} }: RequestOptions = {}) {
  const requestHeaders = new Headers(headers)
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
    // Errors raised by Spring Security come with an empty body.
    const error = await response.json().catch(() => null)
    throw new ApiError(response.status, error?.message ?? `Request failed (${response.status})`)
  }
  return response
}
