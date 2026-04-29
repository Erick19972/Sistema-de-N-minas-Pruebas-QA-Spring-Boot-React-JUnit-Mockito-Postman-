import { axiosInstance } from "@utils/axios.config";

const getFiltredNotes = async (idEmpleado, idTramite, idTipoNota) => {
  return axiosInstance
    .get(
      `recursos_humanos/notas/empleado/${idEmpleado}/tramite_id/${idTramite}/tipo_nota/${idTipoNota}`
    )
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      // console.error(err);
      return [];
    });
};

const getNotesByTramiteIdAndChecked = async (
  idEmpleado,
  idTramite,
  idTipoNota
) => {
  return axiosInstance.get(
    `recursos_humanos/notas/empleado/${idEmpleado}/tramite_id/${idTramite}/tipo_nota/${idTipoNota}/filtrado?revisado=false`
  );
};

const createNote = async (data) => {
  return axiosInstance
    .post("recursos_humanos/notas", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
    });
};

const editNote = async (data) => {
  return axiosInstance
    .put("recursos_humanos/notas", data)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
    });
};
const deleteNote = async (id) => {
  return axiosInstance
    .delete(`recursos_humanos/notas/${id}`)
    .then((response) => {
      return response.data;
    })
    .catch((err) => {
      console.error(err);
    });
};

const NoteService = {
  getFiltredNotes,
  getNotesByTramiteIdAndChecked,
  createNote,
  editNote,
  deleteNote,
};

export default NoteService;
