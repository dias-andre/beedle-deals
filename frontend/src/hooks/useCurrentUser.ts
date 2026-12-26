import { useOutletContext } from 'react-router'
import type { CurrentUser } from '../api/auth.ts'

/** Available in every screen behind RequireAuth. */
export function useCurrentUser() {
  return useOutletContext<CurrentUser>()
}
