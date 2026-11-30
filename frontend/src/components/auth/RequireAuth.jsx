import { useState } from 'react'
import { Link } from 'react-router'
import { useAuth } from '../../hooks/useAuth'
import { AUTH_MODES, AUTH_TITLES } from '../../utils/authModes'
import { AuthPanel } from './AuthPanel'

export function RequireAuth({ children }) {
  const { user, ready } = useAuth()
  const [mode, setMode] = useState(AUTH_MODES.LOGIN)

  if (!ready) return <p className="auth-gate">Загрузка…</p>
  if (user) return children

  return (
    <div className="auth-gate">
      <section className="card auth-card">
        <Link to="/" className="header-brand">
          Pumpkin
        </Link>
        <h1>{AUTH_TITLES[mode]}</h1>
        <p className="hint">Панель управления доступна только зарегистрированным пользователям.</p>
        <AuthPanel mode={mode} onModeChange={setMode} />
      </section>
    </div>
  )
}
