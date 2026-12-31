import type { ReactNode } from 'react'
import type { Provider } from '../api/integrations.ts'
import Outside from './Outside.tsx'

/** How to get the token of each service. */
export const instructions: Record<Provider, { tokenLabel: string; steps: ReactNode[] }> = {
  ANTHROPIC: {
    tokenLabel: 'Anthropic API key',
    steps: [
      <>
        Open the <Outside href="https://platform.claude.com/settings/keys">Claude Console</Outside> and create an
        account, if you do not have one. Its use is paid, so the account needs credits.
      </>,
      <>
        On the <strong>API keys</strong> page, create a key and copy it.
      </>,
    ],
  },
  GROQ: {
    tokenLabel: 'Groq API key',
    steps: [
      <>
        Open the <Outside href="https://console.groq.com/keys">Groq Console</Outside> and create an account, if you do not
        have one. It has a free plan with usage limits.
      </>,
      <>
        On the <strong>API Keys</strong> page, create a key and copy it.
      </>,
    ],
  },
}
