import { useEffect, useRef, useState } from "react";
import { Navigate, Outlet } from "react-router";
import { useAuth } from "./UserAuth";

export default function RequireAuth() {
  const { isAuthenticated, authStatus, getNewAccessToken } = useAuth();

  const hasTriedRefresh = useRef(false);
  const [checking, setChecking] = useState(true);

  useEffect(() => {
    const verifySession = async () => {
      // Only attempt refresh once on mount
      if (!hasTriedRefresh.current) {
        hasTriedRefresh.current = true;

        try {
          await getNewAccessToken();
        } catch {
          // ignore — anonymous is fine
        } finally {
          setChecking(false);
        }
      }
    };

    verifySession();
  }, [getNewAccessToken]);

  // While verifying session
  if (authStatus === "authenticating" || checking) {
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
    );
  }

  // If no session after refresh attempt
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
}