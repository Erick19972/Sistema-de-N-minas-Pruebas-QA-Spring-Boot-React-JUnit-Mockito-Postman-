import { axiosInstance } from "@utils/axios.config";

function getAll() {
  return axiosInstance
    .get("/recursos_humanos/centros-trabajo")
    .then((response) => response.data)
    .catch((error) => {
      console.error(
        "Error al obtener centros de trabajo:",
        error
      );
      throw error;
    });
}

const cargaMasiva = (data) => {
  return axiosInstance
    .post(
      "/recursos_humanos/centros-trabajo/carga-masiva-async?actualizarSiExiste=true&tipoCctDefault=1",
      data
    )
    .then((response) => response.data)
    .catch((error) => {
      console.error(
        "Error al cargar centros de trabajo:",
        error
      );
      throw error;
    });
};

const centrosDeTrabajoService = {
  getAll,
  cargaMasiva,
};

export default centrosDeTrabajoService;
