import { useHello } from '../hooks/useHello'

export function HelloMessage() {
  const { message, error, loading } = useHello()

  if (loading) return <p>Loading…</p>
  if (error) return <p role="alert">Backend is not reachable: {error.message}</p>
  return <h1>{message}</h1>
}
