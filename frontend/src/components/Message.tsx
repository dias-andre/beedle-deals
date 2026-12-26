import type { ReactNode } from 'react'

export function ErrorMessage({ children }: { children: ReactNode }) {
  return (
    <p role="alert" className="font-medium text-alarm">
      {children}
    </p>
  )
}

export function SuccessMessage({ children }: { children: ReactNode }) {
  return (
    <p role="status" className="font-medium text-beetle">
      {children}
    </p>
  )
}

export function Loading() {
  return <p className="text-muted">Loading…</p>
}
