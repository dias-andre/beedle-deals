import type { ReactNode } from 'react'
import BeetleMark from './BeetleMark.tsx'

export default function AuthCard({ title, children }: { title: string; children: ReactNode }) {
  return (
    <main className="flex min-h-screen items-center justify-center p-4">
      <div className="w-full max-w-sm">
        <p className="mb-8 flex items-center gap-3 font-display text-xl font-bold">
          <BeetleMark className="size-10" />
          Beedle Deals
        </p>
        <h1 className="mb-6 text-3xl">{title}</h1>
        <div className="space-y-6">{children}</div>
      </div>
    </main>
  )
}
