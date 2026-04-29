import { axiosInstance } from "@utils/axios.config";

const createTabuladoresMasivo = async (data) => {
  return axiosInstance.post(
    "recursos_humanos/api/nomina-motor/tabuladores/carga-masiva",
    data,
    { headers: { "Content-Type": "multipart/form-data" } }
  );
};

const updateTabuladoresMasivo = async (data) => {
  return axiosInstance.put(
    "recursos_humanos/api/nomina-motor/tabuladores/editar-carga-masiva",
    data,
    { headers: { "Content-Type": "multipart/form-data" } }
  );
};

/**
 * Obtiene los tabuladores con paginación y filtros.
 * @param {object} params - Objeto con los parámetros de la consulta.
 * @param {number} params.tabuladorNombreId - ID del nombre del tabulador (requerido).
 * @param {number} params.page - Número de página.
 * @param {number} params.size - Tamaño de la página.
 * @param {string} [params.cveFederal] - Filtro por clave federal.
 * @param {string} [params.puesto] - Filtro por puesto.
 * @param {string} [params.categoria] - Filtro por categoría.
 * @param {number} [params.tipoTabulador] - Filtro por tipo de tabulador.
 * @returns {Promise}
 */
const getTabuladores = async (params) => {
  return axiosInstance
    .get("recursos_humanos/api/nomina-motor/tabuladores", {
      params,
    })
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return [];
    });
};

const getTabuladorById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor/tabuladores/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return null;
    });
};

// Consulta para traer tabulador por cveid, puestoId, categoriaId y percepcionId siento el nombreTabuladorId el tipo tabulador que tenga isActual como true
const getTabuladorByParams = async (params) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor/tabuladores/consulta-actual`, {
      params,
    })
    .then((response) => {
      return response.data;
    })
    .catch((error) => {
      console.error(error);
      return null;
    });
};

const createTabulador = async (data) => {
  return axiosInstance.post(
    "recursos_humanos/api/nomina-motor/tabuladores",
    data
  );
};

const updateTabulador = async (id, data) => {
  return axiosInstance.put(
    `recursos_humanos/api/nomina-motor/tabuladores/${id}`,
    data
  );
};

const deleteTabulador = async (id) => {
  return axiosInstance.delete(
    `recursos_humanos/api/nomina-motor/tabuladores/${id}`
  );
};

const getInterinoSueldoYDatos = async (cvefed, puesto, categoria) => {
  const params = { cvefed, puesto, categoria };
  return axiosInstance.get(
    "/recursos_humanos/nomina-motor-cat-puestos/tabuladores/interino/sueldo",
    { params }
  ).then(res => res.data); 
};

const TabuladoresService = {
  createTabuladoresMasivo,
  updateTabuladoresMasivo,
  getTabuladores,
  getTabuladorById,
  getTabuladorByParams,
  createTabulador,
  updateTabulador,
  deleteTabulador,
  getInterinoSueldoYDatos,
};

export default TabuladoresService;
