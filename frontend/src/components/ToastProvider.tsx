import { CircleCheck, TriangleAlert, X } from 'lucide-react'
import { useCallback, useRef, useState, type ReactNode } from 'react'
import { ToastContext, type Notify } from './toastContext.ts'

interface Toast {
  id: number
  message: string
  kind: 'success' | 'error'
}

export default function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([])
  const nextId = useRef(0)

  const dismiss = useCallback((id: number) => setToasts((all) => all.filter((toast) => toast.id !== id)), [])
  const notify = useCallback<Notify>(
    (message, kind = 'success') => {
      const id = nextId.current++
      setToasts((all) => [...all, { id, message, kind }])
      // An error stays until it is read and closed.
      if (kind === 'success') setTimeout(() => dismiss(id), 5000)
    },
    [dismiss],
  )

  return (
    <ToastContext value={notify}>
      {children}
      <div aria-live="polite" className="fixed right-4 bottom-4 left-4 z-10 flex flex-col items-end gap-2">
        {toasts.map((toast) => (
          <div
            key={toast.id}
            className="flex max-w-sm items-start gap-3 rounded-lg bg-ink py-2 pr-2 pl-4 text-white motion-safe:animate-appear"
          >
            {toast.kind === 'success' ? (
              <CircleCheck aria-hidden className="mt-2 size-5 shrink-0" />
            ) : (
              <TriangleAlert aria-hidden className="mt-2 size-5 shrink-0 text-tag" />
            )}
            <p className="py-1.5">{toast.message}</p>
            <button aria-label="Close message" className="grid size-9 shrink-0 place-items-center" onClick={() => dismiss(toast.id)}>
              <X aria-hidden className="size-4" />
            </button>
          </div>
        ))}
      </div>
    </ToastContext>
  )
}
