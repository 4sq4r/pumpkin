import { useCallback, useState } from 'react'

export function useAction(action) {
  const [error, setError] = useState(null)
  const [pending, setPending] = useState(false)

  const execute = useCallback(
    async (...args) => {
      setPending(true)
      setError(null)
      try {
        await action(...args)
        return true
      } catch (actionError) {
        setError(actionError)
        return false
      } finally {
        setPending(false)
      }
    },
    [action],
  )

  return { execute, error, pending }
}
