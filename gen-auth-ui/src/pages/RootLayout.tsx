import { PageMotion } from "@/components/ui/animation/PageMotion"
import Navbar from "@/components/ui/Navbar"
import { useEffect, useState } from "react"
import { Toaster } from "react-hot-toast"
import { Outlet } from "react-router"

function RootLayout() {
  const [offset, setOffset] = useState(0)

  useEffect(() => {
    const handleScroll = () => {
      setOffset(window.scrollY * 0.15) // subtle depth
    }

    window.addEventListener("scroll", handleScroll)
    return () => window.removeEventListener("scroll", handleScroll)
  }, [])

  return (
    <>
      {/* Background Layer */}
      <div
        style={{ transform: `translateY(${offset}px)` }}
        className="fixed inset-0 -z-10 pointer-events-none"
      />

      {/* Existing Layout */}
      <Navbar />
      <div className="relative z-0">
        <PageMotion>
          <Outlet />
        </PageMotion>
      </div>
      <Toaster />
    </>
  )
}

export default RootLayout