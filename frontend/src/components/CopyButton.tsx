import { Check, Copy } from 'lucide-react'
import { useState } from 'react'
import Button from './Button.tsx'

export default function CopyButton({ text, label }: { text: string; label: string }) {
  const [result, setResult] = useState<'idle' | 'copied' | 'failed'>('idle')

  async function handleCopy() {
    try {
      await navigator.clipboard.writeText(text)
      setResult('copied')
    } catch {
      setResult('failed')
    }
  }

  return (
    <div className="flex flex-wrap items-center gap-3">
      <Button type="button" variant="secondary" onClick={handleCopy}>
        {result === 'copied' ? <Check aria-hidden className="size-4" /> : <Copy aria-hidden className="size-4" />}
        {label}
      </Button>
      <span role="status" className="text-sm text-muted">
        {result === 'copied' && 'Copied'}
        {result === 'failed' && 'Could not copy. Select the text and copy it yourself.'}
      </span>
    </div>
  )
}
