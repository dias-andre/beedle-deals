import { apiGet, apiRequest } from './client.ts'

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
  platform: string
  externalGroupId: string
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

export async function sendDeal(deal: Deal) {
  await apiRequest('/notifications', { method: 'POST', body: deal })
}

export interface SentDeal {
  id: string
  productName: string
  title: string
  platform: string
  priceInCents: number
  discountPercent: number
  affiliateUrl: string
  imageUrl: string
  // Null in deals sent before the channel started being stored.
  channelExternalId: string | null
  channelName: string | null
  // Null when unknown.
  senderType: 'API_KEY' | 'USER' | null
  senderName: string | null
  notifiedAt: string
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
