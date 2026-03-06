import apiClient from "@/config/ApiClient";
import type LoginFormData from "@/models/LoginFormData";
import type SignupFormData from "@/models/SignupFormData";

class AuthService {

    // Register a new user
    registerUser = async (formData: SignupFormData) => {
        try {
            const response = await apiClient.post("/auth/register", formData);
            return response.data; // Return the response data to the caller

        } catch (error) {
            console.error("Error during registration:", error);
            throw error;
        }
    }

    // Login user
    loginUser = async (formData: LoginFormData) => {
        try {
            const response = await apiClient.post("/auth/login", formData);
            return response.data; // Return the response data to the caller

        } catch (error) {
            console.error("Error during login:", error);
            throw error;
        }
    }


    // Get new Refresh token
    refreshToken = async () => {
        const response = await apiClient.post("/auth/refresh")
        return response.data
    }

    // Logout user
    logoutUser = async () => {
        await apiClient.post("/auth/logout")
    }

}
// Export a single instance
export const authService = new AuthService();

// Correct Flow (Enterprise Pattern)
// User logs in
// Backend:
// Returns accessToken in body
// Sets refreshToken in HTTP-only cookie
// Frontend:
// Stores accessToken in Zustand
// Every request:
// Attach Authorization header
// If 401:
// Call /auth/refresh
// Backend reads refresh cookie
// Returns new access token
// Update Zustand
// Retry original request
// If refresh fails:
// Clear store
// Redirect to login
// That’s the complete lifecycle.