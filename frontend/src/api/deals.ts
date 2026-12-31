import type { BotPlatform } from './bots.ts'
import { apiGet, apiSend } from './client.ts'

// Mirrors the Category enum of the backend.
export const CATEGORIES = [
  { value: 'HARDWARE', label: 'Hardware' },
  { value: 'GAMES', label: 'Games' },
  { value: 'SMARTPHONES', label: 'Smartphones' },
  { value: 'ELECTRONICS', label: 'Electronics' },
  { value: 'HOME_APPLIANCES', label: 'Home Appliances' },
  { value: 'FASHION', label: 'Fashion' },
  { value: 'SUBSCRIPTIONS', label: 'Subscriptions' },
  { value: 'OTHER', label: 'Other' },
]

export interface Deal {
  store: string
  channelIds: string[]
  product: {
    name: string
    externalId?: string
    category: string
    affiliateUrl: string
    imageUrl: string
    priceInCents: number
    discountPercent: number
  }
}

export interface DeliveryResult {
  channelId: string
  channelName: string
  botName: string
  sent: boolean
  error: string | null
}

export interface DealResult {
  dealId: string
  deliveries: DeliveryResult[]
}

export function sendDeal(deal: Deal) {
  return apiSend<DealResult>('/notifications', deal)
}

/** Sends an existing deal to other channels, with the same message. */
export function sendDealAgain(dealId: string, channelIds: string[]) {
  return apiSend<DealResult>(`/deals/${dealId}/deliveries`, { channelIds })
}

/** One deal in one channel. */
export interface SentDeal {
  id: string
  dealId: string
  productName: string
  title: string
  description: string | null
  store: string
  priceInCents: number
  discountPercent: number
  affiliateUrl: string
  imageUrl: string
  // Null in deals sent before they started being stored.
  botName: string | null
  botPlatform: BotPlatform | null
  channelName: string | null
  // Null when unknown.
  senderType: 'API_KEY' | 'USER' | null
  senderName: string | null
  sentAt: string
}

export interface Page<T> {
  items: T[]
  page: number
  size: number
  total: number
}

export function listDeals(page: number, size: number) {
  return apiGet<Page<SentDeal>>(`/notifications?page=${page}&size=${size}`)
}
