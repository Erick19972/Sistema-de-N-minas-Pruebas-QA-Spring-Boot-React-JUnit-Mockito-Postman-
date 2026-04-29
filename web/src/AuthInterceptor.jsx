import { useEffect, useCallback } from "react";
import { useAuthContext } from "@asgardeo/auth-react";
import { setupAxiosInterceptors } from "@utils/axios.config";
import useTokenRefresh from "@hooks/useTokenRefresh";

const AuthInterceptor = ({ children }) => {
  const { state, getAccessToken, refreshAccessToken, signOut } = useAuthContext();
  
  // Hook para refrescar el token automáticamente antes de que expire
  useTokenRefresh();

  // Función para refrescar el token
  const handleRefreshToken = useCallback(async () => {
    try {
      await refreshAccessToken();
      console.log("Token refreshed successfully");
    } catch (error) {
      console.error("Failed to refresh token:", error);
      // Si falla el refresh, cerrar sesión
      await signOut();
    }
  }, [refreshAccessToken, signOut]);

  useEffect(() => {
    if (state.isAuthenticated) {
      setupAxiosInterceptors(getAccessToken, handleRefreshToken);
    }
  }, [state.isAuthenticated, getAccessToken, handleRefreshToken]);

  // Escuchar evento de sesión expirada
  useEffect(() => {
    const handleSessionExpired = () => {
      console.log("Session expired, signing out...");
      signOut();
    };

    window.addEventListener("session-expired", handleSessionExpired);
    return () => {
      window.removeEventListener("session-expired", handleSessionExpired);
    };
  }, [signOut]);

  return children;
};

export default AuthInterceptor;