import { apiGet } from './client.ts'

export interface SystemStatus {
  bots: { total: number; connected: number }
  ai: { configured: boolean; model: string }
  mode: 'prod' | 'dev'
}

export function getStatus() {
  return apiGet<SystemStatus>('/status')
}

export function describeBots({ bots }: SystemStatus) {
  if (bots.total === 0) return 'No bot yet, so deals cannot be sent.'
  if (bots.connected === 0) return 'No bot is connected right now. Deals will fail until one reconnects.'
  return `${bots.connected} of ${bots.total} ${bots.total === 1 ? 'bot' : 'bots'} online.`
}
