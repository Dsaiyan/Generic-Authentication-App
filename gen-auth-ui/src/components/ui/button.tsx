import { cn } from "@/lib/utils"
import { cva, type VariantProps } from "class-variance-authority"
import { Slot } from "radix-ui"
import * as React from "react"

const buttonVariants = cva(
  `
  inline-flex items-center justify-center gap-2 whitespace-nowrap
  font-bold
  transition-all
  disabled:pointer-events-none disabled:opacity-50
  outline-none
  brutal-box brutal-press
  `,
  {
    variants: {
      variant: {
        default:
          "bg-black text-white dark:bg-white dark:text-black",

        primary:
          "bg-yellow-400 text-black",

        outline:
          "bg-transparent",

        destructive:
          "bg-red-500 text-white",

        ghost:
          "bg-transparent border-transparent shadow-none hover:underline",

        link:
          "bg-transparent border-transparent shadow-none underline-offset-4 hover:underline",
      },

      size: {
        default: "h-10 px-6 brutal-sm",
        sm: "h-8 px-4 text-sm brutal-sm",
        lg: "h-12 px-8 text-base brutal-lg",
        icon: "h-10 w-10 brutal-sm",
      },
    },

    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
)

function Button({
  className,
  variant,
  size,
  asChild = false,
  ...props
}: React.ComponentProps<"button"> &
  VariantProps<typeof buttonVariants> & {
    asChild?: boolean
  }) {
  const Comp = asChild ? Slot.Root : "button"

  return (
    <Comp
      className={cn(buttonVariants({ variant, size }), className)}
      {...props}
    />
  )
}

export { Button }
