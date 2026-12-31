import { ExternalLink } from 'lucide-react'
import type { ReactNode } from 'react'

export default function Outside({ href, children }: { href: string; children: ReactNode }) {
  return (
    <a
      href={href}
      target="_blank"
      rel="noreferrer"
      className="font-medium text-beetle underline underline-offset-4 hover:text-beetle-dark"
    >
      {children}
      <ExternalLink aria-hidden className="ml-1 inline size-3.5" />
    </a>
  )
}
