import { useState, type ReactNode, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { changePassword } from '../api/auth.ts'
import { errorMessage } from '../api/client.ts'
import { describeBot, getStatus } from '../api/status.ts'
import Button from '../components/Button.tsx'
import Field from '../components/Field.tsx'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { useResource } from '../hooks/useResource.ts'

function Setting({ name, children }: { name: string; children: ReactNode }) {
  return (
    <div className="grid gap-1 py-4 sm:grid-cols-[10rem_minmax(0,1fr)]">
      <dt className="font-semibold">{name}</dt>
      <dd className="break-words">{children}</dd>
    </div>
  )
}

function Configuration() {
  const { data: status, error } = useResource(getStatus)
  return (
    <section>
      <h2 className="text-xl">Configuration</h2>
      <p className="mt-2 mb-4 max-w-prose text-muted">
        Discord and the AI are configured in{' '}
        <Link to="/integrations" className="underline hover:text-ink">
          Integrations
        </Link>
        . The mode is set on the server.
      </p>
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {!status && !error && <Loading />}
      {status && (
        <dl className="divide-y divide-line rounded-lg bg-white px-5 sm:px-6">
          <Setting name="Discord bot">{describeBot(status)}</Setting>
          <Setting name="AI model">{status.ai.model}</Setting>
          <Setting name="AI key">
            {status.ai.configured ? 'Configured' : 'Not set. The AI needs it to write the posts.'}
          </Setting>
          <Setting name="Mode">
            {status.mode === 'prod'
              ? 'Production. The API requires a session or an API key.'
              : 'Development. Anyone who can reach the API can send deals and list channels.'}
          </Setting>
        </dl>
      )}
    </section>
  )
}

function PasswordForm() {
  const [error, setError] = useState('')
  const [changed, setChanged] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    setChanged(false)
    if (data.get('newPassword') !== data.get('confirmation')) {
      setError('The new passwords do not match')
      return
    }
    setError('')
    setSubmitting(true)
    try {
      await changePassword(String(data.get('currentPassword')), String(data.get('newPassword')))
      form.reset()
      setChanged(true)
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="max-w-sm space-y-5" onSubmit={handleSubmit}>
      <h2 className="text-xl">Change password</h2>
      <Field label="Current password" name="currentPassword" type="password" autoComplete="current-password" required />
      <Field
        label="New password"
        name="newPassword"
        type="password"
        autoComplete="new-password"
        minLength={8}
        hint="At least 8 characters. Your other sessions are logged out."
        required
      />
      <Field label="Confirm new password" name="confirmation" type="password" autoComplete="new-password" required />
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {changed && <SuccessMessage>Password changed</SuccessMessage>}
      <Button disabled={submitting}>Change password</Button>
    </form>
  )
}

export default function SettingsPage() {
  return (
    <>
      <PageHeader title="Settings" />
      <div className="space-y-12">
        <Configuration />
        <PasswordForm />
      </div>
    </>
  )
}
