import { useAuth } from "@/auth/UserAuth"
import type LoginFormData from "@/models/LoginFormData"
import validateLogin from "@/utilities/validateLogin"
import { useState, type ChangeEvent } from "react"
import toast from "react-hot-toast"
import { Link, useNavigate } from "react-router"


function Login() {

  const [formData, setFormData] = useState<LoginFormData>({
    email: "",
    password: ""
  })

  // Add loading state
  const [isLoading, setIsLoading] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  const navigate = useNavigate()

  //manage State for login via store
  const {login} = useAuth()


  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {

    const { name, value } = e.target

    setFormData((prev) => ({
      ...prev,
      [name as keyof LoginFormData]: value
    }))
  }

  const handleSubmit = async (e: React.SubmitEvent<HTMLFormElement>) => {
    
    e.preventDefault()
        
    // Run Client-side Validation
    const validationError = validateLogin(formData)
    if (validationError) {
      toast.error(validationError);
      return; // Stop here
    }

    setIsLoading(true)

    // Use toast.promise to handle loading, success, and error in one go
    try {
      // const response = 
      await toast.promise(
        login(formData),
        {
          loading: 'Authenticating...',
          success: 'Login successful!',
          error: (err) => {
            // Handle different error types for the toast message
            if (err.response?.data?.message) return err.response.data.message;
            if (err.request) return "Network error. Please try again.";
            return "Unexpected error occurred.";
          }
        },
        { duration: 3000 }
      )      

      // redirect to dashboard page after successful login
      navigate("/dashboard",{ replace: true });

      // eslint-disable-next-line @typescript-eslint/no-unused-vars
    } catch (error: unknown) {
      // Clear fields on error
      setFormData({ email: "", password: "" })
    } finally {
      // 3. Ensure loading is set to false regardless of outcome
      setIsLoading(false)
    }
  }

  const handleGoogleLogin = (): void => {            
      window.location.href = import.meta.env.VITE_API_GOOGLE_OAUTH_LOGIN_URL
  }

  const handleGithubLogin = (): void => {
    window.location.href = import.meta.env.VITE_API_GITHUB_OAUTH_LOGIN_URL
  }

  return (
    <div className="flex flex-col items-center px-6 py-4 gap-16">

      <section className="max-w-xl w-full flex flex-col items-center gap-8">

        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col gap-8 w-full">

          {/* Header */}
          <div className="text-center flex flex-col gap-3">
            <h1 className="text-3xl md:text-4xl font-extrabold">
              Welcome Back
            </h1>
            <p className="text-sm opacity-80">
              Login to continue to Gen-Auth
            </p>
          </div>

          {/* Email / Password Form */}
          <form onSubmit={handleSubmit} className="flex flex-col gap-6">

            {/* Email */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Email</label>
              <input
                type="email"
                name="email"
                required
                placeholder="john.doe@example.com"
                value={formData.email}
                onChange={handleChange}
                className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
              />
            </div>

            {/* Password */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Password</label>

              <div className="relative">
                <input
                  type={showPassword ? "text" : "password"}
                  name="password"
                  required
                  placeholder="Enter your password"
                  value={formData.password}
                  onChange={handleChange}
                  className="brutal-box brutal-sm px-4 py-3 w-full pr-12 focus:outline-none"
                />

                <button
                  type="button"
                  onClick={() => setShowPassword((prev) => !prev)}
                  className="absolute right-3 top-1/2 -translate-y-1/2 text-sm font-bold cursor-pointer select-none"
                >
                  {showPassword ? "🙈" : "👁"}
                </button>
              </div>
            </div>

            {/* Submit */}
            <button
              type="submit"
              disabled={isLoading}
              className={`brutal-box brutal-sm font-bold h-11 transition-all ${
                isLoading 
                ? "bg-gray-300 cursor-not-allowed opacity-70" 
                : "brutal-press cursor-pointer bg-yellow-400 text-black"
              }`}
            >
              {isLoading ? "Please wait..." : "Login"}
            </button>

          </form>

          {/* Forgot Password */}
          <div className="text-right">
            <button
              type="button"
              className="text-sm font-bold underline underline-offset-4 cursor-pointer"
            >
              Forgot Password?
            </button>
          </div>

          {/* Divider */}
          <div className="border-t-2 border-black"></div>

          {/* OAuth Section */}
          <div className="flex flex-col gap-4">

            <button
              type="button"
              onClick={handleGoogleLogin}
              className="brutal-box brutal-sm brutal-press cursor-pointer bg-white text-black font-bold h-11"
            >
              Continue with Google
            </button>

            <button
              type="button"
              onClick={handleGithubLogin}
              className="brutal-box brutal-sm brutal-press cursor-pointer bg-black text-white dark:bg-white dark:text-black font-bold h-11"
            >
              Continue with GitHub
            </button>

          </div>

          {/* Redirect */}
          <div className="text-center pt-2">
            <span className="text-sm opacity-80">
              Don’t have an account?{" "}
            </span>
            <Link
              to="/signup"
              className="font-bold underline underline-offset-4"
            >
              Sign Up
            </Link>
          </div>

        </div>

      </section>

    </div>
  )
}

export default Login