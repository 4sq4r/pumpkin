import { post } from './httpClient'

export const registerUser = (user) => post('/users/registration', user)
