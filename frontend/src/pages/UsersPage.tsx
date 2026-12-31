import { Plus, Trash2 } from 'lucide-react'
import { useState, type SubmitEvent } from 'react'
import { Link } from 'react-router'
import { errorMessage } from '../api/client.ts'
import { createUser, deleteUser, listUsers, type User } from '../api/users.ts'
import Button from '../components/Button.tsx'
import ConfirmDialog from '../components/ConfirmDialog.tsx'
import Field from '../components/Field.tsx'
import { ErrorMessage, Loading, SuccessMessage } from '../components/Message.tsx'
import PageHeader from '../components/PageHeader.tsx'
import { formatDate } from '../format.ts'
import { useCurrentUser } from '../hooks/useCurrentUser.ts'
import { useResource } from '../hooks/useResource.ts'

function CreateUserForm({ onCreated }: { onCreated: () => void }) {
  const [error, setError] = useState('')
  const [created, setCreated] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const data = new FormData(form)
    const username = String(data.get('username'))
    setError('')
    setCreated('')
    setSubmitting(true)
    try {
      await createUser(username, String(data.get('password')))
      form.reset()
      setCreated(username.toLowerCase())
      onCreated()
    } catch (failure) {
      setError(errorMessage(failure))
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form className="space-y-5" onSubmit={handleSubmit}>
      <h2 className="text-xl">Create user</h2>
      <Field
        label="Username"
        name="username"
        autoComplete="off"
        maxLength={50}
        pattern="[A-Za-z0-9._\-]+"
        title="Letters, numbers, dots, hyphens and underscores"
        required
      />
      <Field
        label="Initial password"
        name="password"
        type="password"
        autoComplete="new-password"
        minLength={8}
        hint="At least 8 characters. The person can change it in Settings."
        required
      />
      {error && <ErrorMessage>{error}</ErrorMessage>}
      {created && <SuccessMessage>User {created} created</SuccessMessage>}
      <Button disabled={submitting}>
        <Plus aria-hidden className="size-5" />
        Create user
      </Button>
    </form>
  )
}

export default function UsersPage() {
  const currentUser = useCurrentUser()
  const { data: users, error, reload } = useResource(listUsers)
  const [removing, setRemoving] = useState<User | null>(null)

  return (
    <>
      <PageHeader title="Users">
        <p className="text-muted">Everyone here has full access to the panel.</p>
      </PageHeader>
      <div className="grid items-start gap-10 xl:grid-cols-[minmax(0,1fr)_20rem]">
        <section>
          {error && <ErrorMessage>{error}</ErrorMessage>}
          {!users && !error && <Loading />}
          {users && (
            <ul className="divide-y divide-line rounded-lg bg-white px-5 sm:px-6">
              {users.map((user) => (
                <li key={user.id} className="flex flex-wrap items-center justify-between gap-3 py-4">
                  <div className="min-w-0">
                    <p className="text-lg font-semibold break-words">{user.username}</p>
                    <p className="text-sm text-muted">Created on {formatDate(user.createdAt)}</p>
                  </div>
                  {user.id === currentUser.id ? (
                    <p className="text-muted">
                      This is you.{' '}
                      <Link to="/settings" className="underline hover:text-ink">
                        Change password
                      </Link>
                    </p>
                  ) : (
                    <Button
                      variant="secondary"
                      aria-label={`Remove user ${user.username}`}
                      onClick={() => setRemoving(user)}
                    >
                      <Trash2 aria-hidden className="size-4" />
                      Remove
                    </Button>
                  )}
                </li>
              ))}
            </ul>
          )}
        </section>
        <CreateUserForm onCreated={reload} />
      </div>
      {removing && (
        <ConfirmDialog
          title={`Remove ${removing.username}?`}
          description="They lose access right away, on every device where they are logged in."
          action="Remove user"
          onConfirm={async () => {
            await deleteUser(removing.id)
            reload()
          }}
          onClose={() => setRemoving(null)}
        />
      )}
    </>
  )
}
