import { useEffect, useState } from 'react'
import { Navigate, Outlet } from 'react-router'
import { getCurrentUser } from '../api/auth.ts'
import { ApiError } from '../api/client.ts'

type Status = 'checking' | 'authenticated' | 'anonymous' | 'error'

export default function RequireAuth() {
  const [status, setStatus] = useState<Status>('checking')

  useEffect(() => {
    getCurrentUser()
      .then(() => setStatus('authenticated'))
      .catch((error) => setStatus(error instanceof ApiError && error.status === 401 ? 'anonymous' : 'error'))
  }, [])

  if (status === 'checking') return <p className="p-4">Loading…</p>
  if (status === 'anonymous') return <Navigate to="/login" replace />
  if (status === 'error') return <p role="alert" className="p-4">Could not reach the server.</p>
  return <Outlet />
}
