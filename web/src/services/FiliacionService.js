import { axiosInstance } from "@/utils/axios.config";
import Swal from "sweetalert2";

export const filiacionService = {
  uploadDoc: async (formData, rfc) => {
    try {
      const response = await axiosInstance.post(
        `/recursos_humanos/filiacion/updateDocFiliacionByRFC?rfc=${rfc}`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
      return response.data;
    } catch (e) {
      console.error("Error al crear la orden:", e);
      throw e;
    }
  },

  updateFiliacionData: async (formData) => {
    try {
      const response = await axiosInstance.put(
        `/recursos_humanos/filiacion`,
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );
    } catch (error) {
      console.error("Error al editar la filiacion", error);
      throw error;
    }
  },

  getDocByRFC: async (rfc) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/filiacion/getDocsByRFC/${rfc}`
      );
      return response.data;
    } catch (e) {
      console.error("Error al obtener los documentos:", e);
      throw e;
    }
  },

  getPersonaByRfc: async (rfc) => {
    return await axiosInstance
      .get(`/recursos_humanos/filiacion/obtenerPorRFC/${rfc}`)
      .then((response) => {
        return response.data;
      })
      .catch((error) => {
        console.log(error.response);
        if (error.response) {
          let errorMessage = "";
          let errorDetail = "";
          switch (error.response.status) {
            case 404:
              return null;
              break;
            case 400:
              errorMessage = "El RFC proporcionado no es válido.";
              errorDetail = "Por favor, verifique el formato del RFC.";
              return null;
              break;
            case 500:
              errorMessage = "Error en el servidor.";
              errorDetail =
                "Por favor, intente más tarde o contacte al administrador.";
              return null;
              break;
            default:
              errorDetail = `Código de error: ${error.response.status}`;
          }
        } else if (error.request) {
          errorMessage = "No se pudo conectar con el servidor.";
          errorDetail = `URL: ${personaUrl} - Verifique su conexión a internet o VPN si es necesaria.`;
        }
        console.error("Error al encontrar persona por RFC: ", error);
        Swal.fire({
          icon: "warning",
          title: "Aviso",
          text: errorMessage,
          footer: errorDetail,
          showCancelButton: false,
          showConfirmButton: false,
          timer: 2000,
        });
        return null;
      });
  },

  // Servicio para obtener colonias por código postal
  getColoniasPorCP: async (cp) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/colonias/codigoPostal/${cp}`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener colonias por código postal:", error);
      throw error;
    }
  },

  // 🔥 Servicio para obtener estados
  getCatalogoEstados: async () => {
    try {
      //  🔥 Realiza la llamada al servicio para obtener los estados
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/estados`
      );
      //  🔥 Devuelve la respuesta del servicio
      return response.data;
    } catch (error) {
      console.error("Error al obtener los estados:", error);
      throw error;
    }
  },

  // Servicio para obtener municipios por ID de estado
  getMunicipiosPorEstado: async (estadoId) => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/estados/${estadoId}/municipios`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener municipios por estado:", error);
      throw error;
    }
  },

  // 🚀 NUEVOS SERVICIOS

  // Servicio para obtener catálogo de estado civil
  getCatalogoEstadosCiviles: async () => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/datos_personales/estado-civil`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener estados civiles:", error);
      throw error;
    }
  },

  // Servicio para obtener catálogo de géneros
  getCatalogoGeneros: async () => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/datos_personales/genero`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener géneros:", error);
      throw error;
    }
  },

  // Servicio para obtener catálogo de nivel máximo de estudios
  getCatalogoNivelMaximoEstudios: async () => {
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/catalogos/datos_personales/nivel-maximo-estudios`
      );
      return response.data;
    } catch (error) {
      console.error("Error al obtener niveles máximos de estudios:", error);
      throw error;
    }
  },
};
