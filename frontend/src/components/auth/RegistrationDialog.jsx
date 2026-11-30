import { useState } from 'react'
import { findRole, USER_ROLES } from '../../utils/userRoles'
import { Modal } from '../common/Modal'
import { Tabs } from '../common/Tabs'
import { RegistrationForm } from './RegistrationForm'

const DEFAULT_ROLE = USER_ROLES[0].id

export function RegistrationDialog({ open, onClose }) {
  const [roleId, setRoleId] = useState(DEFAULT_ROLE)
  const [registeredUser, setRegisteredUser] = useState(null)

  const close = () => {
    setRoleId(DEFAULT_ROLE)
    setRegisteredUser(null)
    onClose()
  }

  return (
    <Modal open={open} title="Регистрация" onClose={close}>
      {registeredUser ? (
        <div className="registration-success">
          <p>
            Готово, {registeredUser.name}! Вы зарегистрированы как{' '}
            {findRole(registeredUser.role).label.toLowerCase()}.
          </p>
          <button type="button" onClick={close}>
            Закрыть
          </button>
        </div>
      ) : (
        <>
          <Tabs tabs={USER_ROLES} activeId={roleId} onChange={setRoleId} />
          <p className="hint">{findRole(roleId).description}</p>
          <RegistrationForm role={roleId} onRegistered={setRegisteredUser} />
        </>
      )}
    </Modal>
  )
}
