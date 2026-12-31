import { useState } from 'react'
import { errorMessage } from '../api/client.ts'
import Button from './Button.tsx'
import { ErrorMessage } from './Message.tsx'
import Modal from './Modal.tsx'

interface Props {
  title: string
  description: string
  action: string
  onConfirm: () => Promise<void>
  onClose: () => void
}

/** Rendered only while open. Closes by itself when `onConfirm` succeeds. */
export default function ConfirmDialog({ title, description, action, onConfirm, onClose }: Props) {
  const [error, setError] = useState('')
  const [working, setWorking] = useState(false)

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
    <Modal title={title} onClose={onClose}>
      <p className="text-muted">{description}</p>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      <div className="mt-6 flex justify-end gap-3">
        <Button variant="secondary" onClick={onClose}>
          Cancel
        </Button>
        <Button variant="danger" disabled={working} onClick={handleConfirm}>
          {action}
        </Button>
      </div>
    </Modal>
  )
}
