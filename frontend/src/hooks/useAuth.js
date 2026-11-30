import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { fetchCurrentUser, hasSession, logoutUser } from '../api/usersApi'

export const AuthContext = createContext(null)

export const useAuth = () => useContext(AuthContext)

export function useAuthState() {
  const [user, setUser] = useState(null)
  const [ready, setReady] = useState(() => !hasSession())

  useEffect(() => {
    if (!hasSession()) return
    fetchCurrentUser()
      .then(setUser, logoutUser)
      .finally(() => setReady(true))
  }, [])

  const logout = useCallback(() => {
    logoutUser()
    setUser(null)
  }, [])

  return useMemo(() => ({ user, ready, signIn: setUser, logout }), [user, ready, logout])
}
