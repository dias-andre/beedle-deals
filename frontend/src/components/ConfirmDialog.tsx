import { useEffect, useRef, useState } from 'react'
import { errorMessage } from '../api/client.ts'
import Button from './Button.tsx'
import { ErrorMessage } from './Message.tsx'

interface Props {
  title: string
  description: string
  action: string
  onConfirm: () => Promise<void>
  onClose: () => void
}

/** Rendered only while open. Closes by itself when `onConfirm` succeeds. */
export default function ConfirmDialog({ title, description, action, onConfirm, onClose }: Props) {
  const dialog = useRef<HTMLDialogElement>(null)
  const [error, setError] = useState('')
  const [working, setWorking] = useState(false)

  useEffect(() => {
    if (!dialog.current?.open) dialog.current?.showModal()
  }, [])

  async function handleConfirm() {
    setWorking(true)
    setError('')
    try {
      await onConfirm()
      onClose()
    } catch (failure) {
      setError(errorMessage(failure))
      setWorking(false)
    }
  }

  return (
    <dialog
      ref={dialog}
      onClose={onClose}
      aria-labelledby="confirm-title"
      className="m-auto w-full max-w-md rounded-lg p-6 text-ink backdrop:bg-ink/50"
    >
      <h2 id="confirm-title" className="text-xl">
        {title}
      </h2>
      <p className="mt-2 text-muted">{description}</p>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      <div className="mt-6 flex justify-end gap-3">
        <Button variant="secondary" onClick={() => dialog.current?.close()}>
          Cancel
        </Button>
        <Button variant="danger" disabled={working} onClick={handleConfirm}>
          {action}
        </Button>
      </div>
    </dialog>
  )
}
