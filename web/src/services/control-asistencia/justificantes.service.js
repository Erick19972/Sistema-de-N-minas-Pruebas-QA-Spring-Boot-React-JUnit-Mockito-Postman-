import { axiosInstance } from "@utils/axios.config";

const API_URL = "recursos_humanos/api/justificantes";

export const JustificanteService = {
  getAll: () => {
    return axiosInstance.get(API_URL);
  },

  getById: (id) => {
    return axiosInstance.get(`${API_URL}/${id}`);
  },

  create: (justificanteData) => {
    return axiosInstance.post(API_URL, justificanteData);
  },

  update: (id, justificanteData) => {
    return axiosInstance.put(`${API_URL}/${id}`, justificanteData);
  },

  delete: (id) => {
    return axiosInstance.delete(`${API_URL}/${id}`);
  },

  createMasivo: (justificantes) => {
    return axiosInstance.post(`${API_URL}/masivo`, { justificantes });
  },

  aprobar: (id, aprobacionData) => {
    return axiosInstance.post(`${API_URL}/${id}/aprobar`, aprobacionData);
  },

  rechazar: (id, rechazoData) => {
    return axiosInstance.post(`${API_URL}/${id}/rechazar`, rechazoData);
  },

  aprobarMasivo: (aprobacionData) => {
    return axiosInstance.post(`${API_URL}/aprobar-masivo`, aprobacionData);
  },

  getByEmpleadoId: (empleadoId, page = 0, size = 10) => {
    return axiosInstance.get(`${API_URL}/empleado/${empleadoId}`, {
      params: {
        page,
        size,
        sort: "fechaInicio,desc",
      },
    });
  },
};
