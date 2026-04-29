import { axiosInstance } from "@utils/axios.config";

const getReglaById = async (id) => {
  return axiosInstance
    .get(`recursos_humanos/api/nomina-motor-reglas/${id}`)

    .then((response) => {
      return response.data; 
    })
    .catch((err) => {
        console.error(err);
        return null;
      });
};

const createRegla = async (data) =>{
  return axiosInstance
  .post("recursos_humanos/api/nomina-motor-reglas", data)
  .then((response) => {
    return response.data;
  })
  .catch((error)=>{
    console.error("Error creando regla", error);
    throw error;
  })
}

const updateRegla = async (id, data) =>{
  return axiosInstance
  .put(`recursos_humanos/api/nomina-motor-reglas/${id}`, data)
  .then((response) =>{
    return response.data
  })
  .catch((error) =>{
    console.error("Error actualizando regla", error);
    throw error;
  })
}

const deleteRegla = async (id) => {
  return axiosInstance
  .delete(`recursos_humanos/api/nomina-motor-reglas/${id}`)
  .then((response) => {
    return response.data; 
  })
  .catch((error) => {
    console.error("Error eliminando regla", error);
    throw error;
  });
}
const ReglaService = {
  getReglaById,
  createRegla,
  updateRegla,
  deleteRegla,
};

export default ReglaService;