import type SignupFormData from "@/models/SignupFormData";
import { authService } from "@/services/AuthService";
import validateSignup from "@/utilities/validateSignup";
import { useState } from "react";
import toast from "react-hot-toast";
import { Link, useNavigate } from "react-router";


function Signup() {
  
  const [formData, setFormData] = useState<SignupFormData>({
    firstName: "",
    lastName: "",
    email: "",
    password: "",
    gender: ""
  })

  const [isLoading, setIsLoading] = useState(false);
  const navigate = useNavigate()

  // Handle input changes for both text inputs and select dropdown
  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    const { name, value } = e.target

    setFormData((prev) => ({
      ...prev,
      [name as keyof SignupFormData]: value
    }))
  }

  // Handle form submission
  const handleFormSubmit = async (e: React.SubmitEvent<HTMLFormElement>) => {

    e.preventDefault();
    console.log(formData)
    // Run Client-side Validation
    const validationError = validateSignup(formData);
    if (validationError) {
      toast.error(validationError);
      return; // Stop here
    }

    setIsLoading(true);

    try {
      // Wrap the API call in toast.promise to handle success, error, loading
      await toast.promise(
        authService.registerUser(formData),
        {
          loading: 'Creating your account...',
          success: 'Registration successful! Redirecting...',
          error: (err) => {
            if (err.response?.data?.message) return err.response.data.message;
            if (err.request) return "Network error. Please try again.";
            return "Unexpected error occurred.";
          }
        },
        { duration: 4000 }
      );

      // Clear form on success
      setFormData({
        firstName: "",
        lastName: "",
        email: "",
        password: "",
        gender: ""
      });

      // redirect to login page after successful registration
      setTimeout(() => {
        navigate("/login",{ replace: true });
      }, 2000);

    } catch (error: unknown) {
      console.log(error)
      // Clear sensitive fields on error if preferred
      setFormData((prev) => ({ ...prev, password: "" }));
    } finally {
      // Reset loading state
      setIsLoading(false);
    }
  }

  return (
    <div className="flex flex-col items-center px-6 py-4 gap-16">
      <section className="max-w-xl w-full flex flex-col items-center gap-8">
        <div className="brutal-box brutal-lg brutal-surface px-10 py-12 flex flex-col gap-8 w-full">
          
          {/* Header */}
          <div className="text-center flex flex-col gap-3">
            <h1 className="text-3xl md:text-4xl font-extrabold">
              Create Account
            </h1>
            <p className="text-sm opacity-80">
              Join Gen-Auth and secure your ecosystem
            </p>
          </div>

          {/* Form */}
          <form onSubmit={handleFormSubmit} className="flex flex-col gap-6">

            {/* First + Last Name Row */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">

              <div className="flex flex-col gap-2">
                <label className="font-bold text-sm">First Name</label>
                <input
                  type="text"
                  name="firstName"
                  required
                  placeholder="John"
                  value={formData.firstName}
                  onChange={handleInputChange}
                  className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
                />
              </div>

              <div className="flex flex-col gap-2">
                <label className="font-bold text-sm">Last Name</label>
                <input
                  type="text"
                  name="lastName"
                  required
                  placeholder="Doe"
                  value={formData.lastName}
                  onChange={handleInputChange}
                  className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
                />
              </div>

            </div>

            {/* Email */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Email</label>
              <input
                type="email"
                name="email"
                required
                placeholder="john.doe@example.com"
                value={formData.email}
                onChange={handleInputChange}
                className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
              />
            </div>

            {/* Password */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Password</label>
              <input
                type="password"
                  name="password"
                  required
                  placeholder="Enter a strong password"
                  value={formData.password}
                  onChange={handleInputChange}
                  className="brutal-box brutal-sm px-4 py-3 w-full focus:outline-none"
                />
            </div>

            {/* Gender Dropdown */}
            <div className="flex flex-col gap-2">
              <label className="font-bold text-sm">Gender</label>
              <select
                name="gender"
                required
                value={formData.gender}
                onChange={handleInputChange}
                className="brutal-box brutal-sm px-4 py-3 w-full cursor-pointer bg-white focus:outline-none"
              >
                <option value="">Select Gender</option>
                <option value="Male">Male</option>
                <option value="Female">Female</option>
                <option value="Other">Other</option>
              </select>
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={isLoading}
              className={`brutal-box brutal-sm font-bold h-11 transition-all ${
                isLoading 
                ? "bg-gray-300 cursor-not-allowed opacity-70" 
                : "brutal-press cursor-pointer bg-yellow-400 text-black"
              }`}
            >
              {isLoading ? "Please wait..." : "Create Account"}
            </button>
          </form>

          {/* Redirect */}
          <div className="text-center pt-2">
            <span className="text-sm opacity-80">
              Already have an account?{" "}
            </span>
            <Link
              to="/login"
              className="font-bold underline underline-offset-4"
            >
              Login
            </Link>
          </div>

        </div>
      </section>
    </div>
  )
}

export default Signup