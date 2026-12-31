import type { BotPlatform } from './bots.ts'
import { apiGet, apiRequest } from './client.ts'

export interface Channel {
  id: string
  externalId: string
  name: string
  botId: string
  botName: string
  platform: BotPlatform
  registeredAt: string
}

export function listChannels() {
  return apiGet<Channel[]>('/groups')
}

export async function deleteChannel(id: string) {
  await apiRequest(`/groups/${id}`, { method: 'DELETE' })
}
