import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { login, setupAdmin } from '../api/auth.ts'
import { errorMessage } from '../api/client.ts'
import AuthCard from '../components/AuthCard.tsx'
import Button from '../components/Button.tsx'
import Field from '../components/Field.tsx'
import { ErrorMessage } from '../components/Message.tsx'

export default function SetupPage() {
  const navigate = useNavigate()
  // The link in the server log brings the code after the #.
  const [code, setCode] = useState(() => window.location.hash.slice(1))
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
      await setupAdmin(code, username, password)
      await login(username, password)
      navigate('/getting-started', { replace: true })
    } catch (failure) {
      setError(errorMessage(failure))
      setSubmitting(false)
    }
  }

  return (
    <AuthCard title="Create first user">
      <form className="space-y-5" onSubmit={handleSubmit}>
        <Field
          label="Setup code"
          hint="Shown in the server log when it starts. If you opened the link from the log, it is already filled in."
          autoComplete="off"
          required
          value={code}
          onChange={(event) => setCode(event.target.value)}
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
          label="Password"
          hint="At least 8 characters."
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
        {error && <ErrorMessage>{error}</ErrorMessage>}
        <Button className="w-full" disabled={submitting}>Create user</Button>
      </form>
      <Link className="block text-beetle underline underline-offset-4" to="/login">
        Back to log in
      </Link>
    </AuthCard>
  )
}
