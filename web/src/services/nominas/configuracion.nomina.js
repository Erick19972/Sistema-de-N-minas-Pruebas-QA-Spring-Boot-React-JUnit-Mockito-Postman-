import { axiosInstance } from "@utils/axios.config";

//Parametros de Nómina
const getParametrosNomina = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina/parametro")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getParametrosNominaById = async (id) => {
  return axiosInstance
    .get(`/recursos_humanos/api/nomina/parametro/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const createParametroNomina = async (data) => {
  return axiosInstance.post("/recursos_humanos/api/nomina/parametro", data);
};
const deleteParametroNomina = async (id) => {
  return axiosInstance
    .delete(`/recursos_humanos/api/nomina/parametro/${id}`)
};

const updateParametroNomina = async (id, data) => {
  return axiosInstance
    .put(`/recursos_humanos/api/nomina/parametro/${id}`, data)
    .then((response) => {
      return { mensaje: response.mensaje, status: response.status };
    });
};
const getParametroUma = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina/parametro/uma")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};
const getParametroSalarioMinimo = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina/parametro/salario-minimo")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

//Nomina ISR
const getIsrNomina = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina-isr")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};
const getIsrById = async (id) => {
  return axiosInstance
    .get(`/recursos_humanos/api/nomina-isr/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};
const getIsrNominaAnioTabla = async (anio, tabla) => {
  return axiosInstance
    .get(`/recursos_humanos/api/nomina-isr?anio=${anio}&tipo-tabla=${tabla}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};
const deleteIsrNomina = async (id) => {
  return axiosInstance
    .delete(`/recursos_humanos/api/nomina-isr/${id}`)
};
const createIsrNomina = async (data) => {
  return axiosInstance.post("/recursos_humanos/api/nomina-isr", data);
};
const updateIsrNomina = async (id, data) => {
  return axiosInstance
    .put(`/recursos_humanos/api/nomina-isr/${id}`, data)
    .then((response) => {
      return { mensaje: response.mensaje, status: response.status };
    });
};

const ConfiguracionNominaService = {
  getParametrosNomina,
  getIsrNomina,
  getParametrosNominaById,
  createParametroNomina,
  updateParametroNomina,
  deleteParametroNomina,
  getParametroUma,
  getParametroSalarioMinimo,

  getIsrNomina,
  getIsrNominaAnioTabla,
  deleteIsrNomina,
  getIsrById, 
  createIsrNomina,
  updateIsrNomina,
};

export default ConfiguracionNominaService;
