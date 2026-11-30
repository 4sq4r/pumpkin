import { AuthContext, useAuthState } from '../../hooks/useAuth'

export function AuthProvider({ children }) {
  return <AuthContext value={useAuthState()}>{children}</AuthContext>
}
