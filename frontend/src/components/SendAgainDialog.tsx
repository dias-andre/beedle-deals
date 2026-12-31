import { LoaderCircle, Send } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { listChannels } from '../api/channels.ts'
import { errorMessage } from '../api/client.ts'
import { sendDealAgain, type DeliveryResult, type SentDeal } from '../api/deals.ts'
import { useResource } from '../hooks/useResource.ts'
import Button from './Button.tsx'
import ChannelPicker from './ChannelPicker.tsx'
import DeliveryResults from './DeliveryResults.tsx'
import DiscordPreview from './DiscordPreview.tsx'
import { ErrorMessage, Loading } from './Message.tsx'
import Modal from './Modal.tsx'

/** Sends a deal of the history to other channels, with the same message. */
export default function SendAgainDialog({ deal, onSent, onClose }: { deal: SentDeal; onSent: () => void; onClose: () => void }) {
  const channels = useResource(listChannels)
  const [selected, setSelected] = useState<string[]>([])
  const [results, setResults] = useState<DeliveryResult[] | null>(null)
  const [error, setError] = useState('')
  const [sending, setSending] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setResults(null)
    setSending(true)
    try {
      setResults((await sendDealAgain(deal.dealId, selected)).deliveries)
      setSelected([])
      onSent()
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSending(false)
    }
  }

  const first = channels.data?.find((channel) => channel.id === selected[0])

  return (
    <Modal title={`Send ${deal.productName} again`} onClose={onClose}>
      <form className="space-y-5" onSubmit={handleSubmit}>
        {channels.error && <ErrorMessage>{channels.error}</ErrorMessage>}
        {!channels.data && !channels.error && <Loading />}
        {channels.data && <ChannelPicker channels={channels.data} selected={selected} onChange={setSelected} />}
        <DiscordPreview
          botName={first?.botName ?? 'Beedle'}
          channelName={first?.name ?? ''}
          title={deal.title}
          description={deal.description ?? ''}
          affiliateUrl={deal.affiliateUrl}
          imageUrl={deal.imageUrl}
        />
        {results && <DeliveryResults results={results} />}
        {error && <ErrorMessage>{error}</ErrorMessage>}
        <div className="flex justify-end gap-3">
          <Button type="button" variant="secondary" onClick={onClose}>
            Close
          </Button>
          <Button disabled={sending || selected.length === 0}>
            {sending ? (
              <LoaderCircle aria-hidden className="size-4 animate-spin" />
            ) : (
              <Send aria-hidden className="size-4" />
            )}
            {sending ? 'Sending…' : 'Send'}
          </Button>
        </div>
      </form>
    </Modal>
  )
}
