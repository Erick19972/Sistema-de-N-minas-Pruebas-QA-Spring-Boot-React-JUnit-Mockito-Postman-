import { axiosInstance } from "@utils/axios.config";

const centrosDeTrabajoURL = `/recursos_humanos/centros-trabajo`;

const getCentrosDeTrabajoURL = (query) => {
  return `${centrosDeTrabajoURL}/cctcve/${query}`;
};

const getEmpleadosCentroDeTrabajoURL = (claveCentroTrabajo) => {
  return `/recursos_humanos/empleados/centros-trabajo/${claveCentroTrabajo}`;
};

const getAllCentrosDeTrabajo = async () => {
  return axiosInstance
    .get(centrosDeTrabajoURL)
    .then((response) => response.data)
    .catch((error) => {
      console.error("Error al obtener centros de trabajo:", error);
      throw error;
    });
};

const getCentrosDeTrabajo = async (query) => {
  return axiosInstance
    .get(getCentrosDeTrabajoURL(query))
    .then((response) => response.data)
    .catch((error) => {
      console.error("Error al obtener centros de trabajo:", error);
      throw error;
    });
};

const getEmpleadosCentroDeTrabajo = async (claveCentroDeTrabajo) => {
  return axiosInstance
    .get(getEmpleadosCentroDeTrabajoURL(claveCentroDeTrabajo))
    .then((response) => response.data)
    .catch((error) => {
      console.error("Error al obtener empleados del centro de trabajo:", error);
      throw error;
    });
};

const IncidenciasService = {
  getAllCentrosDeTrabajo,
  getCentrosDeTrabajo,
  getEmpleadosCentroDeTrabajo,
};

export default IncidenciasService;
