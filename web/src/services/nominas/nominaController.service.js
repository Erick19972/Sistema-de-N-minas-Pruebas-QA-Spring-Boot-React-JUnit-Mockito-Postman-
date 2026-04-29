import { axiosInstance } from "@utils/axios.config";

const getNominaJob = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/nomina/job-status?size=5000")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getReportesJobById = async (jobId) => {
  return axiosInstance
    .get(
      `/recursos_humanos/api/nomina/totales/reportes/tabla-presentacion/job/${jobId}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getEmpleadosPorJobIds = async (payload) => {
    const endpoint = "/recursos_humanos/api/nomina/totales/buscar?size=5000"; 
    
    return axiosInstance
    .post(endpoint, payload)
    .then((response) => {
      return response.data; 
    })
    .catch((err) => {
      console.error("Error al buscar empleados por Job IDs:", err);
      return null;
    });
}

const generarReportePrenomina = async (payload) => {
  const endpoint =
    "/recursos_humanos/nomina-motor-utilerias/pdfReportePreNomina";
  return axiosInstance
    .post(endpoint, payload, {
      responseType: "blob",
    })
    .then((response) => {
      return response.data; 
    })
    .catch((err) => {
      console.error("Error al generar reporte PDF:", err);
      return null;
    });
};

const nominaControllerService = {
  getNominaJob,
  getReportesJobById,
  getEmpleadosPorJobIds,
  generarReportePrenomina,
};

export default nominaControllerService;
