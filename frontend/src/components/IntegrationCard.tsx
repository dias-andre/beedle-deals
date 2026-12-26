import { useCallback, useState, type ReactNode, type SubmitEvent } from 'react'
import { errorMessage } from '../api/client.ts'
import {
  isWorking,
  listModels,
  removeIntegration,
  updateIntegration,
  type Integration,
  type Provider,
} from '../api/integrations.ts'
import { useResource } from '../hooks/useResource.ts'
import Button from './Button.tsx'
import ConfirmDialog from './ConfirmDialog.tsx'
import Field, { inputClass, Label } from './Field.tsx'
import { ErrorMessage, SuccessMessage } from './Message.tsx'

const linkClass = 'font-medium text-beetle underline underline-offset-4 hover:text-beetle-dark'

function ExternalLink({ href, children }: { href: string; children: ReactNode }) {
  return (
    <a href={href} target="_blank" rel="noreferrer" className={linkClass}>
      {children}
    </a>
  )
}

interface Service {
  name: string
  purpose: string
  tokenLabel: string
  steps: ReactNode[]
  consequence: string
}

const services: Record<Provider, Service> = {
  DISCORD: {
    name: 'Discord',
    purpose: 'The bot that posts the deals in your channels.',
    tokenLabel: 'Bot token',
    steps: [
      <>
        Open the <ExternalLink href="https://discord.com/developers/applications">Discord Developer Portal</ExternalLink>{' '}
        and create an application, or choose the one you already have.
      </>,
      <>
        On the <strong>Bot</strong> page, click <strong>Reset Token</strong> and copy the token. Paste it below.
      </>,
      <>
        On the <strong>OAuth2</strong> page, mark <strong>bot</strong> and <strong>applications.commands</strong>, then{' '}
        <strong>Send Messages</strong> and <strong>Embed Links</strong>. Open the generated link to add the bot to your
        server.
      </>,
    ],
    consequence: 'The bot goes offline and deals cannot be sent until you save another token.',
  },
  ANTHROPIC: {
    name: 'Claude AI',
    purpose: 'Writes the title and the description of each post.',
    tokenLabel: 'Anthropic API key',
    steps: [
      <>
        Open the <ExternalLink href="https://platform.claude.com/settings/keys">Claude Console</ExternalLink> and create
        an account, if you do not have one. Its use is paid, so the account needs credits.
      </>,
      <>
        On the <strong>API keys</strong> page, create a key and copy it. Paste it below.
      </>,
    ],
    consequence: 'Deals cannot be sent until you save another key.',
  },
}

function describe(integration: Integration) {
  if (integration.problem) return integration.problem
  if (integration.source === 'NONE') return 'Not configured yet.'
  const ending = `ending in ${integration.lastFour}`
  return integration.source === 'PANEL' ? `Saved, ${ending}.` : `Set in the server configuration, ${ending}.`
}

function ModelForm({ integration, onSave }: { integration: Integration; onSave: (model: string) => void }) {
  const load = useCallback(() => listModels(integration.provider), [integration.provider])
  const { data, error } = useResource(load)
  if (error) return <ErrorMessage>{error}</ErrorMessage>
  if (!data) return null

  // The current model stays visible even when the service no longer lists it.
  const models = data.some((model) => model.id === integration.model)
    ? data
    : [{ id: integration.model ?? '', name: integration.model ?? '' }, ...data]
  return (
    <Label text="Model" hint="More capable models write better and cost more. The change is saved when you choose.">
      <select className={inputClass} value={integration.model ?? ''} onChange={(event) => onSave(event.target.value)}>
        {models.map((model) => (
          <option key={model.id} value={model.id}>
            {model.name}
          </option>
        ))}
      </select>
    </Label>
  )
}

export default function IntegrationCard({ integration, onChange }: { integration: Integration; onChange: () => void }) {
  const { provider } = integration
  const service = services[provider]
  const working = isWorking(integration)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [removing, setRemoving] = useState(false)

  async function save(values: { token?: string; model?: string }, success: string) {
    setMessage('')
    setError('')
    setBusy(true)
    try {
      await updateIntegration(provider, values)
      setMessage(success)
      onChange()
      return true
    } catch (failure) {
      setError(errorMessage(failure))
      return false
    } finally {
      setBusy(false)
    }
  }

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const token = String(new FormData(form).get('token'))
    if (await save({ token }, `${service.name} accepted it. It is already in use.`)) form.reset()
  }

  return (
    <section className="space-y-5 rounded-lg bg-white p-5 sm:p-6">
      <header className="space-y-1">
        <h2 className="text-xl">{service.name}</h2>
        <p className="text-muted">{service.purpose}</p>
      </header>
      <p className="flex items-start gap-2.5">
        <span
          aria-hidden
          className={`mt-1.5 size-3 shrink-0 rounded-full ${working ? 'bg-beetle' : 'border-2 border-alarm'}`}
        />
        {describe(integration)}
      </p>
      <details open={integration.source === 'NONE'}>
        <summary className="cursor-pointer font-medium">Where to get it</summary>
        <ol className="mt-3 list-decimal space-y-2 pl-5">
          {service.steps.map((step, index) => (
            <li key={index}>{step}</li>
          ))}
        </ol>
      </details>
      <form className="space-y-4" onSubmit={handleSubmit}>
        <Field
          label={service.tokenLabel}
          name="token"
          type="password"
          autoComplete="off"
          hint="Checked before it is saved. For safety, it is never shown again."
          required
        />
        <div className="flex flex-wrap gap-3">
          <Button disabled={busy}>{busy ? 'Checking…' : 'Check and save'}</Button>
          {integration.source !== 'NONE' && (
            <Button type="button" variant="secondary" disabled={busy} onClick={() => save({}, 'The connection works.')}>
              Test connection
            </Button>
          )}
          {integration.source === 'PANEL' && (
            <Button type="button" variant="secondary" disabled={busy} onClick={() => setRemoving(true)}>
              Remove
            </Button>
          )}
        </div>
      </form>
      {provider === 'ANTHROPIC' && working && (
        <ModelForm
          key={integration.lastFour}
          integration={integration}
          onSave={(model) => save({ model }, 'Model changed.')}
        />
      )}
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {message && <SuccessMessage>{message}</SuccessMessage>}
      {removing && (
        <ConfirmDialog
          title={`Remove the ${service.name} token?`}
          description={`${service.consequence} If the server configuration has one, it is used instead.`}
          action="Remove"
          onConfirm={async () => {
            await removeIntegration(provider)
            setMessage('')
            onChange()
          }}
          onClose={() => setRemoving(false)}
        />
      )}
    </section>
  )
}
