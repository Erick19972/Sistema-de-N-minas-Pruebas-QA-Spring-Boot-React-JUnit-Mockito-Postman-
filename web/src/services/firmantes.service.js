import { axiosInstance } from "@utils/axios.config";

const url = {
  firmantes: `/recursos_humanos/documentos/firma-electronica/firmantes`,
  eliminarFirmante: (idFirmante) => `/recursos_humanos/documentos/firma-electronica/firmantes/${idFirmante}`,
  listadoFirmantes: `/recursos_humanos/documentos/firma-electronica/firmantes`,
  firmantesDocumentoEspecifico: (tipoDocumentoId) => `/recursos_humanos/documentos/firma-electronica/firmantes?tipo_documento_id=${tipoDocumentoId}`,
};


export const firmantesService = {
  crearFirmantes: async (data) => {
    try {
      const response = await axiosInstance.post(url.firmantes, data, {
        headers: {
          "Content-Type": "application/json",
        },
      });
      return response.data;
    } catch (e) {
      console.error("Error al crear el registro del firmante:", e);
      throw e;
    }
  },

  actualizarFirmantes: async (data) => {
    try {
      const response = await axiosInstance.put(url.firmantes, data, {
        headers: {
          "Content-Type": "application/json",
        },
      });
      return response.data;
    } catch (e) {
      console.error("Error al actualizar el registro del firmante:", e);
      throw e;
    }
  },

  eliminarFirmante: async (idFirmante) => {
    try {
      const response = await axiosInstance.delete(url.eliminarFirmante(idFirmante));
      console.log('Firmante eliminado:', response.data);
      return response.data;
    } catch (e) {
      console.error('Error al eliminar firmante:', e);
      throw e;
    }
  },

  consultarFirmante: async (idFirmante) => {
    try {
      const response = await axiosInstance.get(url.eliminarFirmante(idFirmante), {
        headers: {
          "Content-Type": "application/json",
        },
      });
      return response.data;
    } catch (e) {
      console.error("Error al consultar el registro del firmante:", e);
      throw e;
    }
  },

  listadoFirmantes: async () => {
    try {
      const response = await axiosInstance.get(url.listadoFirmantes, {
        headers: {
          "Content-Type": "application/json",
        },
      }); 
      return response.data;
    } catch (e) {
      console.error("Error al consultar listado de firmantes:", e);
      throw e;
    }
  },

  firmantesDocumentoEspecifico: async (tipoDocumentoId) => {
    try {
      const response = await axiosInstance.get(url.firmantesDocumentoEspecifico(tipoDocumentoId), {
        headers: {
          "Content-Type": "application/json",
        },
      });
      return response.data;
    } catch (e) {
      console.error("Error al consultar documento especifico:", e);
      throw e;
    }
  },
}


