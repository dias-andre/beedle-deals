import { useState, type SubmitEvent } from 'react'
import { useNavigate } from 'react-router'
import { ApiError } from '../api/client.ts'
import { CATEGORIES, sendDeal } from '../api/deals.ts'
import Button from '../components/Button.tsx'
import Field, { inputClass } from '../components/Field.tsx'

export default function SendDealPage() {
  const navigate = useNavigate()
  const [result, setResult] = useState<{ ok: boolean; message: string } | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    const text = (name: string) => String(data.get(name)).trim()

    setResult(null)
    setSubmitting(true)
    try {
      await sendDeal({
        platform: text('platform'),
        externalGroupId: text('externalGroupId'),
        product: {
          name: text('name'),
          externalId: text('externalId') || undefined,
          category: text('category'),
          affiliateUrl: text('affiliateUrl'),
          imageUrl: text('imageUrl'),
          priceInCents: Math.round(Number(data.get('price')) * 100),
          discountPercent: Number(data.get('discountPercent')),
        },
      })
      form.reset()
      setResult({ ok: true, message: 'Deal sent' })
    } catch (failure) {
      if (failure instanceof ApiError && failure.status === 401) {
        navigate('/login', { replace: true })
        return
      }
      setResult({ ok: false, message: failure instanceof Error ? failure.message : 'Could not send the deal' })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <h1 className="text-2xl font-semibold">Send deal</h1>
      <form className="space-y-4" onSubmit={handleSubmit}>
        <Field label="Discord channel ID" name="externalGroupId" required />
        <Field label="Platform" name="platform" required />
        <Field label="Product name" name="name" required />
        <Field label="Product ID on the platform (optional)" name="externalId" />
        <label className="block space-y-1">
          <span className="text-sm font-medium">Category</span>
          <select className={inputClass} name="category" required>
            {CATEGORIES.map((category) => (
              <option key={category.value} value={category.value}>
                {category.label}
              </option>
            ))}
          </select>
        </label>
        <Field label="Affiliate URL" name="affiliateUrl" type="url" required />
        <Field label="Image URL" name="imageUrl" type="url" required />
        <Field label="Price" name="price" type="number" min="0" step="0.01" required />
        <Field label="Discount (%)" name="discountPercent" type="number" min="0" max="100" step="1" required />
        {result && (
          <p role="status" className={result.ok ? 'text-green-700' : 'text-red-600'}>
            {result.message}
          </p>
        )}
        <Button disabled={submitting}>{submitting ? 'Sending…' : 'Send deal'}</Button>
      </form>
    </>
  )
}
