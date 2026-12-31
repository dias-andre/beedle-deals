import { LoaderCircle } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { addBot, platformNames, updateBot, type Bot, type BotPlatform } from '../api/bots.ts'
import { errorMessage } from '../api/client.ts'
import Button from './Button.tsx'
import Field, { inputClass, Label } from './Field.tsx'
import { ErrorMessage } from './Message.tsx'
import Modal from './Modal.tsx'
import { botInstructions } from './platforms.tsx'
import SecretInput from './SecretInput.tsx'
import { useToast } from './toastContext.ts'

/** Adds a bot, or changes the name and the token of one. */
export default function BotDialog({ bot, onSaved, onClose }: { bot?: Bot; onSaved: () => void; onClose: () => void }) {
  const notify = useToast()
  const [platform, setPlatform] = useState<BotPlatform>(bot?.platform ?? 'DISCORD')
  const [name, setName] = useState(bot?.name ?? '')
  const [token, setToken] = useState('')
  const [error, setError] = useState('')
  const [saving, setSaving] = useState(false)
  const [changingToken, setChangingToken] = useState(!bot)
  const { tokenLabel, steps, command, warning } = botInstructions[platform]

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSaving(true)
    try {
      if (bot) {
        await updateBot(bot.id, { name, token: changingToken ? token : undefined })
        notify('Bot saved.')
      } else {
        await addBot({ platform, name, token })
        notify(`${name} was added. Run ${command} in the channels it will post to.`)
      }
      onSaved()
      onClose()
    } catch (failure) {
      setError(errorMessage(failure))
      setSaving(false)
    }
  }

  return (
    <Modal title={bot ? `Edit ${bot.name}` : 'Add bot'} onClose={onClose}>
      <form className="space-y-5" onSubmit={handleSubmit}>
        {!bot && (
          <Label text="Platform">
            <select
              className={inputClass}
              value={platform}
              onChange={(event) => {
                setPlatform(event.target.value as BotPlatform)
                setToken('')
                setError('')
              }}
            >
              {Object.entries(platformNames).map(([value, label]) => (
                <option key={value} value={value}>
                  {label}
                </option>
              ))}
            </select>
          </Label>
        )}
        {warning && <ErrorMessage>{warning}</ErrorMessage>}
        <Field
          label="Name"
          value={name}
          onChange={(event) => setName(event.target.value)}
          maxLength={50}
          autoComplete="off"
          hint="How you tell your bots apart here, such as “Games community”."
          required
        />
        {changingToken ? (
          <>
            <ol className="list-decimal space-y-2 pl-5 text-sm">
              {steps.map((step, index) => (
                <li key={index}>{step}</li>
              ))}
            </ol>
            <SecretInput label={tokenLabel} value={token} onChange={setToken} />
          </>
        ) : (
          <Button type="button" variant="secondary" onClick={() => setChangingToken(true)}>
            Replace the token
          </Button>
        )}
        {error && <ErrorMessage>{error}</ErrorMessage>}
        <div className="flex justify-end gap-3">
          <Button type="button" variant="secondary" onClick={onClose}>
            Cancel
          </Button>
          <Button disabled={saving}>
            {saving && <LoaderCircle aria-hidden className="size-5 animate-spin" />}
            {saving ? 'Checking…' : changingToken ? 'Check and save' : 'Save'}
          </Button>
        </div>
      </form>
    </Modal>
  )
}
