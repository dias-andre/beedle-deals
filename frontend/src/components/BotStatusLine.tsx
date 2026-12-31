import { describeBots, type SystemStatus } from '../api/status.ts'

export default function BotStatusLine({ status }: { status: SystemStatus }) {
  const online = status.bots.connected > 0
  return (
    <p className="flex items-start gap-2.5">
      <span
        aria-hidden
        className={`mt-1.5 size-3 shrink-0 rounded-full ${online ? 'bg-beetle' : 'border-2 border-alarm'}`}
      />
      {describeBots(status)}
    </p>
  )
}
