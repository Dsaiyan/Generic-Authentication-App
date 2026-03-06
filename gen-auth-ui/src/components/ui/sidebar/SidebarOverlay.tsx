interface SidebarOverlayProps {
  isOpen: boolean
  onClose: () => void
}

export function SidebarOverlay({ isOpen, onClose }: SidebarOverlayProps) {
  return (
    <div
      onClick={onClose}
      className={`
        fixed inset-0 z-40
        backdrop-blur-sm
        bg-black/30
        transition-opacity duration-300
        ${isOpen 
          ? "opacity-100 visible"
          : "opacity-0 invisible pointer-events-none"
        }
      `}
    />
  )
}