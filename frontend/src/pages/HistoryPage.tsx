import { useCallback, useState } from 'react'
import { Link } from 'react-router'
import { listDeals, type SentDeal } from '../api/deals.ts'
import Button from '../components/Button.tsx'
import { buttonClass } from '../components/buttonClass.ts'
import DealList from '../components/DealList.tsx'
import { ErrorMessage, Loading } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import SendAgainDialog from '../components/SendAgainDialog.tsx'
import { useResource } from '../hooks/useResource.ts'

const PAGE_SIZE = 20

export default function HistoryPage() {
  const [page, setPage] = useState(0)
  const load = useCallback(() => listDeals(page, PAGE_SIZE), [page])
  const { data, error, reload } = useResource(load)
  const [sending, setSending] = useState<SentDeal | null>(null)

  const first = data ? data.page * PAGE_SIZE + 1 : 0
  const last = data ? data.page * PAGE_SIZE + data.items.length : 0

  function goTo(next: number) {
    setPage(next)
    window.scrollTo({ top: 0 })
  }

  return (
    <>
      <PageHeader title="History">
        <p className="text-muted">Every deal your bots posted, most recent first.</p>
      </PageHeader>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!data && !error && <Loading />}
      {data?.total === 0 && (
        <div className="space-y-4">
          <p>No deals sent yet. They show up here as soon as a channel accepts them.</p>
          <Link to="/send-deal" className={buttonClass()}>
            Send deal
          </Link>
        </div>
      )}
      {data && data.total > 0 && (
        <>
          <section className="rounded-lg bg-white px-5 py-2 sm:px-6">
            <DealList deals={data.items} onSendAgain={setSending} />
          </section>
          <nav aria-label="History pages" className="mt-5 flex flex-wrap items-center justify-between gap-4">
            <p className="text-muted tabular-nums">
              {first} to {last} of {data.total}
            </p>
            <div className="flex gap-3">
              <Button variant="secondary" disabled={page === 0} onClick={() => goTo(page - 1)}>
                Newer
              </Button>
              <Button variant="secondary" disabled={last >= data.total} onClick={() => goTo(page + 1)}>
                Older
              </Button>
            </div>
          </nav>
        </>
      )}
      {sending && <SendAgainDialog deal={sending} onSent={reload} onClose={() => setSending(null)} />}
    </>
  )
}
