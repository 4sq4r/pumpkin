import { get, post } from './httpClient'
import { clearToken, readToken, saveToken } from './tokenStorage'

const startSession = ({ token, user }) => {
  saveToken(token)
  return user
}

export const registerUser = (user) => post('/users/registration', user).then(startSession)
export const loginUser = (credentials) => post('/users/login', credentials).then(startSession)
export const fetchCurrentUser = () => get('/users/me')
export const logoutUser = clearToken
export const hasSession = () => readToken() !== null
