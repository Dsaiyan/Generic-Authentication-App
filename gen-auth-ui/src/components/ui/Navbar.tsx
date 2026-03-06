import { useAuth } from "@/auth/UserAuth"
import { NavLink } from "react-router"
import { Button } from "./button"
import { Sidebar } from "./sidebar/Sidebar"
import { SidebarOverlay } from "./sidebar/SidebarOverlay"
import { useSidebar } from "./sidebar/useSidebar"
import UserAvatar from "./UserAvatar"

function Navbar() {

  // handle hamburger menu:
  const { isOpen, toggle, close } = useSidebar()

  // handle authenticated navbar / user avater
  const { isAuthenticated } = useAuth()
  

  return (
    <>
      <header className="relative z-50 w-full px-4 py-4">
        <nav className="flex items-center justify-between px-6 py-3 brutal-box brutal-surface">

          {/* Brand */}
          <div className="flex items-center gap-3 font-extrabold text-lg tracking-tight cursor-pointer">
            <img
              src={"/logo01.svg"}
              width={42}
              height={42}
              className="select-none"
            />
            <span className="uppercase">Gen-Auth</span>
          </div>

          {/* Desktop Links */}
          <div className="hidden md:flex items-center gap-6 font-semibold">

            <NavLink
              to="/"
              className={({ isActive }) =>
                `px-3 py-1 rounded-lg transition-all ${
                  isActive
                    ? "bg-black text-white dark:bg-white dark:text-black"
                    : "hover:underline underline-offset-4"
                }`
              }
            >
              Home
            </NavLink>

            <NavLink
              to="/about"
              className={({ isActive }) =>
                `px-3 py-1 rounded-lg transition-all ${
                  isActive
                    ? "bg-black text-white dark:bg-white dark:text-black"
                    : "hover:underline underline-offset-4"
                }`
              }
            >
              About
            </NavLink>

            <NavLink
              to="/contact"
              className={({ isActive }) =>
                `px-3 py-1 rounded-lg transition-all ${
                  isActive
                    ? "bg-black text-white dark:bg-white dark:text-black"
                    : "hover:underline underline-offset-4"
                }`
              }
            >
              Contact
            </NavLink>

            {!isAuthenticated ? (
                <>
                  <NavLink to="/login">
                    <Button size="sm" variant="outline" className="cursor-pointer">
                      Login
                    </Button>
                  </NavLink>

                  <NavLink to="/signup">
                    <Button size="sm" variant="primary" className="cursor-pointer">
                      Signup
                    </Button>
                  </NavLink>
                </>
              ) : (
                <UserAvatar />
              )}
          </div>

          {/* Mobile Toggle */}
            <div className="md:hidden">
              <button
                onClick={toggle}
                className="w-10 h-10 flex items-center justify-center brutal-box brutal-sm cursor-pointer"
              >
                ☰
              </button>
            </div>
        </nav>
      </header>

      {/* Overlay */}
      <SidebarOverlay isOpen={isOpen} onClose={close} />

      {/* Sidebar */}
      <Sidebar isOpen={isOpen} onClose={close}>
        <NavLink to="/" onClick={close}>Home</NavLink>
        <NavLink to="/about" onClick={close}>About</NavLink>
        <NavLink to="/contact" onClick={close}>Contact</NavLink>

        <div className="border-t-2 border-black dark:border-white pt-4 mt-4">
          {!isAuthenticated ? (
              <>
                <NavLink to="/login" onClick={close}>
                  <Button size="sm" variant="outline" className="w-full cursor-pointer">
                    Login
                  </Button>
                </NavLink>

                <NavLink to="/signup" onClick={close}>
                  <Button size="sm" variant="primary" className="w-full mt-3 cursor-pointer">
                    Signup
                  </Button>
                </NavLink>
              </>
            ) : (
              <div className="mt-4">
                <UserAvatar />
              </div>
            )}
        </div>
      </Sidebar>

    </>
  )
}

export default Navbar