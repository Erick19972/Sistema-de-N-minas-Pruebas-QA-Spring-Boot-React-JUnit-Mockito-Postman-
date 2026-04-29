import { useEffect, useState } from "react";
import TableContainer from "@common/TableContainer";
import ImagenesService from "@services/imagenesSistema.service";
import { useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";

const ListaTiposUsoImagenes = () => {
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [tiposUso, setTiposUso] = useState([]);
  const navigate = useNavigate();

  
  const [editingId, setEditingId] = useState(null);  //Guardar el Id de la fila editada
  const [formData, setFormData] = useState({}); //Guardar la infromacion de la fila seleccionada
  const [isUpdating, setIsUpdating] = useState(false); 

  const editButtons = Swal.mixin({
    customClass: {
      confirmButton: "btn btn-success ms-3",
      cancelButton: "btn btn-danger",
    },
    buttonsStyling: false,
  });

  const fetchData = async () => {
    setIsLoading(true);
    try {
      const tipos = await ImagenesService.getTiposUsoImagenes();
      setTiposUso(tipos);
    } catch (error) {
      console.error("Error al cargar los datos:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleDelete = async (id) => {
    const result = await editButtons.fire({
      title: "¿Estás seguro de eliminar?",
      text: "¡No podrás revertir esta acción!",
      icon: "warning",
      showCancelButton: true,
      confirmButtonText: "Sí, ¡eliminar!",
      cancelButtonText: "Cancelar",
      reverseButtons: true
    });

    if (result.isConfirmed) {
      setIsLoading(true);
      try {
        const response = await ImagenesService.deleteTipoUsoImagenes(id);
        await editButtons.fire({
          title: "¡Eliminado!",
          text: response.data.mensaje || "El registro ha sido eliminado.",
          icon: "success",
          timer: 2000,
          showConfirmButton: false,
        });
        fetchData();
      } catch (err) {
        console.error("Error al eliminar:", err);
        editButtons.fire({
          title: "Error",
          text: "No se pudo eliminar el registro.",
          icon: "error",
        });
      } finally {
        setIsLoading(false);
      }
    }
  };

  const handleEdit = (row) => {
    setEditingId(row.id);
    setFormData({ ...row }); // Carga los datos de la fila en el estado del formulario
  };

  const handleCancelEdit = () => {
    setEditingId(null); 
    setFormData({});
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData((prevData) => ({
      ...prevData,
      [name]: value,
    }));
  };

   const handleUpdate = async (id) => {
    const requiredFields = {
        nombreArchivo: "",
        usoDescripcion: "",
        alto: "",
        ancho: "",
        nombrePantalla: "",
        nombreSeccion: ""
    };

    for (const field in requiredFields) {
        if (!formData[field] || String(formData[field]).trim() === '') {
            editButtons.fire({
                title: "Campo Requerido",
                text: `El campo "${requiredFields[field]}" no puede estar vacío.`,
                icon: "error",
            });
            return;
        }
    }

    setIsUpdating(true);
    try {
      await ImagenesService.updateTipoUsoImagenes(id, formData);

      await editButtons.fire({
        title: "¡Actualizado!",
        text: "El registro se actualizó correctamente.",
        icon: "success",
        timer: 2000,
        showConfirmButton: false,
      });

      setEditingId(null); 
      fetchData();

    } catch (error) {
      console.error("Error al actualizar el registro:", error);
      editButtons.fire({
        title: "Error",
        text: "No se pudo actualizar el registro.",
        icon: "error",
      });
    } finally {
      setIsUpdating(false); 
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <TableContainer
      title="Lista Tipos Uso Imágenes"
      tableHeads={[
        "ID", "Nombre Archivo", "Descripcion", "Alto", "Ancho",
        "Nombre Pantalla", "Nombre Sección", "Acciones"
      ]}
      actionButtonClick={() => navigate("crear-tipo-uso-imagenes")}
      actionButtonTitle={"Añadir Tipo Uso Imágenes"}
    >
      {tiposUso.map((t) => (
        editingId === t.id ? (
          <tr key={t.id}>
            <td>{t.id}</td>
            <td><input type="text" className="form-control" name="nombreArchivo" value={formData.nombreArchivo || ''} onChange={handleInputChange} /></td>
            <td><input type="text" className="form-control" name="usoDescripcion" value={formData.usoDescripcion || ''} onChange={handleInputChange} /></td>
            <td><input type="number" className="form-control" name="alto" value={formData.alto || ''} onChange={handleInputChange} /></td>
            <td><input type="number" className="form-control" name="ancho" value={formData.ancho || ''} onChange={handleInputChange} /></td>
            <td><input type="text" className="form-control" name="nombrePantalla" value={formData.nombrePantalla || ''} onChange={handleInputChange} /></td>
            <td><input type="text" className="form-control" name="nombreSeccion" value={formData.nombreSeccion || ''} onChange={handleInputChange} /></td>
            <td>
              <div className="d-flex justify-content-center gap-2">
                <button className="btn btn-success btn-sm" onClick={() => handleUpdate(t.id)} disabled={isUpdating}>
                  {isUpdating ? "Guardando..." : "Guardar"}
                </button>
                <button className="btn btn-secondary btn-sm" onClick={handleCancelEdit} disabled={isUpdating}>
                  Cancelar
                </button>
              </div>
            </td>
          </tr>
        ) : (
          <tr key={t.id}>
            <td>{t.id}</td>
            <td>{t.nombreArchivo}</td>
            <td>{t.usoDescripcion}</td>
            <td>{t.alto}</td>
            <td>{t.ancho}</td>
            <td>{t.nombrePantalla}</td>
            <td>{t.nombreSeccion}</td>
            <td>
              <div className="d-flex justify-content-center gap-2">
                <button className="btn btn-outline-primary btn-sm" onClick={() => handleEdit(t)}>
                  Editar
                </button>
                <button className="btn btn-outline-danger btn-sm" onClick={() => handleDelete(t.id)}>
                  Eliminar
                </button>
              </div>
            </td>
          </tr>
        )
      ))}
    </TableContainer>
  );
};

export default ListaTiposUsoImagenes;