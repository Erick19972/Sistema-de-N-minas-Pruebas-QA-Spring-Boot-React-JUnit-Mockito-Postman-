import { axiosInstance } from "@utils/axios.config";

const getEmpleadosPorOficio = async (page = 0, size = 10, filtros) => {
  return axiosInstance
    .get("recursos_humanos/api/nomina-motor/empleado-oficio/empleados", {
      params: {
        rfc: filtros.rfc,
        nombreCompleto: filtros.nombre,
        cveEstatal: filtros.cveEstatal,
        descripcion: filtros.descripcion,
        numeroEmpleado: filtros.numeroEmpleado,
        desde: filtros.desde,
        hasta: filtros.hasta,
        page,
        size,
      },
    })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getEmpleadoPorOficioById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor/empleado-oficio/empleados/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getConceptoPorOficioById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor/empleado-oficio/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const createConceptoPorOficio = async (data) => {
  return axiosInstance
    .post("recursos_humanos/api/nomina-motor/empleado-oficio", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      throw err;
    });
};

const createConceptoPorOficioMasivo = async (data) => {
  return axiosInstance.post(
    "recursos_humanos/api/nomina-motor/empleado-oficio/carga-masiva",
    data
  );
};

const updateConceptoPorOficio = async (id, data) => {
  return axiosInstance.put(
    `recursos_humanos/api/nomina-motor/empleado-oficio/${id}`,
    data
  );
};

const deleteConceptoPorOficio = async (id) => {
  return axiosInstance.delete(
    `recursos_humanos/api/nomina-motor/empleado-oficio/${id}`
  );
};

const ConceptosOficioService = {
  getEmpleadosPorOficio,
  getConceptoPorOficioById,
  getEmpleadoPorOficioById,
  createConceptoPorOficio,
  createConceptoPorOficioMasivo,
  updateConceptoPorOficio,
  deleteConceptoPorOficio,
};

export default ConceptosOficioService;
