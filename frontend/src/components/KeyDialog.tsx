import { Eye, EyeOff, LoaderCircle } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { errorMessage } from '../api/client.ts'
import { providers, updateIntegration, type Provider } from '../api/integrations.ts'
import Button from './Button.tsx'
import { inputClass, Label } from './Field.tsx'
import { providerIcons } from './icons.ts'
import { ErrorMessage } from './Message.tsx'
import Modal from './Modal.tsx'
import { instructions } from './services.tsx'
import { useToast } from './toastContext.ts'

interface Props {
  // Every service that can be chosen. The first one starts selected.
  options: Provider[]
  // Those that already have a key, which a new one replaces.
  configured?: Provider[]
  replacing?: boolean
  onSaved: () => void
  onClose: () => void
}

/** Tests a key with its service and saves it only when accepted. */
export default function KeyDialog({ options, configured = [], replacing, onSaved, onClose }: Props) {
  const notify = useToast()
  const [provider, setProvider] = useState(options.find((option) => !configured.includes(option)) ?? options[0])
  const [token, setToken] = useState('')
  const [visible, setVisible] = useState(false)
  const [error, setError] = useState('')
  const [checking, setChecking] = useState(false)
  const { name } = providers[provider]
  const { tokenLabel, steps } = instructions[provider]

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setChecking(true)
    try {
      await updateIntegration(provider, { token })
      notify(`${name} accepted the key. It is saved.`)
      onSaved()
      onClose()
    } catch (failure) {
      setError(errorMessage(failure))
      setChecking(false)
    }
  }

  return (
    <Modal title={replacing ? `Replace the ${name} key` : 'Add key'} onClose={onClose}>
      <form className="space-y-5" onSubmit={handleSubmit}>
        {!replacing && (
          <fieldset className="grid grid-cols-2 gap-3">
            <legend className="mb-1.5 font-medium">Service</legend>
            {options.map((option) => {
              const Icon = providerIcons[option]
              return (
                <label
                  key={option}
                  className="flex min-h-11 cursor-pointer items-center gap-2.5 rounded-md border border-line px-3 font-semibold hover:border-muted has-checked:border-beetle has-checked:bg-beetle/10 has-focus-visible:outline-2 has-focus-visible:outline-beetle"
                >
                  <input
                    type="radio"
                    name="provider"
                    className="sr-only"
                    checked={option === provider}
                    onChange={() => {
                      setProvider(option)
                      setToken('')
                      setError('')
                    }}
                  />
                  <Icon aria-hidden className="size-5" />
                  <span>
                    {providers[option].name}
                    {configured.includes(option) && <span className="block text-sm font-normal text-muted">Has a key</span>}
                  </span>
                </label>
              )
            })}
          </fieldset>
        )}
        {!replacing && configured.includes(provider) && (
          <p className="text-sm font-medium">The new key replaces the current one of {name}.</p>
        )}
        <ol className="list-decimal space-y-2 pl-5 text-sm">
          {steps.map((step, index) => (
            <li key={index}>{step}</li>
          ))}
        </ol>
        <Label text={tokenLabel} hint="Checked before it is saved. For safety, it is never shown again.">
          <span className="flex gap-2">
            <input
              className={inputClass}
              type={visible ? 'text' : 'password'}
              autoComplete="off"
              spellCheck={false}
              value={token}
              onChange={(event) => setToken(event.target.value)}
              required
            />
            <Button
              type="button"
              variant="secondary"
              aria-label={visible ? 'Hide key' : 'Show key'}
              onClick={() => setVisible(!visible)}
            >
              {visible ? <EyeOff aria-hidden className="size-5" /> : <Eye aria-hidden className="size-5" />}
            </Button>
          </span>
        </Label>
        {error && <ErrorMessage>{error}</ErrorMessage>}
        <div className="flex justify-end gap-3">
          <Button type="button" variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button disabled={checking}>
            {checking && <LoaderCircle aria-hidden className="size-5 animate-spin" />}
            {checking ? 'Checking…' : 'Check and save'}
          </Button>
        </div>
      </form>
    </Modal>
  )
}
