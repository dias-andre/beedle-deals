const variants = {
  primary: 'bg-beetle text-white hover:bg-beetle-dark',
  secondary: 'border border-line bg-white hover:border-ink',
  danger: 'bg-alarm text-white hover:bg-alarm/90',
}

export type ButtonVariant = keyof typeof variants

export function buttonClass(variant: ButtonVariant = 'primary') {
  return `inline-flex min-h-11 items-center justify-center rounded-md px-4 font-semibold disabled:opacity-50 ${variants[variant]}`
}
