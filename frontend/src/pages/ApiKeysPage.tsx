import { Plus, Trash2 } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { createApiKey, listApiKeys, revokeApiKey, type ApiKey, type CreatedApiKey } from '../api/apiKeys.ts'
import { errorMessage } from '../api/client.ts'
import Button from '../components/Button.tsx'
import ConfirmDialog from '../components/ConfirmDialog.tsx'
import CopyButton from '../components/CopyButton.tsx'
import Field from '../components/Field.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { formatDate, formatDateTime } from '../format.ts'
import { useResource } from '../hooks/useResource.ts'

function exampleRequest(key: string) {
  return `curl -X POST ${window.location.origin}/api/v1/notifications \\
  -H "Content-Type: application/json" \\
  -H "X-API-KEY: ${key}" \\
  -d '{
    "product": {
      "name": "Gaming Headset",
      "category": "Headsets",
      "affiliateUrl": "https://example.com/deal",
      "imageUrl": "https://example.com/headset.jpg",
      "priceInCents": 19990,
      "discountPercent": 25
    },
    "channelIds": ["CHANNEL_ID"],
    "store": "mercadolivre"
  }'`
}

function NewKey({ created, onDone }: { created: CreatedApiKey; onDone: () => void }) {
  return (
    <section className="mb-10 space-y-4 rounded-lg border-2 border-beetle bg-white p-5 sm:p-6">
      <h2 className="text-xl">Copy the key for {created.apiKey.name}</h2>
      <p>This is the only time it is shown. If it gets lost, revoke it and create another one.</p>
      <p className="rounded-md bg-mist px-3 py-3 font-mono break-all select-all">{created.key}</p>
      <CopyButton text={created.key} label="Copy key" />
      <Button onClick={onDone}>I saved the key</Button>
    </section>
  )
}

function CreateKeyForm({ onCreated }: { onCreated: (created: CreatedApiKey) => void }) {
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    setError('')
    setSubmitting(true)
    try {
      const created = await createApiKey(String(new FormData(form).get('name')))
      form.reset()
      onCreated(created)
      window.scrollTo({ top: 0 })
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="space-y-5" onSubmit={handleSubmit}>
      <h2 className="text-xl">Create key</h2>
      <Field
        label="Name"
        name="name"
        autoComplete="off"
        maxLength={50}
        // At least one character that is not a space.
        pattern=".*\S.*"
        title="Give the key a name"
        hint="Who or what will use it, such as “Price scraper”. Create one key for each."
        required
      />
      {error && <ErrorMessage>{error}</ErrorMessage>}
      <Button disabled={submitting}>
        <Plus aria-hidden className="size-5" />
        Create key
      </Button>
    </form>
  )
}

function describeUse(apiKey: ApiKey) {
  if (apiKey.revokedAt) return `revoked on ${formatDate(apiKey.revokedAt)}`
  return apiKey.lastUsedAt ? `last used on ${formatDateTime(apiKey.lastUsedAt)}` : 'never used'
}

export default function ApiKeysPage() {
  const { data: apiKeys, error, reload } = useResource(listApiKeys)
  const [created, setCreated] = useState<CreatedApiKey | null>(null)
  const [revoking, setRevoking] = useState<ApiKey | null>(null)
  const example = exampleRequest('YOUR_API_KEY')

  return (
    <>
      <PageHeader title="API keys">
        <p className="text-muted">
          For other systems to send deals through Beedle. A key can send deals and list the channels, and nothing else.
        </p>
      </PageHeader>
      {created && <NewKey created={created} onDone={() => setCreated(null)} />}
      <div className="grid items-start gap-10 xl:grid-cols-[minmax(0,1fr)_20rem]">
        <section>
          {error && <ErrorMessage>{error}</ErrorMessage>}
          {!apiKeys && !error && <Loading />}
          {apiKeys?.length === 0 && <p>No keys yet. Create one for each system that will send deals.</p>}
          {apiKeys && apiKeys.length > 0 && (
            <ul className="divide-y divide-line rounded-lg bg-white px-5 sm:px-6">
              {apiKeys.map((apiKey) => (
                <li key={apiKey.id} className="flex flex-wrap items-center justify-between gap-3 py-4">
                  <div className="min-w-0">
                    <p className={`text-lg font-semibold break-words ${apiKey.revokedAt ? 'text-muted line-through' : ''}`}>
                      {apiKey.name}
                    </p>
                    <p className="text-sm text-muted">
                      <span className="font-mono">{apiKey.prefix}…</span> created on {formatDate(apiKey.createdAt)},{' '}
                      {describeUse(apiKey)}
                    </p>
                  </div>
                  {!apiKey.revokedAt && (
                    <Button
                      variant="secondary"
                      aria-label={`Revoke key ${apiKey.name}`}
                      onClick={() => setRevoking(apiKey)}
                    >
                      <Trash2 aria-hidden className="size-4" />
                      Revoke
                    </Button>
                  )}
                </li>
              ))}
            </ul>
          )}
        </section>
        <CreateKeyForm
          onCreated={(result) => {
            setCreated(result)
            reload()
          }}
        />
      </div>
      <section className="mt-12 space-y-4">
        <h2 className="text-xl">How to send a deal</h2>
        <p className="max-w-prose text-muted">
          Send this to whoever will connect the other system. Copy each channel ID, called API ID, on the Channels screen.
        </p>
        <pre className="overflow-x-auto rounded-lg bg-ink p-5 text-sm text-white">{example}</pre>
        <CopyButton text={example} label="Copy example" />
      </section>
      {revoking && (
        <ConfirmDialog
          title={`Revoke ${revoking.name}?`}
          description="Whatever uses this key stops working right away. This cannot be undone, but you can create another key."
          action="Revoke key"
          onConfirm={async () => {
            await revokeApiKey(revoking.id)
            reload()
          }}
          onClose={() => setRevoking(null)}
        />
      )}
    </>
  )
}
