import { axiosInstance } from "@utils/axios.config";

const getAllTramites = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/tramites")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getTramitesWithFilter = async (params) => {
  return axiosInstance
    .get("/recursos_humanos/api/tramites", { params })
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const createTramite = async (data) => {
  return axiosInstance
    .post("recursos_humanos/api/tramites", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const asignarPlazaVacante = async (data) => {
  return axiosInstance
    .put("recursos_humanos/api/tramites/plaza", data)
    .then((reponse) => {
      return reponse.data;
    })
    .catch((err) => {
      console.error(err);
    });
};

const getTramitesEmpleadoNomina = async(empleadoId, tramiteId) =>{
  return axiosInstance
  .get(`recursos_humanos/api/tramites/empleado/${empleadoId}/tramite/${tramiteId}/plaza-nominas`)
  .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
}

const getTramitesEmpleadoCapitalHumano = async(empleadoId, tramiteId) =>{
  return axiosInstance
  .get(`recursos_humanos/api/tramites/empleado/${empleadoId}/tramite/${tramiteId}/plaza-capital-humano`)
  .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
}

const updateTramiteStatus = async (idTramiteEmpleado, estatus) => {
  const payload = { idTramiteEmpleado, estatus };
  return axiosInstance
    .put("recursos_humanos/api/tramites/estatus", payload)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error("Error al actualizar estatus del trámite:", err);
      throw err; 
    });
};


const TramiteService = { 
  getAllTramites, 
  getTramitesWithFilter, 
  createTramite, 
  asignarPlazaVacante,
  getTramitesEmpleadoNomina,
  getTramitesEmpleadoCapitalHumano,
  updateTramiteStatus,
 };

export default TramiteService;
