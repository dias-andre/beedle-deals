import { apiGet, apiRequest } from './client.ts'

export interface User {
  id: string
  username: string
  createdAt: string
}

export function listUsers() {
  return apiGet<User[]>('/users')
}

export async function createUser(username: string, password: string) {
  await apiRequest('/users', { method: 'POST', body: { username, password } })
}

export async function deleteUser(id: string) {
  await apiRequest(`/users/${id}`, { method: 'DELETE' })
}
