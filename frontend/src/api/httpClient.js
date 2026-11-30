import { readToken } from './tokenStorage'

const BASE_URL = '/api'

export class ApiError extends Error {
  constructor(message, invalidFields = {}) {
    super(message)
    this.invalidFields = invalidFields
  }
}

async function toApiError(response) {
  const body = await response.json().catch(() => null)
  return new ApiError(body?.message ?? `Request failed: ${response.status}`, body?.invalidFields ?? {})
}

function toRequestInit(method, body) {
  if (body === undefined) return { method }
  if (body instanceof FormData) return { method, body }
  return { method, body: JSON.stringify(body), headers: { 'Content-Type': 'application/json' } }
}

function withAuthorization(init) {
  const token = readToken()
  if (!token) return init
  return { ...init, headers: { ...init.headers, Authorization: `Bearer ${token}` } }
}

async function request(method, path, body) {
  const response = await fetch(`${BASE_URL}${path}`, withAuthorization(toRequestInit(method, body)))
  if (!response.ok) {
    throw await toApiError(response)
  }
  return response.status === 204 ? null : response.json()
}

export const get = (path) => request('GET', path)
export const post = (path, body) => request('POST', path, body)
export const put = (path, body) => request('PUT', path, body)
export const remove = (path) => request('DELETE', path)

export function fileForm(file) {
  const form = new FormData()
  form.append('file', file)
  return form
}
