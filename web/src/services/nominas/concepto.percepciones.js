import { axiosInstance } from "@utils/axios.config";

const getNominaPercepcion = async () => {
  try {
    const response = await axiosInstance.get(
      "recursos_humanos/nomina-concepto-percepciones/obtenerDetallesDePercepcionesPorFiltro"
    );
    return response.data || [];
  } catch (err) {
    console.error("Error al obtener las percepciones:", err);
    return [];
  }
};

const getNombreCveFed = async () => {
  try {
    const response = await axiosInstance.get(
      "recursos_humanos/nomina-motor-cat-puestos/clave-federal"
    );
    return response.data;
  } catch (err) {
    console.error("Error al obtener las claves federales:", err);
    return [];
  }
};

const getNombrePuesto = async () => {
  try {
    const response = await axiosInstance.get(
      "recursos_humanos/catalogos-tipo-nomina/cat-tipo-puesto"
    );
    return response.data;
  } catch (err) {
    console.error("Error al obtener los puestos:", err);
    return [];
  }
};

const getNombreCategoria = async () => {
  try {
    const response = await axiosInstance.get(
      "recursos_humanos/catalogos-tipo-nomina/cat-tipo-categoria"
    );
    return response.data;
  } catch (err) {
    console.error("Error al obtener las categorías:", err);
    return [];
  }
};

const ConceptosPercepcionService = {
  getNominaPercepcion,
  getNombreCveFed,
  getNombrePuesto,
  getNombreCategoria,
};

export default ConceptosPercepcionService;
