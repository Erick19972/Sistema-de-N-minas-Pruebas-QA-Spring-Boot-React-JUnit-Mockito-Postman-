import { axiosInstance } from "@utils/axios.config";

const BASE_URL = `/recursos_humanos/api/plazas`;
const CCT_URL = `/recursos_humanos/nomina-motor-centros-trabajo`;
const PUESTOS_URL = `/recursos_humanos/nomina-motor-cat-puestos`;

const BASE_URL_NOMINA = `/recursos_humanos/api/nomina/capital-humano/plazas`;
const CCT_CVE_URL = `/recursos_humanos/centros-trabajo`;
const BASE_URL_NOMINA_MOTOR = `/recursos_humanos/api/nomina-motor`;

const getPlazasCapitalHumano = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina/capital-humano/plazas")
    .then((response) => response.data)
    .catch((err) => {
      console.log(err);
      return [];
    });
};

// GET: Obtener plazas paginadas
const getVacantesPlazas = async (page, rowsPerPage) => {
  return axiosInstance
    .get(`${BASE_URL}?page=${page}&size=${rowsPerPage}`)
    .then((response) => response.data);
};

const getNominPlazasDivisible = async (
  page = 0,
  rowsPerPage = 10,
  filtros = {}
) => {
  const keyMap = {
    centroTrabajo: "centro-trabajo",
    clavePresupuestal: "plaza",
    puesto: "puesto",
  };
  const params = {
    page,
    size: rowsPerPage,
    "dividir-plaza": 1,
  };
  for (const key in filtros) {
    const value = filtros[key];
    if (value) {
      const paramKey = keyMap[key] || key;
      params[paramKey] = value;
    }
  }
  return axiosInstance
    .get(BASE_URL, { params })
    .then((response) => response.data)
    .catch((err) => {
      return { content: [], totalElements: 0 };
    });
};
const getPlazaDivisiones = async (idPlazaNomina) => {
  const url = `${BASE_URL}/${idPlazaNomina}/divisiones`;
  return axiosInstance.get(url).then((res) => res.data);
};

// POST: Asignar plaza a empleado
const asignarEmpleadoAPlaza = async (empleadoPlazaData) => {
  return axiosInstance
    .post(`${BASE_URL}/addEmpleadoPlaza`, empleadoPlazaData)
    .then((response) => response.data);
};

// ✅ NUEVO: Obtener los datos de un centro de trabajo por su claveCCT
const getCentroTrabajoPorClaveCCT = async (claveCct) => {
  return axiosInstance
    .get(`${CCT_URL}/obtenerCCT/${claveCct}`)
    .then((response) => response.data);
};

// GET: Obtener puestos por clave federal
const getPuestosPorClaveFederal = async (claveFederal) => {
  return axiosInstance
    .get(`${PUESTOS_URL}/clave-federal/${claveFederal}/puestos`)
    .then((response) => response.data);
};

// POST: Dividir plaza manualmente
const dividirPlazaManual = async (payload) => {
  return axiosInstance
    .post(`${BASE_URL}/dividir/manual`, payload)
    .then((response) => response.data);
};

const getPlazasPorEstatus = async (page, estatusId) => {
  const url = `${BASE_URL}?page=${page}&estatusId=${estatusId}`;
  return axiosInstance.get(url).then((res) => res.data);
};

const getPlazasCapitalHumanoVacante = async (page = 0, size = 10) => {
  const url = `${BASE_URL_NOMINA}?page=${page}&size=${size}&estatusId=4`;
  return axiosInstance.get(url).then((res) => res.data);
};

const asignarEmpleadoACapitalHumanoPlaza = async (payload) => {
  return axiosInstance
    .post(`${BASE_URL_NOMINA}/addEmpleadoPlaza`, payload)
    .then((res) => res.data);
};

const getPlazasById = async (id) => {
  return axiosInstance
    .get(`/recursos_humanos/empleados/${id}/capital-humano/plazas`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.log(err);
      return [];
    });
};

// 👉 NUEVO: Históricos de plazas por id_numero_empleado
const getPlazasHistoricosByEmpleado = async (idNumeroEmpleado) => {
  return axiosInstance
    .get(`/recursos_humanos/empleados/${idNumeroEmpleado}/plazas/historicos`)
    .then((res) => res.data)
    .catch((err) => {
      console.error("Error al obtener históricos de plazas:", err);
      return []; // o relanza el error según tu manejo global
    });
};

const aplicarMovimiento = async (data) => {
  return axiosInstance
    .post("recursos_humanos/api/movimientos/plazas", data)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error("Error en el servicio aplicarMovimiento:", error.response);
      throw error;
    });
};

const getVacantes = async () => {
  return axiosInstance
    .get(`/recursos_humanos/vacantes`)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error("Error fetching vacantes:", error);
    });
};

const getPlazaVacante = async (page = 0, size = 10) => {
  return axiosInstance
    .get(`${BASE_URL}?page=${page}&size=${size}&estatusId=4`)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
    });
};

// POST: Agregar plaza de Nómina
const agregarPlazaNomina= async (payload) => {
  return axiosInstance
    .post(`${BASE_URL}/agregarPlaza`, payload)
    .then((response) => response.data);
};

// POST: Agregar plaza en Capital Humano
const agregarPlazaCapitalHumano = async (payload) => {
  return axiosInstance
    .post(`${BASE_URL_NOMINA}/agregarPlaza`, payload)
    .then((response) => response.data);
};

const getCentroTrabajoPorCCTCVE = async (cct) => {
  return axiosInstance
    .get(`${CCT_CVE_URL}/cctcve/${cct}`)
    .then((response) => response.data);
};

const enviarEmpleadoOficio = async (payload) => {
  return axiosInstance
    .post(`${BASE_URL_NOMINA_MOTOR}/empleado-oficio`, payload)
    .then((response) => response.data);
};

// Exportar todo el servicio
const PlazaService = {
  getVacantesPlazas,
  getNominPlazasDivisible,
  asignarEmpleadoAPlaza,
  asignarEmpleadoACapitalHumanoPlaza, // 👈 nuevo
  getCentroTrabajoPorClaveCCT,
  getPuestosPorClaveFederal,
  dividirPlazaManual,
  getPlazasPorEstatus,
  getPlazasCapitalHumanoVacante,
  getPlazasById,
  getPlazasHistoricosByEmpleado, // 👈 aquí
  getPlazasCapitalHumano,
  aplicarMovimiento,
  getVacantes,
  getPlazaVacante,
  getPlazaDivisiones,
  agregarPlazaNomina,
  agregarPlazaCapitalHumano,
  getCentroTrabajoPorCCTCVE,
  enviarEmpleadoOficio,
};

export default PlazaService;
