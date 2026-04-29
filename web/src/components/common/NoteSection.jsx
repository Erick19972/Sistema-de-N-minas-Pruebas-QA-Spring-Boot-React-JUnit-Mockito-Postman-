import NoteService from "../../services/note.service";
import { useEffect, useState } from "react";
import { BsTrash2Fill } from "react-icons/bs";
import { BiSolidEditAlt } from "react-icons/bi";
import { loadHook as loadState } from "@utils/lattice-design";
import Swal from "sweetalert2";
import { usePermission } from "@hooks/usePermission";
import PermisosServices from "@services/permisos.service";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

export default function NoteSection({
  notes,
  setNotes,
  tipoNotaId,
}) {
  const { can, isReady } = usePermission();
  const [add, setAdd] = useState(false);
  const [erase, setErase] = useState(false);
  const [edit, setEdit] = useState(false);
  const [theme] = loadState("useTheme");
  const [note, setNote] = useState("");
  const [editingNoteId, setEditingNoteId] = useState(null);
  const [editingContent, setEditingContent] = useState("");
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  usePermissionScreens([
    PANTALLAS.CARGAR_DOCUMENTO_FILIACION,
    PANTALLAS.CARGAR_DOCUMENTO_FUP,
  ]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const personaData = JSON.parse(
    localStorage.getItem("personaData")
  );

  const fetchNotes = async () => {
    setIsLoading(true);
    const notes = await NoteService.getFiltredNotes(
      personaData.idEmpleado,
      personaData.tramiteId,
      tipoNotaId
    );
    setNotes(notes);
    setIsLoading(false);
  };

  const addNote = async () => {
    if (!note.trim()) return;

    await NoteService.createNote({
      tipoNotaId: tipoNotaId,
      tramiteEmpleadoId: personaData.tramiteId,
      descripcion: note,
      usuarioCreacionId: usuarioSIAPSEZ.id,
      revisada: false,
      usuarioRevisionId: null,
    });
    setNote("");
    fetchNotes();
  };

  const deleteNote = async (id) => {
    const result = await Swal.fire({
      title: "¿Eliminar nota?",
      text: "Esta acción no se puede deshacer. ¿Deseas continuar?",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, eliminar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      await NoteService.deleteNote(id);
      await fetchNotes();
      Swal.fire({
        title: "¡Nota eliminada!",
        text: "La nota ha sido eliminada correctamente.",
        icon: "success",
        timer: 2000,
        showConfirmButton: false,
      });
    }
  };

  const saveEdit = async () => {
    if (!editingContent.trim()) return;

    await NoteService.editNote({
      id: editingNoteId,
      descripcion: editingContent,
    });
    setEditingNoteId(null);
    setEditingContent("");
    fetchNotes();
  };

  const handleEditKeyDown = (e) => {
    if (e.key === "Enter") saveEdit();
    if (e.key === "Escape") {
      setEditingNoteId(null);
      setEditingContent("");
    }
  };

  useEffect(() => {
    if (isReady) {
      if (tipoNotaId == 1) {
        setAdd(can("Agregar Nota Filiacion"));
        setEdit(can("Editar Nota Filiacion"));
        setErase(can("Borrar Nota Filiacion"));
      } else {
        setAdd(can("Agregar Nota Tramites"));
        setEdit(can("Editar Nota Tramites"));
        setErase(can("Borrar Nota Tramites"));
      }
    }
  }, [can, tipoNotaId]);

  return (
    <div
      className="d-flex flex-column align-items-start justify-content-start ms-auto w-100"
      // style={{ maxWidth: "600px" }}
    >
      <h4 className="text-xl fw-semibold mb-2">Notas</h4>
      {notes.length > 0 ? (
        <div className="mx-auto w-100 border border-2 rounded mb-3">
          <ul className="list-group list-group-flush bg-transparent">
            {notes.map((n, index) => {
              const isEditing = editingNoteId === n.id;
              const [title, ...rest] =
                n.descripcion.split(":");
              const content = rest.join(":").trim();
              const fullText = !n.descripcion.includes(":")
                ? n.descripcion
                : `${title.trim()}: ${content}`;

              return (
                <li
                  className={`list-group-item d-flex justify-content-between align-items-center rounded bg-${theme}`}
                  key={index}
                >
                  <div className="flex-grow-1 me-2">
                    {isEditing ? (
                      <input
                        type="text"
                        value={editingContent}
                        onChange={(e) =>
                          setEditingContent(e.target.value)
                        }
                        onKeyDown={handleEditKeyDown}
                        className="form-control"
                        autoFocus
                      />
                    ) : (
                      <p className="mb-0 text-white">
                        {n.descripcion.includes(":") ? (
                          <>
                            <strong className="text-danger">
                              {title.trim()}
                            </strong>
                            {content && `: ${content}`}
                          </>
                        ) : (
                          fullText
                        )}
                      </p>
                    )}
                  </div>

                  <div className="d-flex align-items-center">
                    {isEditing ? (
                      <button
                        onClick={saveEdit}
                        className="btn btn-sm btn-success me-2"
                        title="Guardar"
                      >
                        Guardar
                      </button>
                    ) : (
                      edit && (
                        <span
                          role="button"
                          onClick={() => {
                            setEditingNoteId(n.id);
                            setEditingContent(fullText);
                          }}
                          className="text-white cursor-pointer me-2 fs-5"
                          title="Editar nota"
                        >
                          <BiSolidEditAlt />
                        </span>
                      )
                    )}
                    {erase && (
                      <span
                        role="button"
                        onClick={() => deleteNote(n.id)}
                        className="text-white cursor-pointer fs-5"
                        title="Eliminar nota"
                      >
                        <BsTrash2Fill />
                      </span>
                    )}
                  </div>
                </li>
              );
            })}
          </ul>
        </div>
      ) : (
        <p className="w-100 text-start mb-4">
          No hay notas.
        </p>
      )}

      {add && (
        <div className="d-flex gap-2 mb-4 w-100">
          <input
            type="text"
            value={note}
            onChange={(e) => setNote(e.target.value)}
            onKeyDown={(e) =>
              e.key === "Enter" && addNote()
            }
            placeholder="Escribe una nota..."
            className="form-control me-2"
          />
          <button
            onClick={addNote}
            className="btn btn-primary"
          >
            Agregar
          </button>
        </div>
      )}
    </div>
  );
}
