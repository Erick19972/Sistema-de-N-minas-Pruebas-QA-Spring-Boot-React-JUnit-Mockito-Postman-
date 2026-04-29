import { axiosInstance } from "@utils/axios.config";

const createRecibo = async (data) => {
  const formData = new FormData();
  for (const key in data) {
    formData.append(key, data[key]);
  }
  return axiosInstance.post("recursos_humanos/recibos-nomina", formData);
};

const getRecibos = async () => {
  return axiosInstance
    .get("recursos_humanos/recibos-nomina")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getRecibosByFechas = async (fechaInicio, fechaFin) => {
  return axiosInstance
    .get(
      `recursos_humanos/recibos-nomina?fechaDesde=${fechaInicio}&fechaHasta=${fechaFin}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getReciboById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/recibos-nomina/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getReciboPdfById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/recibos-nomina/${id}/pdf`, { responseType: "blob" })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getReciboXmlById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/recibos-nomina/${id}/xml`, { responseType: "blob" })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const RecibosNominaService = {
  createRecibo,
  getRecibos,
  getRecibosByFechas,
  getReciboById,
  getReciboPdfById,
  getReciboXmlById,
};

export default RecibosNominaService;
