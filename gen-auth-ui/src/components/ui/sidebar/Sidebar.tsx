import { type ReactNode, useEffect } from "react"

interface SidebarProps {
  isOpen: boolean
  onClose: () => void
  children: ReactNode
}

export function Sidebar({ isOpen, onClose, children }: SidebarProps) {

  // ESC close
  useEffect(() => {
    const handleEsc = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        onClose()
      }
    }

    if (isOpen) {
        window.addEventListener("keydown", handleEsc)
        document.body.style.overflow = "hidden"
    }else {
        document.body.style.overflow = "auto"
    }

    return () => {
        document.body.style.overflow = "auto"
        window.removeEventListener("keydown", handleEsc)
    }
  }, [isOpen, onClose])

  return (
    <aside
      className={`
        fixed top-6 right-6 z-50
        w-80 max-w-[90vw]
        h-[85vh]
        brutal-box brutal-surface
        shadow-2xl
        transition-all duration-300 ease-out
        ${isOpen 
          ? "translate-x-0 opacity-100"
          : "translate-x-10 opacity-0 pointer-events-none"
        }
      `}
    >
      {/* Header */}
      <div className="flex items-center justify-between px-6 py-4 border-b-2 border-black dark:border-white">
        <span className="font-bold uppercase tracking-wide">
          Gen-Auth
        </span>

        <button
          onClick={onClose}
          className="w-8 h-8 flex items-center justify-center brutal-box brutal-sm"
        >
          ✕
        </button>
      </div>

      {/* Content */}
      <div className="flex flex-col gap-4 p-6 overflow-y-auto">
        {children}
      </div>
    </aside>
  )
}