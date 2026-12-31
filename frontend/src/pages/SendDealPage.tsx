import { Send } from 'lucide-react'
import { useState, type ChangeEvent, type SubmitEvent } from 'react'
import { listChannels } from '../api/channels.ts'
import { errorMessage } from '../api/client.ts'
import { CATEGORIES, sendDeal, type DeliveryResult } from '../api/deals.ts'
import { getStatus } from '../api/status.ts'
import BotStatusLine from '../components/BotStatusLine.tsx'
import Button from '../components/Button.tsx'
import ChannelPicker from '../components/ChannelPicker.tsx'
import DeliveryResults from '../components/DeliveryResults.tsx'
import DiscordPreview from '../components/DiscordPreview.tsx'
import Field, { inputClass, Label } from '../components/Field.tsx'
import { ErrorMessage } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

const EMPTY = {
  name: '',
  category: CATEGORIES[0].value,
  store: '',
  externalId: '',
  affiliateUrl: '',
  imageUrl: '',
  price: '',
  discount: '',
}

export default function SendDealPage() {
  const status = useResource(getStatus)
  const channels = useResource(listChannels)
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [selected, setSelected] = useState<string[]>([])
  const [results, setResults] = useState<DeliveryResult[] | null>(null)
  const [submitting, setSubmitting] = useState(false)

  const first = channels.data?.find((channel) => channel.id === selected[0])
  const botMissing = status.data?.bots.total === 0

  const bind = (name: keyof typeof EMPTY) => ({
    name,
    value: form[name],
    onChange: (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
      setForm((current) => ({ ...current, [name]: event.target.value })),
  })

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setResults(null)
    setSubmitting(true)
    try {
      const { deliveries } = await sendDeal({
        store: form.store.trim(),
        channelIds: selected,
        product: {
          name: form.name.trim(),
          externalId: form.externalId.trim() || undefined,
          category: form.category,
          affiliateUrl: form.affiliateUrl.trim(),
          imageUrl: form.imageUrl.trim(),
          priceInCents: Math.round(Number(form.price) * 100),
          discountPercent: Number(form.discount),
        },
      })
      setResults(deliveries)
      // Deals usually come in batches for the same channels and store.
      setForm({ ...EMPTY, category: form.category, store: form.store })
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <PageHeader title="Send deal">{botMissing && status.data && <BotStatusLine status={status.data} />}</PageHeader>
      <div className="grid items-start gap-10 xl:grid-cols-[minmax(0,1fr)_24rem]">
        <form className="space-y-5" onSubmit={handleSubmit}>
          <ChannelPicker channels={channels.data ?? []} selected={selected} onChange={setSelected} />
          {channels.error && <ErrorMessage>{channels.error}</ErrorMessage>}
          <Field label="Product name" required {...bind('name')} />
          <div className="grid gap-5 sm:grid-cols-2">
            <Field label="Price (R$)" type="number" min="0" step="0.01" inputMode="decimal" required {...bind('price')} />
            <Field label="Discount (%)" type="number" min="0" max="100" step="1" required {...bind('discount')} />
          </div>
          <Field label="Affiliate link" type="url" required {...bind('affiliateUrl')} />
          <Field label="Image link" type="url" required {...bind('imageUrl')} />
          <div className="grid gap-5 sm:grid-cols-2">
            <Label text="Category">
              <select className={inputClass} required {...bind('category')}>
                {CATEGORIES.map((category) => (
                  <option key={category.value} value={category.value}>
                    {category.label}
                  </option>
                ))}
              </select>
            </Label>
            <Field label="Store" placeholder="mercadolivre" required {...bind('store')} />
          </div>
          <Field
            label="Product ID in the store (optional)"
            hint="Helps to detect a deal that was already sent."
            {...bind('externalId')}
          />
          {error && <ErrorMessage>{error}</ErrorMessage>}
          {results && <DeliveryResults results={results} />}
          <Button disabled={submitting || botMissing || selected.length === 0}>
            <Send aria-hidden className="size-4" />
            {submitting ? 'Sending…' : 'Send deal'}
          </Button>
        </form>
        <section className="xl:sticky xl:top-10">
          <h2 className="mb-3 text-xl">Preview</h2>
          <DiscordPreview
            botName={first?.botName ?? 'Beedle'}
            channelName={first?.name ?? ''}
            affiliateUrl={form.affiliateUrl}
            imageUrl={form.imageUrl}
          />
        </section>
      </div>
    </>
  )
}
