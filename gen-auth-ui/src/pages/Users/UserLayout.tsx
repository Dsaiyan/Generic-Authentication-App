import { useAuthStore } from "@/auth/store"
import { Button } from "@/components/ui/button"
import { Navigate, useNavigate } from "react-router"

function UserLayout() {
  const { authStatus } = useAuthStore()
  const navigate = useNavigate()

  if (authStatus !== "authenticated") {
    return <Navigate to="/login" replace />
  }

  return (
    <div className="min-h-svh flex flex-col items-center px-6 py-4 gap-16">
      <section className="max-w-5xl w-full text-center flex flex-col items-center gap-8">
        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col items-center gap-8">
          
          <h1 className="text-4xl md:text-6xl font-extrabold tracking-tight leading-tight">
            Welcome to your user's dashboard
          </h1>

          <p className="text-base md:text-lg max-w-2xl mx-auto font-medium opacity-80">
            Gen-Auth is a standalone authentication system designed to integrate
            seamlessly with any application. Built for scalability, security,
            and developer flexibility.
          </p>

          {/* Profile Button */}
          <Button
            variant="primary"
            size="sm"
            className="cursor-pointer"
            onClick={() => navigate("/profile")}
          >
            Go To Profile →
          </Button>

        </div>
      </section>
    </div>
  )
}

export default UserLayout