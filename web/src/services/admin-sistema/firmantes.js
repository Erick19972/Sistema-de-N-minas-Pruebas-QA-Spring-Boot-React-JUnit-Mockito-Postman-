import { axiosInstance } from "@utils/axios.config";

const tipoDocumentosURL = `/recursos_humanos/tipo_documentos/firma-electronica`;

const getFirmantesURL = (tipoDocumentoID) =>
  `/recursos_humanos/documentos/firma-electronica/firmantes?tipo_documento_id=${tipoDocumentoID}&habilitado=true`;

const getFirmanteDataURL = (firmanteID) =>
  `/recursos_humanos/documentos/firma-electronica/firmantes/${firmanteID}`;

const getEliminarFirmanteURL = (idFirmante) =>
  `/recursos_humanos/documentos/firma-electronica/firmantes/${idFirmante}`;
// Enviar id del firmante

const actualizarFirmantesURL = `/recursos_humanos/documentos/firma-electronica/firmantes`;
// Enviar objeto actualizado del firmante

const agregarFirmanteURL = `/recursos_humanos/documentos/firma-electronica/firmantes`;
// Enviar arreglo de un solo firmante

const tiposAccionURL = `/recursos_humanos/documentos/firma-electronica/tipo-accion`;

const usuariosURL = `/recursos_humanos/api/usuarios`;

const getConsultarFirmanteURL = (idFirmante) =>
  `/recursos_humanos/documentos/firma-electronica/firmantes/${idFirmante}`;

const getDocumentos = async () => {
  return axiosInstance
    .get(tipoDocumentosURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getFirmantes = async (tipoDocumentoID) => {
  return axiosInstance
    .get(getFirmantesURL(tipoDocumentoID))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getFirmanteData = async (idFirmante) => {
  return axiosInstance
    .get(getFirmanteDataURL(idFirmante))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getTiposAccion = async () => {
  return axiosInstance
    .get(tiposAccionURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getUsuarios = async () => {
  return axiosInstance
    .get(usuariosURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const actualizarFirmantes = async (payload) => {
  return axiosInstance
    .put(actualizarFirmantesURL, payload)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const eliminarFirmante = async (idFirmante) => {
  return axiosInstance
    .delete(getEliminarFirmanteURL(idFirmante))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const consultaFirmante = async (idFirmante) => {
  return axiosInstance
    .get(getConsultarFirmanteURL(idFirmante))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const agregarFirmante = async (payload) => {
  return axiosInstance
    .post(agregarFirmanteURL, [payload])
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const FirmantesService = {
  getDocumentos,
  getFirmantes,
  getFirmanteData,
  getTiposAccion,
  getUsuarios,
  consultaFirmante,
  actualizarFirmantes,
  eliminarFirmante,
  agregarFirmante,
};

export default FirmantesService;
