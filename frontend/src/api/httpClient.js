// The only place in the app that calls fetch. Every API module goes through it.
const BASE_URL = '/api'

export async function get(path) {
  const response = await fetch(`${BASE_URL}${path}`)
  if (!response.ok) {
    throw new Error(`GET ${path} failed: ${response.status}`)
  }
  return response.json()
}
