import { axiosInstance } from "@utils/axios.config";

const documentosPendientesURL = `/recursos_humanos/documentos/pendientes-firma-electronica`;

const getDocumentoURL = `/recursos_humanos/documentos`;

const firmarURL = `/recursos_humanos/documentos/firma-electronica`;

const getAvailableSignersURL = (idTipoDoc) =>
  `/recursos_humanos/documentos/firma-electronica/firmantes?tipo_documento_id=${idTipoDoc}&habilitado=true`;

const notasURL = `/recursos_humanos/notas`;

const getRechazarURL = (idEmpleado, idTramite, idTipoDocumento) =>
  `/recursos_humanos/documentos/empleado/${idEmpleado}/tramite/${idTramite}/tipo_documento/${idTipoDocumento}/rechazar`;

const asignarFirmantesURL = `/recursos_humanos/documentos/firma-electronica/asignar-firmantes`;

const getEliminarFirmanteURL = (documentoId, firmanteId) =>
  `/recursos_humanos/documentos/firma-electronica/asignar-firmantes/${documentoId}/${firmanteId}`;

const getDocumentosPendientes = async () => {
  return axiosInstance
    .get(documentosPendientesURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getFirmantesDisponibles = async (idTipoDoc) => {
  return axiosInstance
    .get(getAvailableSignersURL(idTipoDoc))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getDocumentById = async (id) => {
  return axiosInstance
    .get(`${getDocumentoURL}/${id}`, {
      responseType: "blob",
    })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const firmarDocumento = async (data) => {
  return axiosInstance
    .post(firmarURL, data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const rechazarDocumento = async (data) => {
  const formData = new FormData();

  formData.append("usuarioId", data.usuarioId);
  return axiosInstance
    .put(
      getRechazarURL(data.idEmpleado, data.idTramite, data.idTipoDocumento),
      formData
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const agregarNotaRechazo = async (data) => {
  return axiosInstance
    .post(notasURL, data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const asignarFirmantes = async (data) => {
  return axiosInstance
    .post(asignarFirmantesURL, {
      documentoId: data.documentoId,
      firmanteIds: data.payload,
    })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const eliminarFirmante = async (data) => {
  return axiosInstance
    .delete(getEliminarFirmanteURL(data.documentoId, data.firmanteId))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const DocumentosService = {
  getDocumentosPendientes,
  getFirmantesDisponibles,
  getDocumentById,
  firmarDocumento,
  rechazarDocumento,
  agregarNotaRechazo,
  asignarFirmantes,
  eliminarFirmante,
};

export default DocumentosService;
