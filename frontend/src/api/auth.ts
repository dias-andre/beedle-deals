import { apiRequest } from './client.ts'

export async function setupAdmin(password: string, apiKey: string) {
  const headers: Record<string, string> = apiKey ? { 'X-API-KEY': apiKey } : {}
  await apiRequest('/auth/setup', { method: 'POST', body: { password }, headers })
}

export async function login(password: string) {
  await apiRequest('/auth/login', { method: 'POST', body: { password } })
}

export async function logout() {
  await apiRequest('/auth/logout', { method: 'POST' })
}

export async function getCurrentUser() {
  await apiRequest('/auth/me')
}
