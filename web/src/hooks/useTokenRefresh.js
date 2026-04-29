import { useEffect, useRef, useCallback } from "react";
import { useAuthContext } from "@asgardeo/auth-react";

/**
 * Hook personalizado para refrescar el token automáticamente antes de que expire
 * @param {number} refreshBeforeExpiry - Tiempo en milisegundos antes de la expiración para refrescar (default: 5 minutos)
 */
const useTokenRefresh = (refreshBeforeExpiry = 5 * 60 * 1000) => {
  const { state, getAccessToken, refreshAccessToken, getDecodedIDToken } = useAuthContext();
  const refreshTimerRef = useRef(null);

  const decodeJWT = useCallback((token) => {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      return JSON.parse(jsonPayload);
    } catch (error) {
      console.error("Error decoding JWT:", error);
      return null;
    }
  }, []);

  const scheduleTokenRefresh = useCallback(async () => {
    try {
      const token = await getAccessToken();
      if (!token) return;

      const decoded = decodeJWT(token);
      if (!decoded || !decoded.exp) {
        console.warn("Token no tiene campo de expiración");
        return;
      }

      // Calcular tiempo hasta la expiración en milisegundos
      const expirationTime = decoded.exp * 1000;
      const currentTime = Date.now();
      const timeUntilExpiry = expirationTime - currentTime;

      // Si el token ya expiró, refrescarlo inmediatamente
      if (timeUntilExpiry <= 0) {
        console.log("Token expirado, refrescando inmediatamente...");
        await refreshAccessToken();
        scheduleTokenRefresh(); // Reprogramar
        return;
      }

      // Calcular cuándo refrescar (antes de que expire)
      const timeUntilRefresh = Math.max(0, timeUntilExpiry - refreshBeforeExpiry);

      console.log(
        `Token expira en ${Math.round(timeUntilExpiry / 1000 / 60)} minutos. ` +
        `Programando refresh en ${Math.round(timeUntilRefresh / 1000 / 60)} minutos.`
      );

      // Limpiar el timer anterior si existe
      if (refreshTimerRef.current) {
        clearTimeout(refreshTimerRef.current);
      }

      // Programar el refresh
      refreshTimerRef.current = setTimeout(async () => {
        try {
          console.log("Refrescando token automáticamente...");
          await refreshAccessToken();
          console.log("Token refrescado exitosamente");
          
          // Reprogramar el siguiente refresh
          scheduleTokenRefresh();
        } catch (error) {
          console.error("Error al refrescar token automáticamente:", error);
        }
      }, timeUntilRefresh);

    } catch (error) {
      console.error("Error al programar refresh de token:", error);
    }
  }, [getAccessToken, refreshAccessToken, decodeJWT, refreshBeforeExpiry]);

  useEffect(() => {
    if (state.isAuthenticated) {
      scheduleTokenRefresh();
    }

    // Limpiar el timer al desmontar
    return () => {
      if (refreshTimerRef.current) {
        clearTimeout(refreshTimerRef.current);
      }
    };
  }, [state.isAuthenticated, scheduleTokenRefresh]);

  // Refrescar token manualmente si es necesario
  const manualRefresh = useCallback(async () => {
    try {
      await refreshAccessToken();
      scheduleTokenRefresh(); // Reprogramar después del refresh manual
      return true;
    } catch (error) {
      console.error("Error en refresh manual:", error);
      return false;
    }
  }, [refreshAccessToken, scheduleTokenRefresh]);

  return { manualRefresh };
};

export default useTokenRefresh;
