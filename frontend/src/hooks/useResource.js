import { useCallback, useEffect, useState } from 'react'

export function useResource(load) {
  const [items, setItems] = useState(null)
  const [error, setError] = useState(null)

  const reload = useCallback(
    () =>
      load().then((loadedItems) => {
        setItems(loadedItems)
        setError(null)
      }, setError),
    [load],
  )

  useEffect(() => {
    reload()
  }, [reload])

  const runAndReload = useCallback(
    async (action) => {
      try {
        await action()
      } finally {
        await reload()
      }
    },
    [reload],
  )

  return { items: items ?? [], error, loading: items === null && !error, reload, runAndReload }
}
