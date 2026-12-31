import { apiGet, apiRequest } from './client.ts'

export type BotPlatform = 'DISCORD' | 'TELEGRAM'

export const platformNames: Record<BotPlatform, string> = { DISCORD: 'Discord', TELEGRAM: 'Telegram (experimental)' }

export interface Bot {
  id: string
  platform: BotPlatform
  name: string
  lastFour: string | null
  createdAt: string
  connected: boolean
  // The name of the bot in its platform, known after the login.
  username: string | null
  servers: number
  problem: string | null
}

export function listBots() {
  return apiGet<Bot[]>('/bots')
}

/** The token is checked with the platform before the bot is saved. */
export async function addBot(bot: { platform: BotPlatform; name: string; token: string }) {
  await apiRequest('/bots', { method: 'POST', body: bot })
}

/** Without any value, it only tests the connection. */
export async function updateBot(id: string, values: { name?: string; token?: string }) {
  await apiRequest(`/bots/${id}`, { method: 'PUT', body: values })
}

export async function removeBot(id: string) {
  await apiRequest(`/bots/${id}`, { method: 'DELETE' })
}
