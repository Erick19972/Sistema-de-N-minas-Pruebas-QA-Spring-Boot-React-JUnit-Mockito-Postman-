import { useState, useEffect } from "react";
import TableContainer from "@common/TableContainer";
import { useNavigate } from "react-router-dom";
import Swal from "sweetalert2";
import { Button, Modal } from "react-bootstrap";
import ConfiguracionNominaService from "@services/nominas/configuracion.nomina";
import { loadHook as loadState } from "@utils/lattice-design";
import ParametroNominaDetalle from "./ParametroNominaDetalle";
import { usePermission } from "@hooks/usePermission";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";

const ListaParametrosNomina = () => {
  const navigate = useNavigate();
  const [parametros, setParametros] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [showDetailModal, setShowDetailModal] = useState(false);
  const [selectedParametro, setSelectedParametro] = useState(null);
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.PARAMETRO_DE_NOMINA);

   useEffect(() => {
    const cargarParametros = async () => {
      try {
        const data = await ConfiguracionNominaService.getParametrosNomina();
        setParametros(data);
      } catch (error) {
        console.error("Error en la carga de paramatros:", error);
        Swal.fire(
          "Error",
          "No se pudieron cargar los parámetros de nómina.",
          "error"
        );
      } finally {
        setIsLoading(false);
      }
    };
    cargarParametros();
  }, []);
  
  //MANEJO DEL MODAL
  const handleShowDetails = (parametro) => {
    setSelectedParametro(parametro);
    setShowDetailModal(true);
  };

  const handleCloseDetails = () => {
    setShowDetailModal(false);
    setSelectedParametro(null);
  };
  const handleShowUma = async () => {
    setIsLoading(true);
    try {
      const umaData = await ConfiguracionNominaService.getParametroUma();
      if (umaData) {
        handleShowDetails(umaData);
      } else {
        Swal.fire(
          "No encontrado",
          "No se encontró el parámetro para UMA.",
          "info"
        );
      }
    } catch (error) {
      console.error("Error al cargar parámetro UMA:", error);
      Swal.fire("Error", "No se pudo cargar la información de UMA.", "error");
    } finally {
      setIsLoading(false);
    }
  };
  const handleShowSalarioMinimo = async () => {
    setIsLoading(true);
    try {
      const salarioData =
        await ConfiguracionNominaService.getParametroSalarioMinimo();
      if (salarioData) {
        handleShowDetails(salarioData);
      } else {
        Swal.fire(
          "No encontrado",
          "No se encontró el parámetro para Salario Mínimo.",
        );
      }
    } catch (error) {
      console.error("Error al cargar parámetro Salario Mínimo:", error);
      Swal.fire(
        "Error",
        "No se pudo cargar la información de Salario Mínimo.",
      );
    } finally {
      setIsLoading(false);
    }
  };

  const handleEliminar = (id) => {
    Swal.fire({
      title: "¿Estás seguro?",
      text: "No podrás revertir esta acción.",
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, eliminar",
      cancelButtonText: "Cancelar",
    }).then(async (result) => {
      if (result.isConfirmed) {
        try {
          await ConfiguracionNominaService.deleteParametroNomina(id);
          setParametros(parametros.filter((p) => p.id !== id));
          Swal.fire(
            "¡Eliminado!",
            "El parámetro ha sido eliminado.",
            "success"
          );
        } catch (error) {
          console.error("Error al eliminar el parámetro:", error);
          Swal.fire("Error", "No se pudo eliminar el parámetro.", "error");
        }
      }
    });
  };

  const permisoAcciones = can("Editar Parámetro de Nómina") || can("Eliminar Parámetro de Nómina");

  const addActionProps = {
    actionButtonClick: () => navigate("nuevo-parametro-nomina"),
    actionButtonTitle: "Crear Parámetro de Nómina",
  };
  const tableHeads = [
    "ID",
    "Nombre",
    "Descripción",
    ...(permisoAcciones ? ["Acciones"] : []),
  ];

  return (
    <>
      <div className="d-flex justify-content-end mb-3 gap-2">
        <Button variant="outline-primary" onClick={handleShowUma}>
          Ver UMA
        </Button>
        <Button variant="outline-primary" onClick={handleShowSalarioMinimo}>
          Ver Salario Mínimo
        </Button>
      </div>
      <TableContainer
        title="Parámetros de Nómina"
        tableHeads={tableHeads}
        {...can("Agregar Parámetro de Nómina") && addActionProps}
        isLoading={isLoading}
      >
        {parametros.map((parametro) => (
          <tr key={parametro.id}>
            <td
              className="text-center"
              style={{ cursor: "pointer" }}
              onClick={() => handleShowDetails(parametro)}
            >
              {parametro.id}
            </td>
            <td
              className="text-center"
              style={{ cursor: "pointer" }}
              onClick={() => handleShowDetails(parametro)}
            >
              {parametro.clave}
            </td>
            <td
              className="text-center"
              style={{ cursor: "pointer" }}
              onClick={() => handleShowDetails(parametro)}
            >
              {parametro.descripcion || "-"}
            </td>
            {permisoAcciones && (
            <td className="d-flex justify-content-center gap-3">
              {can("Editar Parámetro de Nómina") && (
              <Button
                className="btn"
                onClick={() =>
                  navigate(`editar-parametro-nomina/${parametro.id}`)
                }
              >
                Editar
              </Button>
              )}
              {can("Eliminar Parámetro de Nómina") && (
              <Button
                className="btn"
                onClick={() => handleEliminar(parametro.id)}
              >
                Eliminar
              </Button>
              )}
            </td>
            )}
          </tr>
        ))}
           {" "}
      </TableContainer>
      <Modal
        show={showDetailModal}
        onHide={handleCloseDetails}
        size="lg"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalle del Parámetro de Nómina</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <ParametroNominaDetalle parametro={selectedParametro} />
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={handleCloseDetails}>
            Cerrar
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default ListaParametrosNomina;
