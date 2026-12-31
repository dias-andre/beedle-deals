import { LoaderCircle } from 'lucide-react'
import type { ReactNode } from 'react'
import Button from './Button.tsx'

interface Props {
  label: string
  busy?: boolean
  onClick: () => void
  children: ReactNode
}

export default function IconButton({ label, busy, onClick, children }: Props) {
  return (
    <Button type="button" variant="secondary" aria-label={label} title={label} disabled={busy} onClick={onClick}>
      {busy ? <LoaderCircle aria-hidden className="size-4 animate-spin" /> : children}
    </Button>
  )
}
