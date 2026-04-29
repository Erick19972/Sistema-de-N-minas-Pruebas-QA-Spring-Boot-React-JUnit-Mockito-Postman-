import axios from "axios";

export const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_BACKEND_URL,
});

let isRefreshing = false;
let failedQueue = [];

const processQueue = (error, token = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });
  failedQueue = [];
};

export const setupAxiosInterceptors = (getAccessToken, refreshToken) => {
  // Request interceptor - añade el token a cada petición
  axiosInstance.interceptors.request.use(
    async (config) => {
      try {
        const token = await getAccessToken();
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
      } catch (error) {
        console.error("Error getting access token:", error);
      }
      return config;
    },
    (error) => Promise.reject(error)
  );

  // Response interceptor - maneja la renovación del token
  axiosInstance.interceptors.response.use(
    (response) => response,
    async (error) => {
      const originalRequest = error.config;

      // Si el error es 401 y no hemos intentado refrescar el token
      if (error.response?.status === 401 && !originalRequest._retry) {
        if (isRefreshing) {
          // Si ya estamos refrescando, añadimos la petición a la cola
          return new Promise((resolve, reject) => {
            failedQueue.push({ resolve, reject });
          })
            .then((token) => {
              originalRequest.headers.Authorization = `Bearer ${token}`;
              return axiosInstance(originalRequest);
            })
            .catch((err) => Promise.reject(err));
        }

        originalRequest._retry = true;
        isRefreshing = true;

        try {
          // Intentamos refrescar el token usando refreshToken de Asgardeo
          if (refreshToken) {
            await refreshToken();
            const newToken = await getAccessToken();
            
            processQueue(null, newToken);
            originalRequest.headers.Authorization = `Bearer ${newToken}`;
            
            return axiosInstance(originalRequest);
          } else {
            throw new Error("No refresh token function available");
          }
        } catch (refreshError) {
          processQueue(refreshError, null);
          // Si falla el refresh, redirigir al login
          console.error("Token refresh failed:", refreshError);
          
          // Aquí podrías disparar un evento para cerrar sesión
          if (typeof window !== "undefined") {
            window.dispatchEvent(new Event("session-expired"));
          }
          
          return Promise.reject(refreshError);
        } finally {
          isRefreshing = false;
        }
      }

      return Promise.reject(error);
    }
  );
};

export const createAxiosWithToken = async (getAccessToken) => {
  const instance = axios.create({
    baseURL: import.meta.env.VITE_BACKEND_URL,
  });

  instance.interceptors.request.use(
    async (config) => {
      const token = await getAccessToken();
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    },
    (error) => Promise.reject(error)
  );

  return instance;
};
