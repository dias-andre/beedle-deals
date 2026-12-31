import type { ButtonHTMLAttributes } from 'react'
import { buttonClass, type ButtonVariant } from './buttonClass.ts'

type Props = ButtonHTMLAttributes<HTMLButtonElement> & { variant?: ButtonVariant }

export default function Button({ variant, className = '', ...props }: Props) {
  return <button className={`${buttonClass(variant)} ${className}`} {...props} />
}
