import type { ReactNode } from 'react'
import type { Provider } from '../api/integrations.ts'
import Outside from './Outside.tsx'

/** How to get the token of each service. */
export const instructions: Record<Provider, { tokenLabel: string; steps: ReactNode[] }> = {
  DISCORD: {
    tokenLabel: 'Bot token',
    steps: [
      <>
        Open the <Outside href="https://discord.com/developers/applications">Discord Developer Portal</Outside> and create
        an application, or choose the one you already have.
      </>,
      <>
        On the <strong>Bot</strong> page, click <strong>Reset Token</strong> and copy the token.
      </>,
      <>
        On the <strong>OAuth2</strong> page, mark <strong>bot</strong> and <strong>applications.commands</strong>, then{' '}
        <strong>Send Messages</strong> and <strong>Embed Links</strong>. Open the generated link to add the bot to your
        server.
      </>,
    ],
  },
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
