import type { ReactNode } from 'react'
import type { BotPlatform } from '../api/bots.ts'
import Outside from './Outside.tsx'

/** How to get the token of a bot in each platform. */
export const botInstructions: Record<BotPlatform, { tokenLabel: string; steps: ReactNode[] }> = {
  DISCORD: {
    tokenLabel: 'Bot token',
    steps: [
      <>
        Open the <Outside href="https://discord.com/developers/applications">Discord Developer Portal</Outside> and create
        an application for this bot.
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
}
