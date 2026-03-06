import { useAuthStore } from "@/auth/store";
import axios, { AxiosError } from "axios";

const apiClient = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_BACKEND_URL || "http://localhost:8080",
  headers: {
    "Content-Type": "application/json",
  },
  withCredentials: true, // Include cookies in requests for session management
  timeout: 5000, // Optional request timeout
});

// ------------------------------
// REQUEST INTERCEPTOR
// ------------------------------
apiClient.interceptors.request.use((config) => {
  // Runs BEFORE every outgoing HTTP request

  const accessToken = useAuthStore.getState().accessToken;

  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }

  // Must return config so axios continues the request pipeline
  return config;
});

// ------------------------------
// RESPONSE INTERCEPTOR
// ------------------------------

// Structure for queued failed requests
// Each stored request keeps its own resolve/reject handlers
type FailedRequest = {
  resolve: (token: string) => void;
  reject: (error: unknown) => void;
};

// Ensure ONLY ONE refreshToken request runs at a time
let isRefreshing = false;

// Queue to temporarily hold requests that fail with 401
// These will wait until refresh finishes
let failedQueue: FailedRequest[] = [];

// Utility function:
// Resolves all queued requests if refresh succeeded
// Rejects them if refresh failed
const processQueue = (
  error: unknown,
  token: string | null = null
): void => {
  failedQueue.forEach((promise) => {
    if (error) {
      promise.reject(error);
    } else if (token) {
      promise.resolve(token);
    }
  });

  failedQueue = [];
};

// ------------------------------
// RESPONSE INTERCEPTOR CORE LOGIC
// ------------------------------
apiClient.interceptors.response.use(
  // If response is successful (2xx) → return normally
  (response) => response,

  // If response fails → this function executes
  async (error: AxiosError) => {
    // Store original request config
    // Allows retrying the same request later
    const originalRequest = error.config ;

    // Reject immediately if no request config exists
    if (!originalRequest) {
      return Promise.reject(error);
    }

    const status = error.response?.status;
    const requestUrl = originalRequest.url || "";

    // ------------------------------------------
    // 1️⃣ If NOT 401 → reject immediately
    // ------------------------------------------
    if (status !== 401) {
      return Promise.reject(error);
    }

    // ------------------------------------------
    // 2️⃣ If LOGIN endpoint fails → DO NOT refresh
    // Let UI handle bad credentials
    // ------------------------------------------
    if (requestUrl.includes("/auth/login")) {
      return Promise.reject(error);
    }

    // ------------------------------------------
    // 3️⃣ If REFRESH endpoint itself fails
    // → logout user and reject
    // ------------------------------------------
    if (requestUrl.includes("/auth/refresh")) {
      await useAuthStore.getState().logout();
      return Promise.reject(error);
    }

    // ------------------------------------------
    // 4️⃣ Prevent infinite retry loops
    // ------------------------------------------
    if (originalRequest._retry) {
      return Promise.reject(error);
    }

    // 5️⃣ If refresh already running → queue request
    if (isRefreshing) {
      return new Promise<string>((resolve, reject) => {
        failedQueue.push({ resolve, reject });
      })
        .then((token) => {
          originalRequest.headers = originalRequest.headers ?? {};
          originalRequest.headers.Authorization = `Bearer ${token}`;
          return apiClient(originalRequest);
        })
        .catch((err) => Promise.reject(err));
    }

    // 6️⃣ Trigger refresh via STORE (single authority)
    originalRequest._retry = true;
    isRefreshing = true;

    try {
      await useAuthStore.getState().getNewAccessToken();

      const newToken = useAuthStore.getState().accessToken;

      if (!newToken) {
        throw new Error("Refresh succeeded but accessToken is null");
      }

      // Resolve all queued requests
      processQueue(null, newToken);

      // Attach new token and retry original request
      originalRequest.headers = originalRequest.headers ?? {};
      originalRequest.headers.Authorization = `Bearer ${newToken}`;

      return apiClient(originalRequest);

    } catch (refreshError) {
      // Reject all queued requests
      processQueue(refreshError, null);

      // Clear auth state (refresh token invalid/expired)
      await useAuthStore.getState().logout();

      return Promise.reject(refreshError);
    } finally {
      // Release refresh lock
      isRefreshing = false;
    }
  }
);

export default apiClient;