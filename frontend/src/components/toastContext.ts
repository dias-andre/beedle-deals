import { createContext, useContext } from 'react'

export type Notify = (message: string, kind?: 'success' | 'error') => void

export const ToastContext = createContext<Notify>(() => {})

/** Tells the result of an action without moving the screen around. */
export const useToast = () => useContext(ToastContext)
