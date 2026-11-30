import { useState } from 'react'
import { Link } from 'react-router'
import { useAuth } from '../../hooks/useAuth'
import { AUTH_MODES } from '../../utils/authModes'
import { AuthDialog } from '../auth/AuthDialog'

function GuestMenu({ onOpen }) {
  return (
    <>
      <button type="button" onClick={() => onOpen(AUTH_MODES.LOGIN)}>
        Войти
      </button>
      <button type="button" onClick={() => onOpen(AUTH_MODES.REGISTRATION)}>
        Регистрация
      </button>
    </>
  )
}

function UserMenu({ user, onLogout }) {
  return (
    <>
      <Link to="/management/offerings" className="header-link">
        Управление
      </Link>
      <span className="header-user">{user.name}</span>
      <button type="button" onClick={onLogout}>
        Выйти
      </button>
    </>
  )
}

export function Header() {
  const { user, ready, logout } = useAuth()
  const [authMode, setAuthMode] = useState(null)

  return (
    <header className="header">
      <Link to="/" className="header-brand">
        Pumpkin
      </Link>
      <nav className="header-menu">
        {ready && (user ? <UserMenu user={user} onLogout={logout} /> : <GuestMenu onOpen={setAuthMode} />)}
      </nav>
      <AuthDialog mode={authMode} onModeChange={setAuthMode} onClose={() => setAuthMode(null)} />
    </header>
  )
}
