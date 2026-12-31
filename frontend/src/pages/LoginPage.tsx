import { useState, type SubmitEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { login } from '../api/auth.ts'
import { errorMessage } from '../api/client.ts'
import AuthCard from '../components/AuthCard.tsx'
import Button from '../components/Button.tsx'
import Field from '../components/Field.tsx'
import { ErrorMessage } from '../components/Message.tsx'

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
      navigate('/', { replace: true })
    } catch (failure) {
      setError(errorMessage(failure))
      setSubmitting(false)
    }
  }

  return (
    <AuthCard title="Log in">
      <form className="space-y-5" onSubmit={handleSubmit}>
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
        {error && <ErrorMessage>{error}</ErrorMessage>}
        <Button className="w-full" disabled={submitting}>Log in</Button>
      </form>
      <Link className="block text-beetle underline underline-offset-4" to="/setup">
        First access? Create the first user
      </Link>
    </AuthCard>
  )
}
