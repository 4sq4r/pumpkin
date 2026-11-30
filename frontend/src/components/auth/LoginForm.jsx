import { useState } from 'react'
import { loginUser } from '../../api/usersApi'
import { useAction } from '../../hooks/useAction'
import { ErrorMessage } from '../common/ErrorMessage'
import { FormField } from '../common/FormField'

const EMPTY_CREDENTIALS = { email: '', password: '' }

export function LoginForm({ onAuthenticated }) {
  const [credentials, setCredentials] = useState(EMPTY_CREDENTIALS)
  const { execute, error, pending } = useAction(async (request) => onAuthenticated(await loginUser(request)))

  const change = (field) => (event) => setCredentials({ ...credentials, [field]: event.target.value })

  const handleSubmit = (event) => {
    event.preventDefault()
    execute(credentials)
  }

  return (
    <form className="form" onSubmit={handleSubmit}>
      <FormField label="Email">
        <input type="email" value={credentials.email} onChange={change('email')} autoComplete="email" required />
      </FormField>
      <FormField label="Пароль">
        <input
          type="password"
          value={credentials.password}
          onChange={change('password')}
          autoComplete="current-password"
          required
        />
      </FormField>
      <ErrorMessage error={error} />
      <button type="submit" disabled={pending}>
        Войти
      </button>
    </form>
  )
}
