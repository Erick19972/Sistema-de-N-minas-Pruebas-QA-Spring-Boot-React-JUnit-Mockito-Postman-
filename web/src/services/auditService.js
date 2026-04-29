import { axiosInstance } from "@utils/axios.config";

export const sendAuditLog = async ({
  accion,
  detalle = "",
  datoAnterior = null,
  datoNuevo = null,
}) => {
  try {
    await axiosInstance.post("/api/audit", {
      timestamp: new Date().toISOString(),
      user: localStorage.getItem("username") || "desconocido",
      pantalla: window.location.pathname,
      accion,
      detalle,
      datoAnterior,
      datoNuevo,
    });
  } catch (error) {
    console.error("Error enviando auditoría:", error);
  }
};
