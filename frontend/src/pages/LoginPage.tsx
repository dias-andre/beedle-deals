import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { login } from '../api/auth.ts'
import AuthCard from '../components/AuthCard.tsx'
import Button from '../components/Button.tsx'
import Field from '../components/Field.tsx'

export default function LoginPage() {
  const navigate = useNavigate()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError('')
    setSubmitting(true)
    try {
      await login(username, password)
      navigate('/send-deal', { replace: true })
    } catch (failure) {
      setError(failure instanceof Error ? failure.message : 'Login failed')
      setSubmitting(false)
    }
  }

  return (
    <AuthCard title="Log in">
      <form className="space-y-4" onSubmit={handleSubmit}>
        <Field
          label="Username"
          autoComplete="username"
          required
          value={username}
          onChange={(event) => setUsername(event.target.value)}
        />
        <Field
          label="Password"
          type="password"
          autoComplete="current-password"
          required
          value={password}
          onChange={(event) => setPassword(event.target.value)}
        />
        {error && <p role="alert" className="text-red-600">{error}</p>}
        <Button disabled={submitting}>Log in</Button>
      </form>
      <Link className="block text-sm underline" to="/setup">
        First access? Create the first user
      </Link>
    </AuthCard>
  )
}
