import { useAuth } from "@/auth/UserAuth"
import { dropdownVariants } from "@/components/ui/animation/motionVariants"
import { AnimatePresence, motion } from "framer-motion"
import { useEffect, useRef, useState } from "react"
import { useNavigate } from "react-router"
import { Button } from "./button"

export default function UserAvatar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  const dropdownRef = useRef<HTMLDivElement>(null)

  // Close on outside click + ESC key
  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (
        dropdownRef.current &&
        !dropdownRef.current.contains(event.target as Node)
      ) {
        setOpen(false)
      }
    }

    function handleEsc(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setOpen(false)
      }
    }

    document.addEventListener("mousedown", handleClickOutside)
    document.addEventListener("keydown", handleEsc)

    return () => {
      document.removeEventListener("mousedown", handleClickOutside)
      document.removeEventListener("keydown", handleEsc)
    }
  }, [])

  if (!user) return null

  const handleLogout = async () => {
    await logout()
    setOpen(false)
    navigate("/", { replace: true })
  }

  return (
    <div className="relative" ref={dropdownRef}>
      
      {/* Avatar Button */}
      <div
        onClick={() => setOpen((prev) => !prev)}
        className={`
          flex items-center gap-3 px-4 py-2
          bg-yellow-400 text-black
          brutal-box brutal-sm brutal-press
          rounded-xl cursor-pointer select-none
          transition-all
          ${open ? "border-black scale-[1.02]" : ""}
        `}
      >
        {/* Rotating profile image */}
        <motion.div
          animate={{ rotate: open ? 6 : 0 }}
          transition={{ duration: 0.2 }}
          className="w-9 h-9 rounded-lg overflow-hidden brutal-box bg-white"
        >
          <img
            src={user.profilePictureUrl || "/user_profile.png"}
            alt={user.firstName}
            className="w-full h-full object-cover"
          />
        </motion.div>

        <span className="font-bold tracking-wide">
          {user.firstName}
        </span>
      </div>

      {/* Dropdown */}
      <AnimatePresence>
        {open && (
          <motion.div
            variants={dropdownVariants}
            initial="initial"
            animate="animate"
            exit="exit"
            className="absolute right-0 mt-3 w-52 brutal-box brutal-surface rounded-xl p-4 flex flex-col gap-3 z-100"
          >

            <button
              onClick={() => {
                navigate("/dashboard")
                setOpen(false)
              }}
              className="px-3 py-2 text-left cursor-pointer rounded-lg 
                         hover:bg-black hover:text-white 
                         dark:hover:bg-white dark:hover:text-black 
                         transition-all"
            >
              Dashboard
            </button>

            <Button
              variant="primary"
              size="sm"
              className="w-full cursor-pointer"
              onClick={handleLogout}
            >
              Logout
            </Button>

          </motion.div>
        )}
      </AnimatePresence>
    </div>
  )
}