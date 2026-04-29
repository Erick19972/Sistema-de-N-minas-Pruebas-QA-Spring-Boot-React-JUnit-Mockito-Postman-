import { axiosInstance } from "@utils/axios.config";

const updateDatosPersonales = async (idEmpleado, data) => {
  return axiosInstance
    .put(
      `/recursos_humanos/empleados/actualizar/${idEmpleado}`,
      data
    )
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return null;
    });
};

const DatosPersonalesService = {
  updateDatosPersonales,
};

export default DatosPersonalesService;
