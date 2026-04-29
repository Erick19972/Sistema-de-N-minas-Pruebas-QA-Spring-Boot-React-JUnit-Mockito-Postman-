import { axiosInstance } from "@utils/axios.config";

const getEmpleadosPaginados = async (
  page,
  rowPerPage,
  rfc,
  nombre,
  numEmpleado
) => {
  try {
    const params = new URLSearchParams();
    if (page != null) params.append("page", page);
    if (rowPerPage) params.append("size", rowPerPage);
    if (rfc) params.append("rfc", rfc);
    if (nombre) params.append("nombre", nombre);
    if (numEmpleado) params.append("numEmpleado", numEmpleado);

    const url = `/recursos_humanos/empleados?${params.toString()}`;
    const response = await axiosInstance.get(url);
    return response.data;
  } catch (err) {
    console.error(err);
  }
};

const getEmpleado = async (id) => {
  return await axiosInstance
    .get(`/recursos_humanos/empleados/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return null;
    });
};

const getEmpleadoByBuscar = async (criterio) => {
  return await axiosInstance.get(
    `/recursos_humanos/empleados/buscar?criterio=${criterio}`
  );
};

const getPlazasByEmpleadoId = async (id) => {
  return await axiosInstance
    .get(`/recursos_humanos/empleados/${id}/plazas`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getHistoricoPlazasByEmpleadoId = async (id) => {
  return await axiosInstance
    .get(`/recursos_humanos/empleados/${id}/plazas/historicos`)
    .then((response) => response.data)
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const EmpleadoService = {
  getEmpleadosPaginados,
  getEmpleado,
  getEmpleadoByBuscar,
  getPlazasByEmpleadoId,
  getHistoricoPlazasByEmpleadoId,
};

export default EmpleadoService;
