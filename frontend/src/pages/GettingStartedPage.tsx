import { useState } from 'react'
import { Link } from 'react-router'
import { listBots } from '../api/bots.ts'
import { isWorking, listIntegrations } from '../api/integrations.ts'
import BotTable from '../components/BotTable.tsx'
import Button from '../components/Button.tsx'
import { buttonClass } from '../components/buttonClass.ts'
import IntegrationTable from '../components/IntegrationTable.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

/** Shown after the first user is created: one integration at a time, then what to do next. */
export default function GettingStartedPage() {
  const bots = useResource(listBots)
  const ai = useResource(listIntegrations)
  const [step, setStep] = useState(0)
  const loaded = bots.data && ai.data
  const error = bots.error || ai.error
  const done = step === 0 ? bots.data?.some((bot) => bot.connected) : ai.data?.some(isWorking)

  return (
    <div className="max-w-4xl">
      <PageHeader title="Getting started">
        {loaded && (
          <p className="text-muted">
            {step < 2
              ? `Step ${step + 1} of 2. You can skip it and come back later in Integrations.`
              : 'Two last things, whenever you want.'}
          </p>
        )}
      </PageHeader>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!loaded && !error && <Loading />}
      {loaded && step < 2 && (
        <div className="space-y-6">
          {step === 0 ? (
            <BotTable bots={bots.data!} onChange={bots.reload} />
          ) : (
            <IntegrationTable integrations={ai.data!} onChange={ai.reload} />
          )}
          <Button variant={done ? 'primary' : 'secondary'} onClick={() => setStep(step + 1)}>
            {done ? 'Continue' : 'Skip for now'}
          </Button>
        </div>
      )}
      {loaded && step === 2 && (
        <div className="space-y-8">
          <section className="space-y-2">
            <h2 className="text-xl">Choose where to post</h2>
            <p>
              In each channel that will receive deals, run <strong>/add-channel</strong> (on Telegram, <strong>/add_channel</strong>). The channel is registered for the bot that
              answers the command.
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
