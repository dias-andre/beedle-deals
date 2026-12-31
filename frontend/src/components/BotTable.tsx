import { Bot as BotIcon, PencilLine, Plus, RefreshCw, Trash2 } from 'lucide-react'
import { useState } from 'react'
import { platformNames, removeBot, updateBot, type Bot } from '../api/bots.ts'
import { errorMessage } from '../api/client.ts'
import BotDialog from './BotDialog.tsx'
import Button from './Button.tsx'
import ConfirmDialog from './ConfirmDialog.tsx'
import IconButton from './IconButton.tsx'
import StatusDot from './StatusDot.tsx'
import { useToast } from './toastContext.ts'

function Row({ bot, onChange }: { bot: Bot; onChange: () => void }) {
  const notify = useToast()
  const [dialog, setDialog] = useState<'edit' | 'remove' | null>(null)
  const [testing, setTesting] = useState(false)

  async function test() {
    setTesting(true)
    try {
      await updateBot(bot.id, {})
      notify(`${bot.name} is working.`)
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
          <BotIcon aria-hidden className="size-5 text-beetle" />
          {bot.name}
        </span>
        {bot.username && <span className="block text-sm text-muted">{bot.username}</span>}
      </td>
      <td className="px-3 py-4">{platformNames[bot.platform]}</td>
      <td className="px-3 py-4 tabular-nums">{bot.lastFour ? `••••${bot.lastFour}` : 'No token'}</td>
      <td className="px-3 py-4">
        <StatusDot working={bot.connected} />
        {bot.problem && <span className="block max-w-72 text-sm whitespace-normal text-alarm">{bot.problem}</span>}
      </td>
      <td className="px-5 py-4">
        <div className="flex justify-end gap-2">
          {bot.lastFour && (
            <IconButton label={`Test the connection of ${bot.name}`} busy={testing} onClick={test}>
              <RefreshCw aria-hidden className="size-4" />
            </IconButton>
          )}
          <IconButton label={`Edit ${bot.name}`} onClick={() => setDialog('edit')}>
            <PencilLine aria-hidden className="size-4" />
          </IconButton>
          <IconButton label={`Remove ${bot.name}`} onClick={() => setDialog('remove')}>
            <Trash2 aria-hidden className="size-4" />
          </IconButton>
        </div>
        {dialog === 'edit' && <BotDialog bot={bot} onSaved={onChange} onClose={() => setDialog(null)} />}
        {dialog === 'remove' && (
          <ConfirmDialog
            title={`Remove ${bot.name}?`}
            description="The bot goes offline and its channels are removed. Deals already sent stay in the history."
            action="Remove bot"
            onConfirm={async () => {
              await removeBot(bot.id)
              notify(`${bot.name} removed.`)
              onChange()
            }}
            onClose={() => setDialog(null)}
          />
        )}
      </td>
    </tr>
  )
}

export default function BotTable({ bots, onChange }: { bots: Bot[]; onChange: () => void }) {
  const [adding, setAdding] = useState(false)

  return (
    <section className="space-y-3">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h2 className="text-xl">Bots</h2>
          <p className="text-muted">Post the deals in your channels.</p>
        </div>
        <Button onClick={() => setAdding(true)}>
          <Plus aria-hidden className="size-5" />
          Add bot
        </Button>
      </div>
      <div className="overflow-x-auto rounded-lg bg-white">
        {bots.length === 0 ? (
          <p className="px-5 py-8 text-center text-muted">No bot yet. Add one to start.</p>
        ) : (
          <table className="w-full text-left whitespace-nowrap">
            <thead className="border-b border-line text-sm text-muted">
              <tr>
                <th className="px-5 py-3 font-medium">Name</th>
                <th className="px-3 py-3 font-medium">Platform</th>
                <th className="px-3 py-3 font-medium">Token</th>
                <th className="px-3 py-3 font-medium">Status</th>
                <th className="px-5 py-3">
                  <span className="sr-only">Actions</span>
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-line">
              {bots.map((bot) => (
                <Row key={bot.id} bot={bot} onChange={onChange} />
              ))}
            </tbody>
          </table>
        )}
      </div>
      {adding && <BotDialog onSaved={onChange} onClose={() => setAdding(false)} />}
    </section>
  )
}
