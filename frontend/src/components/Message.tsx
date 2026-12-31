import { CircleCheck, LoaderCircle, TriangleAlert } from 'lucide-react'
import type { ReactNode } from 'react'

export function ErrorMessage({ children }: { children: ReactNode }) {
  return (
    <p role="alert" className="flex items-start gap-2 font-medium text-alarm">
      <TriangleAlert aria-hidden className="mt-0.5 size-5 shrink-0" />
      {children}
    </p>
  )
}

export function SuccessMessage({ children }: { children: ReactNode }) {
  return (
    <p role="status" className="flex items-start gap-2 font-medium text-beetle">
      <CircleCheck aria-hidden className="mt-0.5 size-5 shrink-0" />
      {children}
    </p>
  )
}

export function Loading() {
  return (
    <p className="flex items-center gap-2 text-muted">
      <LoaderCircle aria-hidden className="size-5 animate-spin" />
      Loading…
    </p>
  )
}
