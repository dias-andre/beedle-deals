import { apiGet } from './client.ts'

export interface SystemStatus {
  discord: { configured: boolean; connected: boolean; name: string | null; servers: number }
  ai: { configured: boolean; model: string }
  mode: 'prod' | 'dev'
}

export function getStatus() {
  return apiGet<SystemStatus>('/status')
}

export function describeBot({ discord }: SystemStatus) {
  if (!discord.configured) return 'Discord is not configured. Set DISCORD_TOKEN and restart the app to send deals.'
  if (!discord.connected) return 'The bot is not connected to Discord right now. Deals may fail until it reconnects.'
  return `${discord.name} is online in ${discord.servers} ${discord.servers === 1 ? 'server' : 'servers'}.`
}
