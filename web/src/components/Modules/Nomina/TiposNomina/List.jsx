import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import TableContainer from "@common/TableContainer";
import Swal from "sweetalert2";

import { usePermission } from "@hooks/usePermission";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { axiosInstance } from "@utils/axios.config";

const ListaTiposNomina = () => {
  const navigate = useNavigate();

  const [tiposNomina, setTiposNomina] = useState([]);
  const [loading, setLoading] = useState(true);

  // Función para eliminar un tipo de nómina
  const handleEliminar = async (id) => {
    const result = await Swal.fire({
      title: "¿Estás seguro?",
      text: "¿Deseas eliminar este tipo de nómina?",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#b91c1c", // Rojo
      cancelButtonColor: "#6b7280", // Gris
      confirmButtonText: "Sí, eliminar",
      cancelButtonText: "Cancelar",
    });

    if (!result.isConfirmed) return;

    try {
      await axiosInstance.delete(
        `/recursos_humanos/api/nomina/tipos-nomina/${id}`
      );

      await Swal.fire({
        icon: "success",
        title: "Eliminado",
        text: "Tipo de nómina eliminado correctamente.",
        timer: 2000,
        showConfirmButton: false,
      });

      // Actualiza la lista eliminando el elemento
      setTiposNomina((prev) => prev.filter((item) => item.id !== id));
    } catch (error) {
      console.error("Error al eliminar:", error);

      Swal.fire({
        icon: "error",
        title: "Error",
        text: "Ocurrió un error al eliminar el tipo de nómina.",
      });
    }
  };

  useEffect(() => {
    const fetchTiposNomina = async () => {
      try {
        const response = await axiosInstance.get(
          "/recursos_humanos/api/nomina/tipos-nomina"
        );
        setTiposNomina(response.data);
      } catch (error) {
        console.error("Error al obtener tipos de nómina:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchTiposNomina();
  }, []);

  // Redirige al formulario con el ID como query param
  const handleActualizar = (item) => {
    navigate(
      `/nomina/configuracion-de-nomina/tipos-nomina/crear-tipo-nomina?id=${item.id}`
    );
  };

  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.TIPO_NOMINA);

  const addActionProps = {
    actionButtonClick: () => navigate("crear-tipo-nomina"),
    actionButtonTitle: "Agregar Tipo Nómina",
  };

  return (
    <>
      <TableContainer
        title="Lista de Tipos de Nómina"
        actionButtonClick={() => navigate("crear-tipo-nomina")}
        actionButtonTitle="Agregar Tipo Nómina"
        tableHeads={[
          "Id",
          "Tipo de Nómina",
          "Descripción",
          "Estatus",
          "Concepto",
        ]}
        {...(can("Alta de tipo de Nómina") && addActionProps)}
        actionsTh
      >
        {loading ? (
          <tr>
            <td colSpan="6" className="text-center py-4">
              Cargando...
            </td>
          </tr>
        ) : tiposNomina.length === 0 ? (
          <tr>
            <td colSpan="6" className="text-center py-4">
              No se encontraron Tipos de Nómina
            </td>
          </tr>
        ) : (
          tiposNomina.map((item) => (
            <tr key={item.id}>
              <td className="text-center px-4 py-2">{item.id}</td>
              <td className="text-center px-4 py-2">{item.tipoNomina}</td>
              <td className="text-center px-4 py-2">{item.descripcion}</td>
              <td className="text-center px-4 py-2">
                {item.habilitado === 1 ? "Activo" : "Inactivo"}
              </td>
              <td className="text-center px-4 py-2">{item.concepto || ""}</td>
              <td className="text-center px-4 py-2">
                <button
                  className="bg-yellow-500 hover:bg-yellow-600 text-white text-sm px-3 py-1 rounded"
                  onClick={() => handleActualizar(item)}
                >
                  Actualizar
                </button>
                &nbsp;&nbsp;
                <button
                  className="bg-red-600 hover:bg-red-700 text-white text-sm px-3 py-1 rounded"
                  onClick={() => handleEliminar(item.id)}
                >
                  Eliminar
                </button>
              </td>
            </tr>
          ))
        )}
      </TableContainer>
    </>
  );
};

export default ListaTiposNomina;
