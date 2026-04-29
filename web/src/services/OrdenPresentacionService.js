import { ConstructionOutlined } from "@mui/icons-material";
import { axiosInstance } from "@utils/axios.config";

const BASE_URL = `/recursos_humanos/api/orden-docente`;

export const ordenPresentacionService = {
  createOrden: async (data) => {
    try {
      const response = await axiosInstance.post(BASE_URL, data);
      return response.data;
    } catch (e) {
      console.error("Error al crear la orden:", e);
      throw e;
    }
  },

  editOrden: async (data) => {
    try {
      const response = await axiosInstance.put(BASE_URL, data);
      return response.data;
    } catch (e) {
      console.error("Error al editar la orden:", e);
      throw e;
    }
  },

  getOrden: async (rfc, idTramiteEmpleado) => {
    try {
      const response = await axiosInstance.get(
        `${BASE_URL}?rfc=${rfc}&idTramiteEmpleado=${idTramiteEmpleado}`
      );
      return response.data;
    } catch (e) {
      console.error(
        "Error al traer orden asignada al idTramiteEmpleado y RFC",
        e
      );
      return null;
    }
  },

  deleteOrden: async (rfc, idTramiteEmpleado) => {
    try {
      await axiosInstance.delete(
        `${BASE_URL}?rfc=${rfc}&idTramiteEmpleado=${idTramiteEmpleado}`
      );
    } catch (e) {
      console.erorr(
        "Error al intentar eliminar orden por idTramiteEmpleado y RFC"
      );
      throw e;
    }
  },
};
