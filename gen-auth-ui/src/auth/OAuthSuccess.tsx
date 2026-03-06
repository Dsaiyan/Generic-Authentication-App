import { useAuth } from "@/auth/UserAuth";
import { useEffect } from "react";
import { useNavigate } from "react-router";

const OAuthSuccess = () => {
  const { getNewAccessToken } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    const initializeAuth = async () => {
      try {
        await getNewAccessToken(); // uses refresh cookie
        navigate("/dashboard", { replace: true });
      } catch (error) {
        console.error("OAuth initialization failed:", error);
        navigate("/login", { replace: true });
      }
    };

    initializeAuth();
  }, [getNewAccessToken, navigate]);

  return (
    <div className="flex h-screen items-center justify-center bg-white">
        <div className="border-4 border-black p-8 text-center">
          <h1 className="text-3xl font-extrabold tracking-tight uppercase">
            Authenticating
          </h1>

          <div className="mt-6 flex items-center justify-center gap-2">
            <div className="w-4 h-4 bg-black animate-bounce" />
            <div className="w-4 h-4 bg-black animate-bounce [animation-delay:150ms]" />
            <div className="w-4 h-4 bg-black animate-bounce [animation-delay:300ms]" />
          </div>

          <p className="mt-6 text-sm font-mono uppercase tracking-widest">
            Verifying Token...
          </p>
        </div>
      </div>
  ) ;
};

export default OAuthSuccess;