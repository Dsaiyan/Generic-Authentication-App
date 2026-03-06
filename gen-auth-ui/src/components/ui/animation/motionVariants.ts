import { type Variants } from "framer-motion"

export const pageVariants: Variants = {
  initial: {
    opacity: 0,
    y: 12
  },
  animate: {
    opacity: 1,
    y: 0,
    transition: {
      duration: 0.28,
      ease: [0.4, 0, 0.2, 1]
    }
  },
  exit: {
    opacity: 0,
    y: -12,
    transition: {
      duration: 0.2,
      ease: [0.2, 0, 0, 1]
    }
  }
}

export const dropdownVariants: Variants = {
  initial: {
    opacity: 0,
    y: -8,
    scale: 0.96
  },
  animate: {
    opacity: 1,
    y: 0,
    scale: 1,
    transition: {
      duration: 0.18,
      ease: [0.4, 0, 0.2, 1]
    }
  },
  exit: {
    opacity: 0,
    y: -6,
    scale: 0.96,
    transition: {
      duration: 0.14,
      ease: [0.2, 0, 0, 1]
    }
  }
}