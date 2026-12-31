import { apiGet, apiRequest } from './client.ts'

export type Provider = 'DISCORD' | 'ANTHROPIC' | 'GROQ'

export interface Integration {
  provider: Provider
  // ENVIRONMENT: set by the variables of the server, not in the panel.
  source: 'PANEL' | 'ENVIRONMENT' | 'NONE'
  lastFour: string | null
  model: string | null
  problem: string | null
  // False for an AI that is not the one writing the posts.
  active: boolean
  // The token saved in the database. Null when the panel saved none.
  stored: { lastFour: string; updatedAt: string } | null
}

export const groups = ['AI', 'Bots'] as const
export type Group = (typeof groups)[number]

export const providers: Record<Provider, { name: string; group: Group; consequence: string }> = {
  DISCORD: {
    name: 'Discord',
    group: 'Bots',
    consequence: 'The bot goes offline and deals cannot be sent until you save another token.',
  },
  ANTHROPIC: { name: 'Claude AI', group: 'AI', consequence: 'Deals cannot be sent until you save another key.' },
  GROQ: {
    name: 'Groq AI',
    group: 'AI',
    consequence: 'If it is the AI in use, deals cannot be sent until another AI is configured.',
  },
}

export interface AiModel {
  id: string
  name: string
}

export function listIntegrations() {
  return apiGet<Integration[]>('/integrations')
}

/** Checks the values before saving them. Without any, it only tests the connection. */
export async function updateIntegration(provider: Provider, values: { token?: string; model?: string }) {
  await apiRequest(`/integrations/${provider}`, { method: 'PUT', body: values })
}

export async function activateIntegration(provider: Provider) {
  await apiRequest(`/integrations/${provider}/active`, { method: 'PUT' })
}

export async function removeIntegration(provider: Provider) {
  await apiRequest(`/integrations/${provider}`, { method: 'DELETE' })
}

export function listModels(provider: Provider) {
  return apiGet<AiModel[]>(`/integrations/${provider}/models`)
}

export function isWorking(integration: Integration) {
  return integration.source !== 'NONE' && !integration.problem
}
