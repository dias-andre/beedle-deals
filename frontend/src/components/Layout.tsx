import { useState } from 'react'
import { NavLink, Outlet, useNavigate } from 'react-router'
import { logout } from '../api/auth.ts'

const links = [
  { to: '/send-deal', label: 'Send deal' },
  { to: '/channels', label: 'Channels' },
  { to: '/history', label: 'History' },
]

export default function Layout() {
  const navigate = useNavigate()
  const [error, setError] = useState('')

  async function handleLogout() {
    try {
      await logout()
      navigate('/login', { replace: true })
    } catch {
      setError('Could not log out. Try again.')
    }
  }

  return (
    <div className="min-h-screen">
      <header className="flex flex-wrap items-center gap-4 border-b border-gray-200 px-4 py-3">
        <span className="font-semibold">Beedle Deals</span>
        <nav className="flex gap-4">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} className={({ isActive }) => (isActive ? 'underline' : '')}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        <button className="ml-auto" onClick={handleLogout}>
          Log out
        </button>
      </header>
      {error && <p role="alert" className="px-4 pt-3 text-red-600">{error}</p>}
      <main className="mx-auto max-w-2xl space-y-4 p-4">
        <Outlet />
      </main>
    </div>
  )
}
