import { axiosInstance } from "@/utils/axios.config";


const getAsistencias = async (page, size, filtros = {}) => {
  try {
    const response = await axiosInstance.get(
      "/recursos_humanos/asistencias/registros-asistencia",
      {
        params: {
          ...(filtros.rfc && { rfc: filtros.rfc }),
          ...(filtros.tipoRegistro && { tipoRegistro: filtros.tipoRegistro }),
          ...(filtros.desde && { desde: filtros.desde }),
          ...(filtros.hasta && { hasta: filtros.hasta }),
          ...(filtros.numeroEmpleado && {
            numeroEmpleado: filtros.numeroEmpleado,
          }),
          ...(filtros.tipoAsistencia && {
            tipoAsistenciaId: filtros.tipoAsistencia,
          }),
          ...(size !== null && size !== undefined && { page, size }),
        sort: 'fecha_inicio,desc',
        },
      }
    );
    return response.data;
  } catch (error) {
    console.error("Error al obtener las asistencias:", error);
    throw error;
  }
};

const getAsistenciasByEmpleado = async (idEmpleado) => {
  try {
    const response = await axiosInstance.get(
      `/recursos_humanos/asistencias/registros-asistencia/empleado/${idEmpleado}`
    );
    return response.data;
  } catch (error) {
    console.error("Error al obtener las asistencias del empleado:", error);
    throw error;
  }
};

const createAsistencia = async (data) => {
  try {
    const response = await axiosInstance.post(
      "/recursos_humanos/asistencias/registros-asistencia",
      data
    );
    return response.data;
  } catch (error) {
    console.error("Error al crear la asistencia:", error);
    throw error;
  }
};

const updateAsistencia = async (id, data) => {
  try {
    const response = await axiosInstance.put(
      `/recursos_humanos/asistencias/registros-asistencia/${id}`,
      data
    );
    return response.data;
  } catch (error) {
    console.error("Error al actualizar la asistencia:", error);
    throw error;
  }
};

const deleteAsistencia = async (id) => {
  try {
    const response = await axiosInstance.delete(
      `/recursos_humanos/asistencias/registros-asistencia/${id}`
    );
    return response.data;
  } catch (error) {
    console.error("Error al eliminar la asistencia:", error);
    throw error;
  }
};

const getCatalogoTipoAsistencias = async () => {
  try {
    const response = await axiosInstance.get(
      "/recursos_humanos/asistencias/tipo-asistencias"
    );
    return response.data;
  } catch (error) {
    console.error(
      "Error al obtener el catálogo de tipo de asistencias:",
      error
    );
    throw error;
  }
};

const aplicarInasistenciasMasivas = async (data) => {
  try {
    const response = await axiosInstance.post(
      "/recursos_humanos/asistencias/registros-asistencia/aplicacion-masiva-inasistencias",
      data
    );
    return response.data;
  } catch (error) {
    console.error("Error al aplicar inasistencias masivas:", error);
    throw error;
  }
};

export const AsistenciaService = {
  getAsistencias,
  getAsistenciasByEmpleado,
  getCatalogoTipoAsistencias,
  createAsistencia,
  updateAsistencia,
  deleteAsistencia,
  aplicarInasistenciasMasivas,
};
