import { useState } from 'react'
import { Link } from 'react-router'
import { RegistrationDialog } from '../auth/RegistrationDialog'

export function Header() {
  const [registrationOpen, setRegistrationOpen] = useState(false)

  return (
    <header className="header">
      <Link to="/" className="header-brand">
        Pumpkin
      </Link>
      <nav className="header-menu">
        <Link to="/management/offerings" className="header-link">
          Управление
        </Link>
        <button type="button" onClick={() => setRegistrationOpen(true)}>
          Регистрация
        </button>
      </nav>
      <RegistrationDialog open={registrationOpen} onClose={() => setRegistrationOpen(false)} />
    </header>
  )
}
