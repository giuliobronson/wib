import type { AnchorHTMLAttributes, ButtonHTMLAttributes } from 'react'

/** Variantes do guia visual: primário, secundário (.sec) e link (.lnk). */
type Variant = 'primary' | 'secondary' | 'link'

const base =
  'inline-flex min-h-11 cursor-pointer items-center justify-center rounded px-4 text-[15px] no-underline ' +
  'hover:brightness-[1.08] focus-visible:outline-2 focus-visible:outline-offset-1 focus-visible:outline-teal'

const variants: Record<Variant, string> = {
  primary: 'border border-teal bg-teal font-semibold text-on',
  secondary: 'border border-teal bg-transparent font-semibold text-teal',
  link: 'font-medium text-teal',
}

function classes(variant: Variant, className?: string): string {
  return [base, variants[variant], className].filter(Boolean).join(' ')
}

type ButtonProps = ButtonHTMLAttributes<HTMLButtonElement> & { variant?: Variant }

export function Button({ variant = 'primary', className, ...props }: ButtonProps) {
  return <button className={classes(variant, className)} {...props} />
}

type LinkButtonProps = AnchorHTMLAttributes<HTMLAnchorElement> & { variant?: Variant }

/** Um link com a aparência de {@link Button}, para navegações como o "Entrar". */
export function LinkButton({ variant = 'primary', className, ...props }: LinkButtonProps) {
  return <a className={classes(variant, className)} {...props} />
}
