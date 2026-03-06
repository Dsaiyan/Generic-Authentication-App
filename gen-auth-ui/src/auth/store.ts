import type LoginFormData from "@/models/LoginFormData";
import type User from "@/models/User";
import { authService } from "@/services/AuthService";
import { create } from "zustand";
import { persist } from "zustand/middleware";


type AuthStatus = "idle" | "authenticating" | "authenticated" | "anonymous";

// Login/refresh-token incomming response 
type LoginResponseData ={
  accessToken:string,
  user:User
}

let refreshPromise: Promise<void> | null = null;

// global auth state
type AuthState = {
  accessToken: string | null
  user: User | null
  authStatus: AuthStatus

  login: (data: LoginFormData) => Promise<LoginResponseData>
  logout: () => Promise<void>
  setAccessToken: (token: string) => void
  setAuthenticating: () => void
  setUser: (user : User) => void
  getNewAccessToken: () => Promise<void>
}

// manage global state logic here
export const useAuthStore = create<AuthState>()(persist((set,get) => ({
  accessToken: null,
  user: null,
  authStatus: "anonymous",
  
  setAuthenticating: () =>
    set({ authStatus: "authenticating" }),
  
  setAccessToken: (token: string) =>
    set((state) => ({
        accessToken: token,
        authStatus: state.user ? "authenticated" : "anonymous",
    })),
  
  setUser: (user: User) =>
    set((state) => ({
      ...state,
      user,
      authStatus: "authenticated"
    })),
  
  login: async (data: LoginFormData) =>{
    // Set status to authenticating before the API call
    set({ authStatus: "authenticating" });

    try {
      // call backend to get login response
      const response : LoginResponseData = await authService.loginUser(data)

      // Update the state with the new data
      set({
        accessToken: response.accessToken,
        user: response.user,
        authStatus: "authenticated",
      });

      return response; // Return data so the UI component can redirect or show success
      
    } catch (error) {
      // Reset state on failure
      set({ 
        accessToken: null, 
        user: null, 
        authStatus: "anonymous" 
      });
      console.error("Login API failed:", error);
      throw error; // Re-throw so the UI can handle the error message
    }
  },

  logout: async () =>{
    try{
      // Call backend to clear refresh cookie
      await authService.logoutUser()
    }
    catch(error){
      console.error("Logout API failed:", error)
      // Even if backend fails, we still clear local state
      // because access token must never remain usable          
    }
    finally{
      // Always clear client state
      set({
        accessToken: null,
        user: null,
        authStatus: "anonymous",
      })
    }
  },

  getNewAccessToken: async () => {
    if (refreshPromise) {
      return refreshPromise;
    }

    refreshPromise = (async () => {
      if (get().authStatus !== "authenticating") {
        set({ authStatus: "authenticating" });
      }

      try {
        const response: LoginResponseData = await authService.refreshToken();

        set({
          accessToken: response.accessToken,
          user: response.user,
          authStatus: "authenticated",
        });
      } catch (error) {
        set({
          accessToken: null,
          user: null,
          authStatus: "anonymous",
        });

        console.error("Failed to get new Access Token:", error);
        throw error;
      } finally {
        refreshPromise = null;
      }
    })();
    return refreshPromise;
  }

}),
  {
    name: "auth-storage", // localStorage key
    partialize: (state) => ({
      accessToken: state.accessToken,
      user: state.user,
      authStatus: state.authStatus,
    }),
  }
  )
)