import type { InputHTMLAttributes, ReactNode } from 'react'

type Props = InputHTMLAttributes<HTMLInputElement> & { label: string; hint?: string }

export const inputClass = 'min-h-11 w-full rounded-md border border-line bg-white px-3 hover:border-muted'

export function Label({ text, hint, children }: { text: string; hint?: string; children: ReactNode }) {
  return (
    <label className="block space-y-1.5">
      <span className="block font-medium">{text}</span>
      {children}
      {hint && <span className="block text-sm text-muted">{hint}</span>}
    </label>
  )
}

export default function Field({ label, hint, ...input }: Props) {
  return (
    <Label text={label} hint={hint}>
      <input className={inputClass} {...input} />
    </Label>
  )
}
