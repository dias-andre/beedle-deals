import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { setupAdmin } from '../api/auth.ts'
import { ApiError } from '../api/client.ts'
import AuthCard from '../components/AuthCard.tsx'
import Button from '../components/Button.tsx'
import Field from '../components/Field.tsx'

function describe(failure: unknown) {
  if (failure instanceof ApiError && failure.status === 401) return 'Invalid API key'
  return failure instanceof Error ? failure.message : 'Setup failed'
}

export default function SetupPage() {
  const navigate = useNavigate()
  const [apiKey, setApiKey] = useState('')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (password !== confirmation) {
      setError('Passwords do not match')
      return
    }
    setError('')
    setSubmitting(true)
    try {
      await setupAdmin(username, password, apiKey)
      navigate('/login', { replace: true })
    } catch (failure) {
      setError(describe(failure))
      setSubmitting(false)
    }
  }

  return (
    <AuthCard title="Create first user">
      <form className="space-y-4" onSubmit={handleSubmit}>
        <Field
          label="Master API key (required in production)"
          type="password"
          autoComplete="off"
          value={apiKey}
          onChange={(event) => setApiKey(event.target.value)}
        />
        <Field
          label="Username"
          maxLength={50}
          pattern="[A-Za-z0-9._\-]+"
          title="Letters, numbers, dots, hyphens and underscores"
          autoComplete="username"
          required
          value={username}
          onChange={(event) => setUsername(event.target.value)}
        />
        <Field
          label="Password (at least 8 characters)"
          type="password"
          autoComplete="new-password"
          minLength={8}
          required
          value={password}
          onChange={(event) => setPassword(event.target.value)}
        />
        <Field
          label="Confirm password"
          type="password"
          autoComplete="new-password"
          required
          value={confirmation}
          onChange={(event) => setConfirmation(event.target.value)}
        />
        {error && <p role="alert" className="text-red-600">{error}</p>}
        <Button disabled={submitting}>Create user</Button>
      </form>
      <Link className="block text-sm underline" to="/login">
        Back to log in
      </Link>
    </AuthCard>
  )
}
