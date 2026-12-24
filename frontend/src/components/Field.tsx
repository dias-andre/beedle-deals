import type { InputHTMLAttributes } from 'react'

type Props = InputHTMLAttributes<HTMLInputElement> & { label: string }

export const inputClass = 'w-full rounded border border-gray-300 px-3 py-2'

export default function Field({ label, ...input }: Props) {
  return (
    <label className="block space-y-1">
      <span className="text-sm font-medium">{label}</span>
      <input className={inputClass} {...input} />
    </label>
  )
}
