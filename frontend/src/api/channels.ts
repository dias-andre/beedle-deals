import { apiGet, apiRequest } from './client.ts'

export interface Channel {
  externalId: string
  name: string
  registeredAt: string
}

export function listChannels() {
  return apiGet<Channel[]>('/groups')
}

export async function deleteChannel(externalId: string) {
  await apiRequest(`/groups/${encodeURIComponent(externalId)}`, { method: 'DELETE' })
}
