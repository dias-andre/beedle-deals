import { CircleCheck, PencilLine, Plus, RefreshCw, Trash2 } from 'lucide-react'
import { useCallback, useState } from 'react'
import { errorMessage } from '../api/client.ts'
import {
  activateIntegration,
  isWorking,
  listModels,
  providers,
  removeIntegration,
  updateIntegration,
  type Integration,
} from '../api/integrations.ts'
import { formatDate } from '../format.ts'
import { useResource } from '../hooks/useResource.ts'
import Button from './Button.tsx'
import ConfirmDialog from './ConfirmDialog.tsx'
import { inputClass } from './Field.tsx'
import IconButton from './IconButton.tsx'
import { providerIcons } from './icons.ts'
import KeyDialog from './KeyDialog.tsx'
import StatusDot from './StatusDot.tsx'
import { useToast } from './toastContext.ts'

const isConfigured = (item: Integration) => item.source !== 'NONE' || item.stored !== null

function ModelSelect({ integration, onChange }: { integration: Integration; onChange: () => void }) {
  const notify = useToast()
  const load = useCallback(() => listModels(integration.provider), [integration.provider])
  const { data, error } = useResource(load)
  const [saving, setSaving] = useState(false)

  if (error) return <span className="text-sm text-alarm">{error}</span>
  const current = integration.model ?? ''
  // The current model stays visible even when the service no longer lists it.
  const models = data?.some((model) => model.id === current) ? data : [{ id: current, name: current }, ...(data ?? [])]

  async function save(model: string) {
    setSaving(true)
    try {
      await updateIntegration(integration.provider, { model })
      notify('Model changed.')
      onChange()
    } catch (failure) {
      notify(errorMessage(failure), 'error')
    } finally {
      setSaving(false)
    }
  }

  return (
    <select
      aria-label={`Model of ${providers[integration.provider].name}`}
      className={`${inputClass} min-w-48`}
      value={current}
      disabled={!data || saving}
      onChange={(event) => save(event.target.value)}
    >
      {models.map((model) => (
        <option key={model.id} value={model.id}>
          {model.name}
        </option>
      ))}
    </select>
  )
}

function Row({ integration, onChange }: { integration: Integration; onChange: () => void }) {
  const notify = useToast()
  const { provider, source, stored, problem } = integration
  const { name, consequence } = providers[provider]
  const Icon = providerIcons[provider]
  const [dialog, setDialog] = useState<'replace' | 'remove' | null>(null)
  const [testing, setTesting] = useState(false)

  async function use() {
    try {
      await activateIntegration(provider)
      notify(`${name} now writes the posts.`)
      onChange()
    } catch (failure) {
      notify(errorMessage(failure), 'error')
    }
  }

  async function test() {
    setTesting(true)
    try {
      await updateIntegration(provider, {})
      notify(`${name} is working.`)
    } catch (failure) {
      notify(errorMessage(failure), 'error')
    } finally {
      setTesting(false)
      onChange()
    }
  }

  return (
    <tr className="hover:bg-mist/60">
      <td className="px-5 py-4">
        <span className="inline-flex items-center gap-2.5 font-semibold">
          <Icon aria-hidden className="size-5 text-beetle" />
          {name}
        </span>
      </td>
      <td className="px-3 py-4">
        <span className="tabular-nums">••••{integration.lastFour ?? stored?.lastFour}</span>
        <span className="block text-sm text-muted">
          {source === 'ENVIRONMENT' ? 'Server configuration' : stored && `Updated ${formatDate(stored.updatedAt)}`}
        </span>
      </td>
      <td className="px-3 py-4">
        {isWorking(integration) && (
          <ModelSelect key={integration.lastFour} integration={integration} onChange={onChange} />
        )}
      </td>
      <td className="px-3 py-4">
        <StatusDot working={isWorking(integration)} />
        {problem && <span className="block max-w-72 text-sm whitespace-normal text-alarm">{problem}</span>}
      </td>
      <td className="px-3 py-4">
        {integration.active ? (
          <span className="inline-flex items-center gap-2 font-semibold text-beetle">
            <CircleCheck aria-hidden className="size-5" />
            In use
          </span>
        ) : (
          <Button variant="secondary" aria-label={`Use ${name}`} disabled={!isWorking(integration)} onClick={use}>
            Use
          </Button>
        )}
      </td>
      <td className="px-5 py-4">
        <div className="flex justify-end gap-2">
          {source !== 'NONE' && (
            <IconButton label={`Test the ${name} connection`} busy={testing} onClick={test}>
              <RefreshCw aria-hidden className="size-4" />
            </IconButton>
          )}
          <IconButton label={`Replace the ${name} key`} onClick={() => setDialog('replace')}>
            <PencilLine aria-hidden className="size-4" />
          </IconButton>
          {stored && (
            <IconButton label={`Remove the ${name} key`} onClick={() => setDialog('remove')}>
              <Trash2 aria-hidden className="size-4" />
            </IconButton>
          )}
        </div>
        {dialog === 'replace' && (
          <KeyDialog options={[provider]} replacing onSaved={onChange} onClose={() => setDialog(null)} />
        )}
        {dialog === 'remove' && (
          <ConfirmDialog
            title={`Remove the ${name} key?`}
            description={`${consequence} If the server configuration has one, it is used instead.`}
            action="Remove key"
            onConfirm={async () => {
              await removeIntegration(provider)
              notify(`${name} key removed.`)
              onChange()
            }}
            onClose={() => setDialog(null)}
          />
        )}
      </td>
    </tr>
  )
}

export default function IntegrationTable({ integrations, onChange }: { integrations: Integration[]; onChange: () => void }) {
  const [adding, setAdding] = useState(false)
  const configured = integrations.filter(isConfigured)
  // With a single service that already has a key, there is only Replace, on its row.
  const canAdd = integrations.length > 1 || configured.length === 0

  return (
    <section className="space-y-3">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-xl">AI</h2>
          <p className="text-muted">Writes the title and the description of each post.</p>
        </div>
        {canAdd && (
          <Button onClick={() => setAdding(true)}>
            <Plus aria-hidden className="size-5" />
            Add key
          </Button>
        )}
      </div>
      <div className="overflow-x-auto rounded-lg bg-white">
        {configured.length === 0 ? (
          <p className="px-5 py-8 text-center text-muted">No key yet. Add one to start.</p>
        ) : (
          <table className="w-full text-left whitespace-nowrap">
            <thead className="border-b border-line text-sm text-muted">
              <tr>
                <th className="px-5 py-3 font-medium">Service</th>
                <th className="px-3 py-3 font-medium">Key</th>
                <th className="px-3 py-3 font-medium">Model</th>
                <th className="px-3 py-3 font-medium">Status</th>
                <th className="px-3 py-3 font-medium">Writes the posts</th>
                <th className="px-5 py-3">
                  <span className="sr-only">Actions</span>
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line">
              {configured.map((item) => (
                <Row key={item.provider} integration={item} onChange={onChange} />
              ))}
            </tbody>
          </table>
        )}
      </div>
      {adding && (
        <KeyDialog
          options={integrations.map((item) => item.provider)}
          configured={configured.map((item) => item.provider)}
          onSaved={onChange}
          onClose={() => setAdding(false)}
        />
      )}
    </section>
  )
}
