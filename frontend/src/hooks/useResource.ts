import { useCallback, useEffect, useState } from 'react'
import { errorMessage } from '../api/client.ts'

/** Loads data when the screen opens. `load` must keep its identity between renders. */
export function useResource<T>(load: () => Promise<T>) {
  const [data, setData] = useState<T | null>(null)
  const [error, setError] = useState('')
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let current = true
    load()
      .then((result) => {
        if (!current) return
        setData(result)
        setError('')
      })
      .catch((failure) => {
        if (current) setError(errorMessage(failure))
      })
    return () => {
      current = false
    }
  }, [load, version])

  const reload = useCallback(() => setVersion((value) => value + 1), [])
  return { data, error, reload }
}
