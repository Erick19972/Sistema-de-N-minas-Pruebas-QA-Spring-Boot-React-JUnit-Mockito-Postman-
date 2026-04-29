import { axiosInstance } from "@utils/axios.config";

const getJobURL = `/recursos_humanos/api/nomina/totales/reportes/tabla-presentacion/job`;
const procesarEmpleadosURL = `/recursos_humanos/api/nomina/procesar-empleados`;
const movimientosRevisionURL = `/recursos_humanos/api/movimientos-revision`;
const prenominaTotalesURL = `/recursos_humanos/api/nomina/totales/job`;

const getPrenominaConceptosURL = (jobId) => {
  return `${prenominaTotalesURL}/${jobId}/conceptos`;
};

const getJob = async (jobId) => {
  return axiosInstance
    .get(`${getJobURL}/${jobId}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const recalcularNominaParcial = async (jobId, payload) => {
  return axiosInstance
    .patch(`${procesarEmpleadosURL}/${jobId}`, payload)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getMovimientosByPeriodo = async (periodo) => {
  return axiosInstance
    .get(`${movimientosRevisionURL}/${periodo}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getPrenominaConceptos = async (jobId) => {
  return axiosInstance
    .get(getPrenominaConceptosURL(jobId))
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getPrenominaTotales = async (jobId) => {
  return axiosInstance
    .get(`${prenominaTotalesURL}/${jobId}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const prenominaService = {
  getJob,
  recalcularNominaParcial,
  getMovimientosByPeriodo,
  getPrenominaConceptos,
  getPrenominaTotales,
};

export default prenominaService;
