import { axiosInstance } from "@utils/axios.config";

const BASE_URL = `/recursos_humanos/api/formatos/fup`;
const CATALOGOS_URL = `/recursos_humanos/catalogos-tipo-nomina`;
const PLAZAS_URL = `/recursos_humanos/nomina-motor-utilerias`;

export const fupService = {
  getOptions: async () => {
    try {
      const response = await axiosInstance.get(`${BASE_URL}/obtener/lista`);
      return response.data;
    } catch (error) {
      console.error("Error al obtener opciones:", error);
      throw error;
    }
  },

  getDocument: async (file) => {
    try {
      const formData = new FormData();
      formData.append("file", file);

      const response = await axiosInstance.post(
        `${BASE_URL}/cargar/documento`,
        formData
      );
      return response.data;
    } catch (error) {
      console.error("Error al cargar documento:", error);
      throw error;
    }
  },

  guardarFUP: async (data) => {
    try {
      const response = await axiosInstance.post(
        `${BASE_URL}/guardar-fup`,
        data
      );
      return response.data;
    } catch (error) {
      if (error.response) {
        console.error("📛 Error del servidor:", error.response.data);
        throw new Error(
          "❌ Error del servidor: " + JSON.stringify(error.response.data)
        );
      } else if (error.request) {
        console.error("📡 No hubo respuesta del servidor:", error.request);
        throw new Error("❌ No hubo respuesta del servidor");
      } else {
        console.error("💥 Error inesperado:", error.message);
        throw new Error("❌ Error inesperado: " + error.message);
      }
    }
  },

  getFUPPorRFCyTramite: async (rfc, tramiteId) => {
    try {
      const response = await axiosInstance.get(
        `${BASE_URL}/rfc/${rfc}/tramite-id/${tramiteId}`
      );
      return response.data;
    } catch (error) {
      console.error(
        `Error al obtener FUP por RFC (${rfc}) y trámite ID (${tramiteId}):`,
        error
      );
      throw error;
    }
  },

  getCategoriasCAT: async () => {
    try {
      const response = await axiosInstance.get(
        `${CATALOGOS_URL}/cat-tipo-categoria`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener categorías CAT:", error);
      throw error;
    }
  },

  getClavesFederales: async () => {
    try {
      const response = await axiosInstance.get(
        `${CATALOGOS_URL}/cat-tipo-clave`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener claves federales:", error);
      throw error;
    }
  },

  getTiposPuesto: async () => {
    try {
      const response = await axiosInstance.get(
        `${CATALOGOS_URL}/cat-tipo-puesto`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener tipos de puesto:", error);
      throw error;
    }
  },

  getListaPlazas: async () => {
    try {
      const response = await axiosInstance.get(
        `${PLAZAS_URL}/cat-plazas?page=3&size=2000`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener la lista de plazas:", error);
      throw error;
    }
  },

  getPlazaPorId: async (id) => {
    try {
      const response = await axiosInstance.get(
        `${PLAZAS_URL}/cat-plazas/${id}`
      );
      return response.data;
    } catch (error) {
      console.error(`Error al obtener la plaza con ID ${id}:`, error);
      throw error;
    }
  },

  actualizarFUP: async (data) => {
    try {
      const response = await axiosInstance.put(`${BASE_URL}`, data);
      return response.data;
    } catch (error) {
      if (error.response) {
        console.error("📛 Error al actualizar FUP:", error.response.data);
        throw new Error(
          "❌ Error al actualizar FUP: " + JSON.stringify(error.response.data)
        );
      } else if (error.request) {
        console.error("📡 No hubo respuesta del servidor:", error.request);
        throw new Error("❌ No hubo respuesta del servidor");
      } else {
        console.error("💥 Error inesperado:", error.message);
        throw new Error("❌ Error inesperado: " + error.message);
      }
    }
  },

  getClavesFederalesDesdeCatPuestos: async () => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/nomina-motor-cat-puestos/clave-federal`
      );
      return response.data;
    } catch (error) {
      console.error(
        "Error al obtener claves federales desde cat-puestos:",
        error
      );
      throw error;
    }
  },

  getPuestosPorClaveFederal: async (cveFederal) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/nomina-motor-cat-puestos/clave-federal/${cveFederal}/puestos`
      );
      return response.data;
    } catch (error) {
      console.error(
        `Error al obtener puestos para la clave federal ${cveFederal}:`,
        error
      );
      throw error;
    }
  },

  getCategoriasPorClaveYPuesto: async (cveFederal, idPuesto) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/nomina-motor-cat-puestos/clave-federal/${cveFederal}/puestos/${idPuesto}/categorias`
      );
      return response.data;
    } catch (error) {
      console.error(
        `Error al obtener categorías para clave ${cveFederal} y puesto ${idPuesto}:`,
        error
      );
      throw error;
    }
  },

  eliminarDatoFup: async ({ tipoDatoFup, fupId, idDatoFupSel }) => {
    try {
      const response = await axiosInstance.delete(`${BASE_URL}/datos-fup`, {
        data: {
          tipoDatoFup,
          fupId,
          idDatoFupSel,
        },
      });
      return response.data;
    } catch (error) {
      console.error(
        "❌ Error al eliminar el dato del FUP:",
        error.response || error
      );
      throw error;
    }
  },

  getCentrosDeTrabajo: async () => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/nomina-motor-centros-trabajo/`
      );
      return response.data;
    } catch (error) {
      console.error("❌ Error al obtener centros de trabajo:", error);
      throw error;
    }
  },

  getPlazasPorEmpleadoId: async (empleadoId) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/empleados/${empleadoId}/plazas`
      );
      return response.data;
    } catch (error) {
      console.error(
        `❌ Error al obtener plazas para el empleado ID ${empleadoId}:`,
        error
      );
      throw error;
    }
  },

  getPlazasHistoricas: async (plazaId) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/api/plazas/${plazaId}/empleados/historicos`
      );
      return response.data;
    } catch (error) {
      console.error("❌ Error al obtener plazas históricas:", error);
      throw error;
    }
  },

  getEmpleadoPorRFC: async (rfc) => {
    try {
      const response = await axiosInstance.get(`/recursos_humanos/empleados`, {
        params: { rfc },
      });
      return response.data;
    } catch (error) {
      console.error(`❌ Error al obtener el empleado por RFC ${rfc}:`, error);
      throw error;
    }
  },

  getPlazasHistoricasPorEmpleadoId: async (empleadoId) => {
    try {
      const response = await axiosInstance.get(
        `recursos_humanos/empleados/${empleadoId}/capital-humano/plazas/historicos`
      );
      return response.data;
    } catch (error) {
      console.error(
        `❌ Error al obtener plazas históricas para empleado ID ${empleadoId}:`,
        error
      );
      throw error;
    }
  },

  getTipoMovimientoByTipoId: async (tipoId) => {
    try {
      const { data } = await axiosInstance.get(
        `recursos_humanos/api/tipo-movimiento/${tipoId}/motivos-movimiento`
      );
      return data;
    } catch (error) {
      console.error("Error al obtener el motivo del movimiento:", error);
    }
  },
};
export default fupService;
