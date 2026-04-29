// src/services/folio.service.js
import { axiosInstance } from "@utils/axios.config";

const url = {
  generar: `/recursos_humanos/api/folio/generar`,
  crear: `/recursos_humanos/api/folio`, // <-- nuevo endpoint para crear tipo de folio
  listarTipos: `/recursos_humanos/api/folio/ListarTFolio`, // 👈 tu endpoint real
  next: `/recursos_humanos/api/folio/next`,           // 👈 nuevo
};

export const folioService = {
  /**
   * Genera un folio enviando el ID numérico del tipo vía query param `tipo`.
   * Ej: 1 = FUP (según tu mapeo actual).
   * Devuelve: string con el folio.
   */
  generarPorTipoId: async (tipoId) => {
    try {
      const response = await axiosInstance.post(url.generar, null, {
        params: { tipo: tipoId },      // <-- igual que tu request en Postman
        headers: { Accept: "text/plain" }, // el endpoint responde texto plano
      });
      return response.data;
    } catch (e) {
      console.error("Error al generar folio:", e);
      throw e;
    }
  },


  crearFolio: async (data) => {
    try {
      const response = await axiosInstance.post(url.crear, data, {
        headers: {
          "Content-Type": "application/json",
          Accept: "application/json",
        },
      });
      return response.data;
    } catch (e) {
      console.error("Error al crear tipo de folio:", e);
      throw e;
    }
  },


  /**
 * 🔹 Obtiene todos los tipos de folio (sin repetir).
 */
  listarTiposFolio: async () => {
    try {
      const response = await axiosInstance.get(url.listarTipos, {
        headers: { Accept: "application/json" },
      });
      return response.data;
    } catch (e) {
      console.error("Error al listar tipos de folio:", e);
      throw e;
    }
  },


    /**
   * 🔹 Obtiene el siguiente folio para un tipo dado.
   * Ej: GET /recursos_humanos/api/folio/next?tipoId=3
   * Devuelve (ejemplo): { tipoId, siguienteFolio, siguienteConsecutivo, anio, fechaCreacion }
   */
  obtenerSiguienteFolio: async (tipoId) => {
    try {
      const response = await axiosInstance.get(url.next, {
        params: { tipoId },
        headers: { Accept: "application/json" },
      });
      return response.data;
    } catch (e) {
      console.error("Error al obtener siguiente folio:", e);
      throw e;
    }
  },
};