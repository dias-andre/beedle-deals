import { listIntegrations } from '../api/integrations.ts'
import IntegrationCard from '../components/IntegrationCard.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import StoredKeys from '../components/StoredKeys.tsx'
import { useResource } from '../hooks/useResource.ts'

export default function IntegrationsPage() {
  const { data: integrations, error, reload } = useResource(listIntegrations)

  return (
    <>
      <PageHeader title="Integrations">
        <p className="text-muted">The services Beedle needs to write and post the deals.</p>
      </PageHeader>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!integrations && !error && <Loading />}
      {integrations && (
        <div className="space-y-12">
          <StoredKeys integrations={integrations} onChange={reload} />
          <div className="grid items-start gap-6 xl:grid-cols-2">
            {integrations.map((integration) => (
              <IntegrationCard key={integration.provider} integration={integration} onChange={reload} />
            ))}
          </div>
        </div>
      )}
    </>
  )
}
