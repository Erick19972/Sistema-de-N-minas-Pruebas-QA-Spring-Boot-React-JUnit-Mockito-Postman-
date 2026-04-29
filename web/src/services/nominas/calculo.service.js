import { axiosInstance } from "@utils/axios.config";

const tiposDeNominaURL = `/recursos_humanos/api/nomina/tipos-nomina`;

const tabuladoresURL = `/recursos_humanos/api/tipo-tabuladores/tipo-tabulador`;

const getTiposDeNomina = async () => {
  return axiosInstance
    .get(tiposDeNominaURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getTabuladores = async () => {
  return axiosInstance
    .get(tabuladoresURL)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const CalculoNominaService = {
  getTiposDeNomina,
  getTabuladores,
};

export default CalculoNominaService;
