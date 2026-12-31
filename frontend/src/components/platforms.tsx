import type { ReactNode } from 'react'
import type { BotPlatform } from '../api/bots.ts'
import Outside from './Outside.tsx'

/** How to set up a bot in each platform. */
export const botInstructions: Record<
  BotPlatform,
  { tokenLabel: string; steps: ReactNode[]; command: string; warning?: string }
> = {
  DISCORD: {
    tokenLabel: 'Bot token',
    command: '/add-channel',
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
  TELEGRAM: {
    tokenLabel: 'BotFather token',
    command: '/add_channel',
    warning: 'Telegram support is experimental: it was never tested with a real bot.',
    steps: [
      <>
        In Telegram, talk to <Outside href="https://t.me/BotFather">BotFather</Outside>, send <strong>/newbot</strong>{' '}
        and follow the questions.
      </>,
      <>Copy the token it gives you.</>,
      <>
        Add the bot as an administrator of your channel, and write <strong>/add_channel</strong> there.
      </>,
    ],
  },
}
