import { useEffect, useState } from 'react'
import { Navigate, Outlet } from 'react-router'
import { getCurrentUser, type CurrentUser } from '../api/auth.ts'
import { ApiError, SESSION_EXPIRED } from '../api/client.ts'

type Session = 'checking' | 'anonymous' | 'error' | CurrentUser

export default function RequireAuth() {
  const [session, setSession] = useState<Session>('checking')

  useEffect(() => {
    const expire = () => setSession('anonymous')
    window.addEventListener(SESSION_EXPIRED, expire)
    getCurrentUser()
      .then(setSession)
      .catch((error) => setSession(error instanceof ApiError && error.status === 401 ? 'anonymous' : 'error'))
    return () => window.removeEventListener(SESSION_EXPIRED, expire)
  }, [])

  if (session === 'checking') return <p className="p-4">Loading…</p>
  if (session === 'anonymous') return <Navigate to="/login" replace />
  if (session === 'error') {
    return (
      <p role="alert" className="p-4">
        Could not reach the server. Check that the API is running and reload the page.
      </p>
    )
  }
  return <Outlet context={session} />
}
