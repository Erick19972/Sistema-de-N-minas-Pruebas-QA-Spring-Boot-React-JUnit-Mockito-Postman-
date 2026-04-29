import { axiosInstance } from "@utils/axios.config";

const pagosConceptosService = {

  buscarConceptos: async (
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
      console.error("Error al buscar los conceptos:", error);
         return [];
   
    }
  },
  
  actualizarStatusConcepto: async (conceptoId, nuevoStatus) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/api/nomina/totales/conceptos/status/${conceptoId}`,
        { status: nuevoStatus }
      );
      return response.data;
    } catch (error) {
      console.error("Error al actualizar el estatus del concepto:", error);
    return [];
    }
  },

}; 

export default pagosConceptosService;
