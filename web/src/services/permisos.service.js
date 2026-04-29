// Archivo: src/services/permisos.service.js

import { axiosInstance } from "@utils/axios.config";

const getAllPermisos = async () => {
  return axiosInstance
    .get("/recursos_humanos/api/permisos")
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getPermisosByRolId = async (id) => {
  return axiosInstance
    .get(`/recursos_humanos/api/permisos/rol/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      if (err.response) {
        console.error(
          "Detalles de la respuesta del backend:",
          err.response.data
        );
      } else {
        console.error("Error en PermisosServices.getPermisosByRolId:", err);
      }
      return [];
    });
};

const getPermisosIdByRolId = async (id) => {
  return axiosInstance
    .get(`/recursos_humanos/api/permisos/rol/${id}`)
    .then((response) => {
      const permisosId = response.data.map(
        (permiso) => permiso.permisosSistema.id
      );
      return permisosId;
    })
    .catch((err) => {
      console.error(err);
      return [];
    });
};

const getPermisosByRolIdAndPantallaId = async (rolId, pantallaId) => {
  console.log(
    "PermisosServices: getPermisosByRolIdAndPantallaId - Rol ID:",
    rolId,
    "Pantalla ID:",
    pantallaId
  );
  return axiosInstance
    .get(`recursos_humanos/api/permisos/rol/${rolId}/pantalla/${pantallaId}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      if (err.response) {
        console.error(
          "Detalles de la respuesta del backend:",
          err.response.data
        );
      } else {
        console.error(
          "Error en PermisosServices.getPermisosByRolIdAndPantallaId:",
          err
        );
      }
      return [];
    });
};

const postPermisosToRol = async (rolId, data) => {
  return axiosInstance.post(
    `/recursos_humanos/api/permisos/rol/${rolId}`,
    data
  );
};

// ==========================================================
// *** FUNCIÓN PARA OBTENER TODOS LOS USUARIOS ***
// ==========================================================
const getAllUsers = async () => {
  console.log("DEBUG: PermisosServices: Intentando obtener todos los usuarios...");
  // ¡IMPORTANTE! VERIFICA Y AJUSTA ESTA URL si tu backend usa una diferente.
  // Ejemplo: "/api/users", "/recursos_humanos/empleados", etc.
  const usersEndpoint = "/recursos_humanos/api/usuarios"; 

  return axiosInstance
    .get(usersEndpoint)
    .then((response) => {
      console.log("DEBUG: PermisosServices: Respuesta exitosa de getAllUsers:", response.data);
      // Asumimos que la API devuelve directamente un array de usuarios.
      // Si tu backend devuelve un objeto como { data: [...], total: ... },
      // podrías necesitar ajustar 'response.data' a 'response.data.data' aquí.
      return response.data;
    })
    .catch((err) => {
      console.error("DEBUG: PermisosServices: Error en getAllUsers:", err.response || err);
      if (err.response && err.response.data && err.response.data.message) {
        console.error("DEBUG: Mensaje del servidor:", err.response.data.message);
      }
      return []; 
    });
};


const PermisosServices = {
  getAllPermisos,
  getPermisosByRolId,
  getPermisosIdByRolId,
  getPermisosByRolIdAndPantallaId,
  postPermisosToRol,
  getAllUsers, // ¡IMPORTANTE: Asegúrate de que esta función esté exportada aquí!
};

export default PermisosServices;