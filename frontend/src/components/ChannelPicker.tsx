import type { Channel } from '../api/channels.ts'

interface Props {
  channels: Channel[]
  selected: string[]
  onChange: (selected: string[]) => void
}

/** Chooses where a deal goes, with the channels grouped by bot. */
export default function ChannelPicker({ channels, selected, onChange }: Props) {
  const bots = [...new Map(channels.map((channel) => [channel.botId, channel.botName]))]

  function toggle(id: string) {
    onChange(selected.includes(id) ? selected.filter((other) => other !== id) : [...selected, id])
  }

  return (
    <fieldset className="space-y-3">
      <legend className="mb-1.5 font-medium">Send to</legend>
      {channels.length === 0 && (
        <p className="text-sm text-muted">No channels yet. Run /add-channel (on Telegram, /add_channel) in a channel to register it.</p>
      )}
      {bots.map(([botId, botName]) => (
        <div key={botId} className="space-y-1.5">
          <p className="text-sm text-muted">{botName}</p>
          <div className="flex flex-wrap gap-2">
            {channels
              .filter((channel) => channel.botId === botId)
              .map((channel) => (
                <label
                  key={channel.id}
                  className="flex min-h-11 cursor-pointer items-center gap-2 rounded-md border border-line bg-white px-3 hover:border-muted has-checked:border-beetle has-checked:bg-beetle/10"
                >
                  <input
                    type="checkbox"
                    className="size-4 accent-beetle"
                    checked={selected.includes(channel.id)}
                    onChange={() => toggle(channel.id)}
                  />
                  #{channel.name}
                </label>
              ))}
          </div>
        </div>
      ))}
    </fieldset>
  )
}
