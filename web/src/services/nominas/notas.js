import { axiosInstance } from "@utils/axios.config";

const altaNotaURL = `/recursos_humanos/notas`;

const getNotasURL = (empleadoID, jobID) =>
  `/recursos_humanos/notas/empleado/${empleadoID}/job_id/${jobID}/tipo_nota/4`;

const getNotas = async (empleadoID, jobID) => {
  return axiosInstance
    .get(getNotasURL(empleadoID, jobID))
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return { error };
    });
};

const altaNota = async (data) => {
  return axiosInstance
    .post(altaNotaURL, data)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return { error };
    });
};

const actualizarNota = async (data) => {
  return axiosInstance
    .put(altaNotaURL, data)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return { error };
    });
};

const NotasService = {
  getNotas,
  altaNota,
  actualizarNota,
};

export default NotasService;
