import { Eye, EyeOff, LoaderCircle } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { errorMessage } from '../api/client.ts'
import { providers, updateIntegration, type Provider } from '../api/integrations.ts'
import Button from './Button.tsx'
import { inputClass, Label } from './Field.tsx'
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
          <Label text="Service">
            <select
              className={inputClass}
              value={provider}
              onChange={(event) => {
                setProvider(event.target.value as Provider)
                setToken('')
                setError('')
              }}
            >
              {options.map((option) => (
                <option key={option} value={option}>
                  {providers[option].name}
                  {configured.includes(option) && ' (has a key)'}
                </option>
              ))}
            </select>
          </Label>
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
