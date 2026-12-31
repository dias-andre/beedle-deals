import { apiGet, apiRequest } from './client.ts'

export interface ApiKey {
  id: string
  name: string
  prefix: string
  createdAt: string
  lastUsedAt: string | null
  revokedAt: string | null
}

export interface CreatedApiKey {
  apiKey: ApiKey
  // Only available now: the server keeps just its hash.
  key: string
}

export function listApiKeys() {
  return apiGet<ApiKey[]>('/api-keys')
}

export async function createApiKey(name: string): Promise<CreatedApiKey> {
  return (await apiRequest('/api-keys', { method: 'POST', body: { name } })).json()
}

export async function revokeApiKey(id: string) {
  await apiRequest(`/api-keys/${id}`, { method: 'DELETE' })
}
