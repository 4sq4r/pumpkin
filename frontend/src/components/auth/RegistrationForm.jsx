import { useState } from 'react'
import { registerUser } from '../../api/usersApi'
import { useAction } from '../../hooks/useAction'
import { ErrorMessage } from '../common/ErrorMessage'
import { FormField } from '../common/FormField'

const EMPTY_USER = { name: '', email: '', phone: '', password: '' }

export function RegistrationForm({ role, onAuthenticated }) {
  const [user, setUser] = useState(EMPTY_USER)
  const { execute, error, pending } = useAction(async (request) => onAuthenticated(await registerUser(request)))

  const change = (field) => (event) => setUser({ ...user, [field]: event.target.value })

  const handleSubmit = (event) => {
    event.preventDefault()
    execute({ ...user, role })
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <FormField label="Имя">
        <input value={user.name} onChange={change('name')} maxLength={100} autoComplete="name" required />
      </FormField>
      <FormField label="Email">
        <input type="email" value={user.email} onChange={change('email')} maxLength={254} autoComplete="email" required />
      </FormField>
      <FormField label="Телефон">
        <input type="tel" value={user.phone} onChange={change('phone')} maxLength={30} autoComplete="tel" />
      </FormField>
      <FormField label="Пароль">
        <input
          type="password"
          value={user.password}
          onChange={change('password')}
          minLength={8}
          maxLength={72}
          autoComplete="new-password"
          required
        />
      </FormField>
      <ErrorMessage error={error} />
      <button type="submit" disabled={pending}>
        Зарегистрироваться
      </button>
    </form>
  )
}
