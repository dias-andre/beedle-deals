export default function StatusDot({ working }: { working: boolean }) {
  return (
    <span className="inline-flex items-center gap-2">
      <span aria-hidden className={`size-2.5 rounded-full ${working ? 'bg-beetle' : 'border-2 border-alarm'}`} />
      {working ? 'Working' : 'Not working'}
    </span>
  )
}
