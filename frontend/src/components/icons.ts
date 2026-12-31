import { Bot, Sparkles, Zap, type LucideIcon } from 'lucide-react'
import type { Provider } from '../api/integrations.ts'

export const providerIcons: Record<Provider, LucideIcon> = {
  DISCORD: Bot,
  ANTHROPIC: Sparkles,
  GROQ: Zap,
}
