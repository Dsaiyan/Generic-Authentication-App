import { motion } from "framer-motion"
import { type ReactNode } from "react"
import { useLocation } from "react-router"
import { pageVariants } from "./motionVariants"

interface PageMotionProps {
  children: ReactNode
}

export function PageMotion({ children }: PageMotionProps) {
  const location = useLocation()

  return (
      <motion.div
        key={location.pathname}
        variants={pageVariants}
        initial="initial"
        animate="animate"
        exit="exit"
        className="px-6 py-8"
      >
        {children}
      </motion.div>
  
  )
}