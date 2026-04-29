import { axiosInstance } from "@utils/axios.config";

const getEmpleadoFiltrado = async (filtro, serachThem) => {
    return await axiosInstance
    .get(`/recursos_humanos/proceso-nomina/filtros/empleados?${filtro}=${serachThem}`)
    .then((response)=>{
        return response.data;
    })
    .catch((err)=>{
        console.error(err);
        return [];
    })
}

const ProcesoNomina = {
    getEmpleadoFiltrado,
}

export default ProcesoNomina;