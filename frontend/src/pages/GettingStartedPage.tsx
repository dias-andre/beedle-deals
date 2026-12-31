import { useState } from 'react'
import { Link } from 'react-router'
import { isWorking, listIntegrations, providers } from '../api/integrations.ts'
import Button from '../components/Button.tsx'
import { buttonClass } from '../components/buttonClass.ts'
import IntegrationTable from '../components/IntegrationTable.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

/** Shown after the first user is created: one integration at a time, then what to do next. */
export default function GettingStartedPage() {
  const { data: integrations, error, reload } = useResource(listIntegrations)
  const [step, setStep] = useState(0)
  const integration = integrations?.[step]

  return (
    <div className="max-w-4xl">
      <PageHeader title="Getting started">
        {integrations && (
          <p className="text-muted">
            {integration
              ? `Step ${step + 1} of ${integrations.length}. You can skip it and come back later in Integrations.`
              : 'Two last things, whenever you want.'}
          </p>
        )}
      </PageHeader>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!integrations && !error && <Loading />}
      {integration && (
        <div className="space-y-6">
          <IntegrationTable
            key={integration.provider}
            group={providers[integration.provider].group}
            integrations={[integration]}
            onChange={reload}
          />
          <Button variant={isWorking(integration) ? 'primary' : 'secondary'} onClick={() => setStep(step + 1)}>
            {isWorking(integration) ? 'Continue' : 'Skip for now'}
          </Button>
        </div>
      )}
      {integrations && !integration && (
        <div className="space-y-8">
          <section className="space-y-2">
            <h2 className="text-xl">Choose where to post</h2>
            <p>
              In your Discord server, open the channel that will receive the deals and run <strong>/add-channel</strong>.
            </p>
          </section>
          <section className="space-y-3">
            <h2 className="text-xl">Connect another system</h2>
            <p>If a program will send deals for you, create an API key for it. To send them by hand, you do not need one.</p>
            <Link to="/api-keys" className={buttonClass('secondary')}>
              Create API key
            </Link>
          </section>
          <Link to="/" className={buttonClass()}>
            Go to the overview
          </Link>
        </div>
      )}
    </div>
  )
}
