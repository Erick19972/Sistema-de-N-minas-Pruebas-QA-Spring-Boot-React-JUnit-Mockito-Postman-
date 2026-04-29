import { axiosInstance } from "@utils/axios.config";

const createDocumentoAdicional = async (data) => {
  return axiosInstance.post("recursos_humanos/documentos-adicionales", data);
};

const deleteDocumentoAdicional = async (id) => {
  return axiosInstance.delete(`/recursos_humanos/documentos-adicionales/${id}`);
};

const getDocumentoAdicionalByIdEmpleadoAndTipoArchivo = async (
  idEmpleado,
  tipoArchivo
) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos-adicionales/empleado/${idEmpleado}/tipo/${tipoArchivo}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getFileByIdEmpleadoAndTipoArchivo = async (idEmpleado, tipoArchivo) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos-adicionales/empleado/${idEmpleado}/tipo/${tipoArchivo}/archivo`,
      { responseType: "blob" }
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getFileById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/documentos-adicionales/${id}/archivo`, {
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

const DocumentosAdicionalesService = {
  createDocumentoAdicional,
  deleteDocumentoAdicional,
  getDocumentoAdicionalByIdEmpleadoAndTipoArchivo,
  getFileByIdEmpleadoAndTipoArchivo,
  getFileById,
};

export default DocumentosAdicionalesService;
