import { useState } from 'react'
import { providers, removeIntegration, type Integration } from '../api/integrations.ts'
import { formatDate } from '../format.ts'
import Button from './Button.tsx'
import ConfirmDialog from './ConfirmDialog.tsx'

const groups = ['AI', 'Bots'] as const

/** The tokens saved in the database, by kind of service. */
export default function StoredKeys({ integrations, onChange }: { integrations: Integration[]; onChange: () => void }) {
  const [removing, setRemoving] = useState<Integration | null>(null)

  return (
    <div className="space-y-8">
      {groups.map((group) => {
        const saved = integrations.filter((item) => item.stored && providers[item.provider].group === group)
        return (
          <section key={group} className="space-y-3">
            <h2 className="text-xl">{group} keys</h2>
            {saved.length === 0 ? (
              <p className="text-muted">No key saved yet.</p>
            ) : (
              <div className="overflow-x-auto rounded-lg bg-white px-5 sm:px-6">
                <table className="w-full text-left whitespace-nowrap">
                  <thead className="text-sm text-muted">
                    <tr>
                      <th className="py-3 pr-4 font-medium">Service</th>
                      <th className="py-3 pr-4 font-medium">Key</th>
                      <th className="py-3 pr-4 font-medium">Updated</th>
                      <th className="py-3 pr-4 font-medium">Status</th>
                      <th className="py-3">
                        <span className="sr-only">Actions</span>
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-line border-t border-line">
                    {saved.map((item) => (
                      <tr key={item.provider}>
                        <td className="py-4 pr-4 font-semibold">{providers[item.provider].name}</td>
                        <td className="py-4 pr-4 font-mono">••••{item.stored?.lastFour}</td>
                        <td className="py-4 pr-4">{item.stored && formatDate(item.stored.updatedAt)}</td>
                        <td className={`py-4 pr-4 ${item.problem ? 'text-alarm' : ''}`} title={item.problem ?? undefined}>
                          {item.problem ? 'Not working' : 'Working'}
                        </td>
                        <td className="py-4 text-right">
                          <Button
                            variant="secondary"
                            aria-label={`Remove the ${providers[item.provider].name} key`}
                            onClick={() => setRemoving(item)}
                          >
                            Remove
                          </Button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>
        )
      })}
      {removing && (
        <ConfirmDialog
          title={`Remove the ${providers[removing.provider].name} token?`}
          description={`${providers[removing.provider].consequence} If the server configuration has one, it is used instead.`}
          action="Remove"
          onConfirm={async () => {
            await removeIntegration(removing.provider)
            onChange()
          }}
          onClose={() => setRemoving(null)}
        />
      )}
    </div>
  )
}
