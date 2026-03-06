import { useAuthStore } from "@/auth/store"

export const useAuth = () => {
  const accessToken = useAuthStore((s) => s.accessToken)
  const user = useAuthStore((s) => s.user)
  const authStatus = useAuthStore((s) => s.authStatus)

  const login = useAuthStore((s) => s.login)
  const logout = useAuthStore((s) => s.logout)
  const getNewAccessToken = useAuthStore((s) => s.getNewAccessToken)
  const setUser = useAuthStore((s)=> s.setUser)
  // const checkLogin = useAuthStore((s) => s.checkLogin)

  return {
    accessToken,
    user,
    authStatus,
    isAuthenticated: authStatus === "authenticated",
    setUser,
    login,
    logout,
    getNewAccessToken
    // checkLogin
  }
}