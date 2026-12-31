import { listBots } from '../api/bots.ts'
import { listIntegrations } from '../api/integrations.ts'
import BotTable from '../components/BotTable.tsx'
import IntegrationTable from '../components/IntegrationTable.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

export default function IntegrationsPage() {
  const bots = useResource(listBots)
  const ai = useResource(listIntegrations)

  return (
    <>
      <PageHeader title="Integrations">
        <p className="text-muted">The services Beedle needs to write and post the deals.</p>
      </PageHeader>
      <div className="space-y-10">
        {bots.error && <ErrorMessage>{bots.error}</ErrorMessage>}
        {!bots.data && !bots.error && <Loading />}
        {bots.data && <BotTable bots={bots.data} onChange={bots.reload} />}
        {ai.error && <ErrorMessage>{ai.error}</ErrorMessage>}
        {ai.data && <IntegrationTable integrations={ai.data} onChange={ai.reload} />}
      </div>
    </>
  )
}
