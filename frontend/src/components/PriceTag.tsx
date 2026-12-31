import { formatPrice } from '../format.ts'

interface Props {
  cents: number
  discount: number
  large?: boolean
}

/** A paper price tag: pointed on the left, with the hole for the string. */
export default function PriceTag({ cents, discount, large = false }: Props) {
  return (
    <span
      className={`relative inline-flex shrink-0 items-baseline gap-2 bg-tag font-display whitespace-nowrap text-ink [clip-path:polygon(0_50%,1.1em_0,100%_0,100%_100%,1.1em_100%)] ${
        large ? 'py-2 pr-4 pl-10 text-3xl' : 'py-1 pr-3 pl-8 text-lg'
      }`}
    >
      <span aria-hidden className="absolute top-1/2 left-[0.7em] size-[0.35em] -translate-y-1/2 rounded-full bg-white" />
      <span className="font-extrabold tabular-nums">{formatPrice(cents)}</span>
      {discount > 0 && <span className="text-[0.78em] font-semibold tabular-nums">{discount}% off</span>}
    </span>
  )
}
