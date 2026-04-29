import { axiosInstance } from "@utils/axios.config";

const sincronizarRelojChecador = async (payload, idUsuario) => {
  return axiosInstance
    .post(
      `/recursos_humanos/reloj-checador/attendance/procesar?idUsuario=${idUsuario}`,
      payload
    )
    .then((response) => response.data)
    .catch((error) => {
      console.error("Error al sincronizar reloj checador:", error);
      throw error;
    });
};

const getRelojChecadorSincronizar = async (
  page = 0,
  size = 10,
  fechaInicio,
  fechaFin
) => {
  let url = `/recursos_humanos/reloj-checador/sincronizacion?page=${page}&size=${size}&sort=id,desc`;
  if (fechaInicio) {
    url += `&desde=${fechaInicio}`;
  }
  if (fechaFin) {
    url += `&hasta=${fechaFin}`;
  }
  return axiosInstance
    .get(url)
    .then((response) => response.data)
    .catch((error) => {
      console.error("Error al obtener reloj checador:", error);
      throw error;
    });
};

export const relojChecadorService = {
  sincronizarRelojChecador,
  getRelojChecadorSincronizar,
};
