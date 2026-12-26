import { apiGet, apiRequest } from './client.ts'

export interface CurrentUser {
  id: string
  username: string
}

export async function setupAdmin(username: string, password: string, apiKey: string) {
  const headers: Record<string, string> = apiKey ? { 'X-API-KEY': apiKey } : {}
  await apiRequest('/auth/setup', { method: 'POST', body: { username, password }, headers })
}

export async function login(username: string, password: string) {
  await apiRequest('/auth/login', { method: 'POST', body: { username, password } })
}

export async function logout() {
  await apiRequest('/auth/logout', { method: 'POST' })
}

export function getCurrentUser() {
  return apiGet<CurrentUser>('/auth/me')
}

export async function changePassword(currentPassword: string, newPassword: string) {
  await apiRequest('/auth/password', { method: 'PUT', body: { currentPassword, newPassword } })
}
