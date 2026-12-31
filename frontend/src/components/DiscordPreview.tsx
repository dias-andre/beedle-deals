import ProductImage from './ProductImage.tsx'

interface Props {
  botName: string
  channelName: string
  affiliateUrl: string
  imageUrl: string
  // Unknown until the AI writes them.
  title?: string
  description?: string
}

/** Mirrors the embed built by DiscordBotSession. */
export default function DiscordPreview({ botName, channelName, affiliateUrl, imageUrl, title, description }: Props) {
  return (
    <div className="overflow-hidden rounded-lg bg-[#313338] text-[#dbdee1]">
      <p className="border-b border-black/30 px-4 py-3 font-semibold text-white">
        # {channelName || 'choose a channel'}
      </p>
      <div className="flex gap-3 p-4">
        <img src="/favicon.svg" alt="" className="size-10 shrink-0 rounded-full" />
        <div className="min-w-0 flex-1 space-y-1.5">
          <p className="font-medium text-white">{botName}</p>
          <div className="space-y-2 rounded border-l-4 border-[#00ff00] bg-[#2b2d31] p-3 text-sm">
            <p className="text-base font-semibold text-white">{title ?? 'Title written by the AI'}</p>
            <p>{description ?? 'A short description, also written by the AI when you send the deal.'}</p>
            <p className="break-all text-[#00a8fc]">{affiliateUrl || 'https://your-affiliate-link'}</p>
            {imageUrl ? (
              <ProductImage src={imageUrl} name="?" className="aspect-square w-full rounded" />
            ) : (
              <p className="flex aspect-video items-center justify-center rounded bg-[#1e1f22]">Product image</p>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
