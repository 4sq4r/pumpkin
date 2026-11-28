import { useEffect, useState } from 'react'
import { getHello } from '../api/helloApi'

export function useHello() {
  const [message, setMessage] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    getHello()
      .then((data) => setMessage(data.message))
      .catch(setError)
  }, [])

  return { message, error, loading: !message && !error }
}
