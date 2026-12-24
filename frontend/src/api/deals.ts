import { apiRequest } from './client.ts'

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
