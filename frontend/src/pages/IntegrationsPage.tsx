import { groups, listIntegrations } from '../api/integrations.ts'
import IntegrationTable from '../components/IntegrationTable.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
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
        <div className="space-y-10">
          {groups.map((group) => (
            <IntegrationTable key={group} group={group} integrations={integrations} onChange={reload} />
          ))}
        </div>
      )}
    </>
  )
}
