import { Send } from 'lucide-react'
import type { SentDeal } from '../api/deals.ts'
import { formatDateTime } from '../format.ts'
import Button from './Button.tsx'
import PriceTag from './PriceTag.tsx'
import ProductImage from './ProductImage.tsx'

function describeSender({ senderType, senderName }: SentDeal) {
  if (!senderName) return ''
  return senderType === 'API_KEY' ? `, with the API key ${senderName}` : `, by ${senderName}`
}

export function DealDetails({ deal }: { deal: SentDeal }) {
  return (
    <p className="text-sm text-muted">
      {deal.channelName ? `Sent to #${deal.channelName}` : 'Sent'}
      {deal.botName && ` with ${deal.botName}`} from {deal.store} on{' '}
      <time dateTime={deal.sentAt}>{formatDateTime(deal.sentAt)}</time>
      {describeSender(deal)}
    </p>
  )
}

export function DealLink({ deal }: { deal: SentDeal }) {
  return (
    <a href={deal.affiliateUrl} target="_blank" rel="noreferrer" className="hover:underline">
      {deal.productName}
    </a>
  )
}

export default function DealList({ deals, onSendAgain }: { deals: SentDeal[]; onSendAgain?: (deal: SentDeal) => void }) {
  return (
    <ul className="divide-y divide-line">
      {deals.map((deal) => (
        <li key={deal.id} className="flex flex-wrap items-center gap-x-4 gap-y-2 py-3">
          <ProductImage src={deal.imageUrl} name={deal.productName} className="size-12 shrink-0 rounded" />
          <div className="min-w-0 flex-1 basis-48">
            <p className="font-semibold">
              <DealLink deal={deal} />
            </p>
            <DealDetails deal={deal} />
          </div>
          <PriceTag cents={deal.priceInCents} discount={deal.discountPercent} />
          {onSendAgain && (
            <Button variant="secondary" aria-label={`Send ${deal.productName} again`} onClick={() => onSendAgain(deal)}>
              <Send aria-hidden className="size-4" />
              Send again
            </Button>
          )}
        </li>
      ))}
    </ul>
  )
}
