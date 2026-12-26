import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router'
import { logout } from '../api/auth.ts'
import { errorMessage } from '../api/client.ts'
import { useCurrentUser } from '../hooks/useCurrentUser.ts'
import BeetleMark from './BeetleMark.tsx'
import Button from './Button.tsx'
import { ErrorMessage } from './Message.tsx'

const links = [
  { to: '/', label: 'Overview' },
  { to: '/send-deal', label: 'Send deal' },
  { to: '/history', label: 'History' },
  { to: '/channels', label: 'Channels' },
  { to: '/integrations', label: 'Integrations' },
  { to: '/api-keys', label: 'API keys' },
  { to: '/users', label: 'Users' },
  { to: '/settings', label: 'Settings' },
]

export default function Layout() {
  const navigate = useNavigate()
  const user = useCurrentUser()
  const [menuOpen, setMenuOpen] = useState(false)
  const [error, setError] = useState('')

  async function handleLogout() {
    try {
      await logout()
      navigate('/login', { replace: true })
    } catch (failure) {
      setError(errorMessage(failure))
    }
  }

  return (
    <div className="mx-auto min-h-screen max-w-7xl lg:grid lg:grid-cols-[15rem_minmax(0,1fr)]">
      <div className="flex flex-col p-4 lg:sticky lg:top-0 lg:h-screen lg:py-8">
        <div className="flex items-center justify-between">
          <Link to="/" className="flex items-center gap-3 font-display text-lg font-bold lg:px-3">
            <BeetleMark className="size-9" />
            Beedle Deals
          </Link>
          <Button
            variant="secondary"
            className="lg:hidden"
            aria-expanded={menuOpen}
            aria-controls="menu"
            onClick={() => setMenuOpen(!menuOpen)}
          >
            Menu
          </Button>
        </div>
        <div id="menu" className={`${menuOpen ? 'flex' : 'hidden'} mt-4 flex-1 flex-col lg:mt-8 lg:flex`}>
          <nav className="flex flex-col gap-1">
            {links.map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                onClick={() => setMenuOpen(false)}
                className={({ isActive }) =>
                  `rounded-md px-3 py-2.5 font-medium ${isActive ? 'bg-beetle text-white' : 'hover:bg-line/60'}`
                }
              >
                {link.label}
              </NavLink>
            ))}
          </nav>
          <div className="mt-6 flex items-center justify-between gap-2 px-3 lg:mt-auto">
            <span className="truncate font-medium">{user.username}</span>
            <button className="min-h-11 shrink-0 text-muted underline hover:text-ink" onClick={handleLogout}>
              Log out
            </button>
          </div>
          {error && <ErrorMessage>{error}</ErrorMessage>}
        </div>
      </div>
      <main className="min-w-0 p-4 pb-16 lg:px-8 lg:py-10">
        <Outlet context={user} />
      </main>
    </div>
  )
}
