import { Eye, EyeOff } from 'lucide-react'
import { useState } from 'react'
import Button from './Button.tsx'
import { inputClass, Label } from './Field.tsx'

/** A field for a token, hidden until the person asks to see it. */
export default function SecretInput({
  label,
  value,
  onChange,
}: {
  label: string
  value: string
  onChange: (value: string) => void
}) {
  const [visible, setVisible] = useState(false)
  return (
    <Label text={label} hint="Checked before it is saved. For safety, it is never shown again.">
      <span className="flex gap-2">
        <input
          className={inputClass}
          type={visible ? 'text' : 'password'}
          autoComplete="off"
          spellCheck={false}
          value={value}
          onChange={(event) => onChange(event.target.value)}
          required
        />
        <Button
          type="button"
          variant="secondary"
          aria-label={visible ? 'Hide token' : 'Show token'}
          onClick={() => setVisible(!visible)}
        >
          {visible ? <EyeOff aria-hidden className="size-5" /> : <Eye aria-hidden className="size-5" />}
        </Button>
      </span>
    </Label>
  )
}
