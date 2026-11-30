import { useState } from 'react'
import { useAuth } from '../../hooks/useAuth'
import { AUTH_MODES } from '../../utils/authModes'
import { findRole, USER_ROLES } from '../../utils/userRoles'
import { Tabs } from '../common/Tabs'
import { LoginForm } from './LoginForm'
import { RegistrationForm } from './RegistrationForm'

const DEFAULT_ROLE = USER_ROLES[0].id

function ModeSwitch({ question, action, onClick }) {
  return (
    <p className="hint">
      {question}{' '}
      <button type="button" className="link" onClick={onClick}>
        {action}
      </button>
    </p>
  )
}

export function AuthPanel({ mode, onModeChange, onAuthenticated }) {
  const { signIn } = useAuth()
  const [roleId, setRoleId] = useState(DEFAULT_ROLE)

  const authenticate = (user) => {
    signIn(user)
    onAuthenticated?.(user)
  }

  if (mode === AUTH_MODES.LOGIN) {
    return (
      <>
        <LoginForm onAuthenticated={authenticate} />
        <ModeSwitch
          question="Нет аккаунта?"
          action="Зарегистрироваться"
          onClick={() => onModeChange(AUTH_MODES.REGISTRATION)}
        />
      </>
    )
  }

  return (
    <>
      <Tabs tabs={USER_ROLES} activeId={roleId} onChange={setRoleId} />
      <p className="hint">{findRole(roleId).description}</p>
      <RegistrationForm role={roleId} onAuthenticated={authenticate} />
      <ModeSwitch question="Уже есть аккаунт?" action="Войти" onClick={() => onModeChange(AUTH_MODES.LOGIN)} />
    </>
  )
}
