import type { DeliveryResult } from '../api/deals.ts'
import { ErrorMessage, SuccessMessage } from './Message.tsx'

export default function DeliveryResults({ results }: { results: DeliveryResult[] }) {
  return (
    <ul className="space-y-1">
      {results.map((result) => (
        <li key={result.channelId}>
          {result.sent ? (
            <SuccessMessage>
              Sent to #{result.channelName} with {result.botName}
            </SuccessMessage>
          ) : (
            <ErrorMessage>
              #{result.channelName} with {result.botName}: {result.error}
            </ErrorMessage>
          )}
        </li>
      ))}
    </ul>
  )
}
