import { Trash2 } from 'lucide-react'
import { useState } from 'react'
import { deleteChannel, listChannels, type Channel } from '../api/channels.ts'
import Button from '../components/Button.tsx'
import ConfirmDialog from '../components/ConfirmDialog.tsx'
import CopyButton from '../components/CopyButton.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { formatDate } from '../format.ts'
import { useResource } from '../hooks/useResource.ts'

export default function ChannelsPage() {
  const { data: channels, error, reload } = useResource(listChannels)
  const [removing, setRemoving] = useState<Channel | null>(null)

  return (
    <>
      <PageHeader title="Channels">
        <p className="text-muted">
          Where your bots can post. To register a channel, run <strong className="text-ink">/add-channel</strong> (on Telegram, <strong className="text-ink">/add_channel</strong>) inside it.
        </p>
      </PageHeader>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!channels && !error && <Loading />}
      {channels?.length === 0 && <p>No channels registered yet.</p>}
      {channels && channels.length > 0 && (
        <ul className="divide-y divide-line rounded-lg bg-white px-5 sm:px-6">
          {channels.map((channel) => (
            <li key={channel.id} className="flex flex-wrap items-center justify-between gap-3 py-4">
              <div className="min-w-0">
                <p className="text-lg font-semibold break-words">#{channel.name}</p>
                <p className="text-sm text-muted">
                  {channel.botName}, ID {channel.externalId}, registered on {formatDate(channel.registeredAt)}
                </p>
              </div>
              <div className="flex flex-wrap items-center gap-3">
                <CopyButton text={channel.id} label="Copy API ID" />
                <Button
                  variant="secondary"
                  aria-label={`Remove channel ${channel.name}`}
                  onClick={() => setRemoving(channel)}
                >
                  <Trash2 aria-hidden className="size-4" />
                  Remove
                </Button>
              </div>
            </li>
          ))}
        </ul>
      )}
      {removing && (
        <ConfirmDialog
          title={`Remove #${removing.name}?`}
          description="This bot stops posting there. Deals already sent stay in the history, and you can register the channel again later."
          action="Remove channel"
          onConfirm={async () => {
            await deleteChannel(removing.id)
            reload()
          }}
          onClose={() => setRemoving(null)}
        />
      )}
    </>
  )
}
