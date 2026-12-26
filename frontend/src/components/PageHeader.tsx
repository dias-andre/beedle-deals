import type { ReactNode } from 'react'

interface Props {
  title: string
  children?: ReactNode
  action?: ReactNode
}

export default function PageHeader({ title, children, action }: Props) {
  return (
    <header className="mb-8 flex flex-wrap items-end justify-between gap-4">
      <div className="max-w-prose space-y-2">
        <h1 className="text-4xl">{title}</h1>
        {children}
      </div>
      {action}
    </header>
  )
}
