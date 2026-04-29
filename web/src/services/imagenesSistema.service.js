import { axiosInstance } from "@utils/axios.config";

const getImagenesData = async () => {
  return axiosInstance
    .get("recursos_humanos/documentos/sistema/imagenes")
    .then((response) => {
      return response.data.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getImagenBase64ById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/documentos/sistema/imagenes/${id}/base64`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getImagenBlobById = async (id) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos/sistema/imagenes/${id}/base64?tipo-vista=blob`,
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

const createImagenSistema = async (data) => {
  const formData = new FormData();

  formData.append("file", data.file);
  formData.append("tipoUsoId", data.tipoUsoId);
  formData.append("usuarioId", data.usuarioId);
  formData.append("titulo", data.titulo);
  formData.append("descripcion", data.descripcion);
  formData.append("esLink", data.esLink);
  formData.append("urlLink", data.urlLink);

  return axiosInstance.post(
    "recursos_humanos/documentos/sistema/imagenes",
    formData
  );
};

const updateImagenSistema = async (id, data) => { 
  const formData = new FormData();
  if (data.file) {
    formData.append("file", data.file);
  }

  formData.append("tipoUsoId", data.tipoUsoId);
  formData.append("titulo", data.titulo);
  formData.append("descripcion", data.descripcion);
  formData.append("esLink", data.esLink);
  formData.append("urlLink", data.urlLink);

  return axiosInstance.put(
    `recursos_humanos/documentos/sistema/imagenes/${id}`,
    formData
  );
};

const deleteImagenSistema = async (id) => {
  return axiosInstance.delete(
    `recursos_humanos/documentos/sistema/imagenes/${id}`
  );
};

//TIPOS USO IMAGEN
const getTiposUsoImagenes = async () => {
  return axiosInstance
    .get(
      "recursos_humanos/documentos/sistema/imagenes/tipo-uso-imagenes-sistema"
    )
    .then((response) => {
      return response.data.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getTipoUsoImagenesById = async (id) => {
  return axiosInstance
    .get(
      `recursos_humanos/documentos/sistema/imagenes/tipo-uso-imagenes-sistema/${id}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const createTipoUsoImagenes = async (data) => {
  console.log(data);
  return axiosInstance.post(
    "recursos_humanos/documentos/sistema/imagenes/tipo-uso-imagenes-sistema",
    data
  );
};

const updateTipoUsoImagenes = async (id, data) => {
  return axiosInstance
    .put(
      `recursos_humanos/documentos/sistema/imagenes/tipo-uso-imagenes-sistema/${id}`,
      data
    )
    .then((response) => {
      return { mensaje: response.mensaje, status: response.status };
    })
    .catch((err) => {
      console.error(err);
      return { status: response.status };
    });
};

const deleteTipoUsoImagenes = async (id) => {
  return axiosInstance.delete(
    `recursos_humanos/documentos/sistema/imagenes/tipo-uso-imagenes-sistema/${id}`
  );
};

const ImagenesService = {
  // CRUD IMAGENES SISTEMA
  getImagenesData,
  getImagenBase64ById,
  getImagenBlobById,
  createImagenSistema,
  updateImagenSistema,
  deleteImagenSistema,

  // CRUD TIPO USO IMAGENES
  getTiposUsoImagenes,
  getTipoUsoImagenesById,
  createTipoUsoImagenes,
  updateTipoUsoImagenes,
  deleteTipoUsoImagenes,
};

export default ImagenesService;
