import { Send } from 'lucide-react'
import { useState, type ChangeEvent, type SubmitEvent } from 'react'
import { listChannels } from '../api/channels.ts'
import { errorMessage } from '../api/client.ts'
import { CATEGORIES, sendDeal } from '../api/deals.ts'
import { getStatus } from '../api/status.ts'
import BotStatusLine from '../components/BotStatusLine.tsx'
import Button from '../components/Button.tsx'
import DiscordPreview from '../components/DiscordPreview.tsx'
import Field, { inputClass, Label } from '../components/Field.tsx'
import { ErrorMessage, SuccessMessage } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

const EMPTY = {
  channel: '',
  name: '',
  category: CATEGORIES[0].value,
  platform: '',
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
  const [sentTo, setSentTo] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const channelName = channels.data?.find((channel) => channel.externalId === form.channel)?.name ?? ''
  const discordMissing = status.data?.discord.configured === false

  const bind = (name: keyof typeof EMPTY) => ({
    name,
    value: form[name],
    onChange: (event: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
      setForm((current) => ({ ...current, [name]: event.target.value })),
  })

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSentTo('')
    setSubmitting(true)
    try {
      await sendDeal({
        platform: form.platform.trim(),
        externalGroupId: form.channel,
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
      setSentTo(channelName)
      // Deals usually come in batches for the same channel and store.
      setForm({ ...EMPTY, channel: form.channel, category: form.category, platform: form.platform })
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <PageHeader title="Send deal">{discordMissing && status.data && <BotStatusLine status={status.data} />}</PageHeader>
      <div className="grid items-start gap-10 xl:grid-cols-[minmax(0,1fr)_24rem]">
        <form className="space-y-5" onSubmit={handleSubmit}>
          <Label
            text="Channel"
            hint={channels.data?.length === 0 ? 'No channels yet. Run /add-channel in Discord to register one.' : undefined}
          >
            <select className={inputClass} required {...bind('channel')}>
              <option value="" disabled>
                Choose a channel
              </option>
              {channels.data?.map((channel) => (
                <option key={channel.externalId} value={channel.externalId}>
                  #{channel.name}
                </option>
              ))}
            </select>
          </Label>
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
            <Field label="Store" placeholder="mercadolivre" required {...bind('platform')} />
          </div>
          <Field
            label="Product ID in the store (optional)"
            hint="Helps to detect a deal that was already sent."
            {...bind('externalId')}
          />
          {error && <ErrorMessage>{error}</ErrorMessage>}
          {sentTo && <SuccessMessage>Deal sent to #{sentTo}</SuccessMessage>}
          <Button disabled={submitting || discordMissing}>
            <Send aria-hidden className="size-4" />
            {submitting ? 'Sending…' : 'Send deal'}
          </Button>
        </form>
        <section className="xl:sticky xl:top-10">
          <h2 className="mb-3 text-xl">Preview</h2>
          <DiscordPreview
            botName={status.data?.discord.name ?? 'Beedle'}
            channelName={channelName}
            affiliateUrl={form.affiliateUrl}
            imageUrl={form.imageUrl}
          />
        </section>
      </div>
    </>
  )
}
