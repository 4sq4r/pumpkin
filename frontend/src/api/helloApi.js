import { get } from './httpClient'

export function getHello() {
  return get('/hello')
}
