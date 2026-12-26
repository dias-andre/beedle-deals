import { useState } from 'react'

interface Props {
  src: string
  name: string
  className: string
}

/** Falls back to the first letter of the product when the picture cannot be loaded. */
export default function ProductImage({ src, name, className }: Props) {
  const [failedSrc, setFailedSrc] = useState('')

  if (failedSrc === src) {
    return (
      <span
        aria-hidden
        className={`flex items-center justify-center bg-mist font-display text-xl font-bold text-muted ${className}`}
      >
        {name.charAt(0).toUpperCase()}
      </span>
    )
  }
  return (
    <img
      src={src}
      alt=""
      loading="lazy"
      referrerPolicy="no-referrer"
      onError={() => setFailedSrc(src)}
      className={`bg-white object-contain ${className}`}
    />
  )
}
