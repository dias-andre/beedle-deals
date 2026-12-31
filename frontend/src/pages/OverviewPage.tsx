import type { ReactNode } from 'react'
import { Link } from 'react-router'
import { listChannels } from '../api/channels.ts'
import { listDeals } from '../api/deals.ts'
import { getStatus } from '../api/status.ts'
import { listUsers } from '../api/users.ts'
import BotStatusLine from '../components/BotStatusLine.tsx'
import { buttonClass } from '../components/buttonClass.ts'
import DealList, { DealDetails, DealLink } from '../components/DealList.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import PriceTag from '../components/PriceTag.tsx'
import ProductImage from '../components/ProductImage.tsx'
import { useResource } from '../hooks/useResource.ts'

const loadLatestDeals = () => listDeals(0, 5)
const linkClass = 'font-medium text-beetle underline underline-offset-4 hover:text-beetle-dark'

function LatestDeals() {
  const { data, error } = useResource(loadLatestDeals)
  if (error) return <ErrorMessage>{error}</ErrorMessage>
  if (!data) return <Loading />

  const [latest, ...others] = data.items
  if (!latest) {
    return (
      <p>
        No deals sent yet.{' '}
        <Link to="/send-deal" className={linkClass}>
          Send the first one
        </Link>
      </p>
    )
  }
  return (
    <>
      <article className="flex flex-col gap-5 pb-5 sm:flex-row sm:items-center">
        <ProductImage
          src={latest.imageUrl}
          name={latest.productName}
          className="aspect-square w-full max-w-48 shrink-0 rounded-md"
        />
        <div className="space-y-3">
          <h3 className="font-display text-2xl font-bold text-balance">
            <DealLink deal={latest} />
          </h3>
          <PriceTag cents={latest.priceInCents} discount={latest.discountPercent} large />
          <DealDetails deal={latest} />
        </div>
      </article>
      {others.length > 0 && (
        <div className="border-t border-line">
          <DealList deals={others} />
        </div>
      )}
      <Link to="/history" className={`${linkClass} mt-3 inline-block`}>
        {data.total === 1 ? 'See history' : `See all ${data.total} deals`}
      </Link>
    </>
  )
}

interface NameListProps {
  title: string
  to: string
  linkLabel: string
  names: string[] | undefined
  error: string
  empty: ReactNode
}

function NameList({ title, to, linkLabel, names, error, empty }: NameListProps) {
  return (
    <section>
      <h2 className="mb-3 text-xl">{title}</h2>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!names && !error && <Loading />}
      {names?.length === 0 && empty}
      <ul className="space-y-1.5">
        {names?.slice(0, 6).map((name, index) => (
          <li key={`${name}-${index}`} className="truncate">
            {name}
          </li>
        ))}
      </ul>
      <Link to={to} className={`${linkClass} mt-3 inline-block`}>
        {linkLabel}
      </Link>
    </section>
  )
}

export default function OverviewPage() {
  const status = useResource(getStatus)
  const channels = useResource(listChannels)
  const users = useResource(listUsers)

  return (
    <>
      <PageHeader
        title="Overview"
        action={
          <Link to="/send-deal" className={buttonClass()}>
            Send deal
          </Link>
        }
      >
        {status.data && <BotStatusLine status={status.data} />}
        {status.data && !(status.data.bots.total > 0 && status.data.ai.configured) && (
          <Link to="/integrations" className={linkClass}>
            Finish the configuration
          </Link>
        )}
        {status.error && <ErrorMessage>Could not check the bots: {status.error}</ErrorMessage>}
      </PageHeader>
      <div className="grid items-start gap-8 xl:grid-cols-[minmax(0,1fr)_14rem] xl:gap-10">
        <section className="rounded-lg bg-white p-5 sm:p-6">
          <h2 className="mb-4 text-xl">Latest deals</h2>
          <LatestDeals />
        </section>
        <div className="grid gap-8 sm:grid-cols-2 xl:grid-cols-1 xl:pt-6">
          <NameList
            title="Channels"
            to="/channels"
            linkLabel="Manage channels"
            names={channels.data?.map((channel) => `#${channel.name} (${channel.botName})`)}
            error={channels.error}
            empty={<p className="text-muted">Run /add-channel (on Telegram, /add_channel) in a channel to register it.</p>}
          />
          <NameList
            title="Users"
            to="/users"
            linkLabel="Manage users"
            names={users.data?.map((user) => user.username)}
            error={users.error}
            empty={null}
          />
        </div>
      </div>
    </>
  )
}
