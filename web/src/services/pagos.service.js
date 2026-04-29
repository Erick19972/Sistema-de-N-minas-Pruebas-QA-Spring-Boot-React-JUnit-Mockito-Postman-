import { axiosInstance } from "@utils/axios.config";

const pagosService = {
  getPayrolls: async (
    body = { filtros: [] }, 
    page = 0,
    size = 10,
    sort = "empleadoId,asc"
  ) => {
    try {   
      const response = await axiosInstance.post(
        `recursos_humanos/api/nomina/totales/buscar?page=${page}&size=${size}&sort=${sort}`,
        body
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener los pagos:", error);
      return [];
    }
  },

   buscarPagosConFiltros: async (filtros = [], page = 0, size = 100) => {
    try {
      const body = { filtros };
      const response = await axiosInstance.post(
        `recursos_humanos/api/nomina/totales/buscar?page=${page}&size=${size}`,
        body
      );
      return response.data;
    } catch (error){
      console.error("Error al buscar pagos con filtros:", error);
      throw error;
    }
    },

  actualizarStatusPago: async (pagoId, nuevoStatus) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina/totales/status/${pagoId}`,
        { status: nuevoStatus }
      );
      return response.data;
    } catch (error) {
      console.error("Error al actualizar el estatus del pago:", error);
      throw error;
    }
  },

  actualizarStatusConceptosBatch: async (ids, nuevoStatus) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina/totales/conceptos/status`,
        { ids, status: nuevoStatus }
      );
      return response.data;
    } catch (error) {
      console.error("Error al actualizar el estatus de los conceptos:", error);
      throw error;
    }
  },

  actualizarStatusPagoYConceptos: async (pagoId, conceptosIds, nuevoStatus) => {
    try {
      const promesas = [
        pagosService.actualizarStatusPago(pagoId, nuevoStatus),
      ];
      if (conceptosIds && conceptosIds.length > 0) {
        promesas.push(
          pagosService.actualizarStatusConceptosBatch(conceptosIds, nuevoStatus)
        );
      }

      const resultados = await Promise.all(promesas);
      return resultados;
    } catch (error) {
      console.error("Error en la actualización de estatus:", error);
      throw error;
    }
  },
}

export default pagosService;
