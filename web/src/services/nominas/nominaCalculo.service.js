import { axiosInstance } from "@utils/axios.config";

const nominaCalculoService = {
  updateStatusForJob: async (jobId, nuevoStatus) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina-jobs/${jobId}/business-status`,
        { status: nuevoStatus }
      );
      return response.data;
    } catch (error) {
      console.error("Error al actualizar el estatus del job:", error);
      throw error;
    }
  },
  updateConceptosStatusForJob: async (jobId, nuevoStatus) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina/totales/conceptos/status/job/${jobId}`,
        { status: nuevoStatus }
      );
      return response.data;
    } catch (error) {
      console.error(
        "Error al actualizar el estatus de los conceptos del job:",
        error
      );
      throw error;
    }
  },
  recalcularNomina: async (jobId) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina/procesar-lote/${jobId}`
      );
      return response.data;
    } catch (error) {
      console.error("No fue posible recalcular la nomina");
      throw error;
    }
  },

  // 🚀 Nuevo método para consumir el endpoint de consulta
  // nominaCalculo.service.js
  getJobsByBusinessStatus: async (businessStatus) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/api/nomina/job-status`,
        {
          // OJO: usa la llave que espera tu backend
          params: { bussinessStatus: businessStatus },
        }
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener los jobs por businessStatus:", error);
      throw error;
    }
  },


};

export default nominaCalculoService;
