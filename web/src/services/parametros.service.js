import { axiosInstance } from "@utils/axios.config";
import { id } from "date-fns/locale";

const getParmetros = async () => {
  return axiosInstance
    .get("recursos_humanos/catalogos/parametros-sistema")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getParametroById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/catalogos/parametros-sistema/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const createParametro = async (data) => {
  return axiosInstance
    .post("recursos_humanos/catalogos/parametros-sistema", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const editParametro = async (data) => {
  return axiosInstance
    .put("recursos_humanos/catalogos/parametros-sistema", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const deleteParametro = async (id) => {
  return axiosInstance
    .delete(`recursos_humanos/catalogos/parametros-sistema/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const ParametrosService = {
  getParmetros,
  getParametroById,
  createParametro,
  editParametro,
  deleteParametro,
};

export default ParametrosService;
