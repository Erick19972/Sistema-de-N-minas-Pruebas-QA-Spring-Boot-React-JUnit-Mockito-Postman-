import ConceptosOficioService from "@services/nominas/conceptosOficio.service";
import ReglaService from "@services/regla.service";
import Card from "@utilitiesComponents/card/Card";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";
import { Button, Dropdown, Modal } from "react-bootstrap";
import ConceptoPorOficioDetalle from "./ConceptoPorOficioDetalle";
import TableContainer from "@common/TableContainer";
import Swal from "sweetalert2";
import FiltrosConceptoPorOficio from "./FiltroConceptosPorOficio";
import { usePermission } from "@hooks/usePermission";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { use } from "react";

const ListaConceptosPorOficios = () => {
  const navigate = useNavigate();
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CONCEPTOS_POR_OFICIOS);
  const [showModal, setShowModal] = useState(false);
  const [conceptoSeleccionado, setConceptoSeleccionado] = useState(null);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [conceptos, setConceptos] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(0);
  const [filtros, setFiltros] = useState({
    rfc: "",
    nombre: "",
    cveEstatal: "",
    descripcion: "",
    numeroEmpleado: "",
    desde: "",
    hasta: "",
  });

  const fetchData = async () => {
    setIsLoading(true);
    const conceptos = await ConceptosOficioService.getEmpleadosPorOficio(
      page,
      rowsPerPage,
      filtros
    );
    console.log(conceptos);
    setConceptos(conceptos.content);
    setTotal(conceptos.totalElements);
    setIsLoading(false);
  };

  const handleBuscar = () => {
    setPage(0);
    fetchData();
  };

  const handleDelete = async (id) => {
    Swal.fire({
      title: "¿Estás seguro de querer eliminar?",
      text: "Se borrarán todos los datos",
      icon: "question",
      cancelButtonText: "Cancelar",
      showCancelButton: true,
      confirmButtonText: "Confirmar",
    }).then(async (result) => {
      if (result.isConfirmed) {
        setIsLoading(true);

        try {
          const incidencia =
            await ConceptosOficioService.getConceptoPorOficioById(id);
          if (
            incidencia &&
            incidencia.beneficiario &&
            incidencia.beneficiario.idRegla
          ) {
            try {
              await ReglaService.deleteRegla(incidencia.beneficiario.idRegla);
              console.log(
                `Regla ${incidencia.beneficiario.idRegla} eliminada.`
              );
            } catch (reglaErr) {
              console.error(
                `Error al intentar eliminar la regla ${incidencia.beneficiario.idRegla}. 
                Se continuará con la eliminación de la incidencia.`,
                reglaErr
              );
            }
          }
          await ConceptosOficioService.deleteConceptoPorOficio(id);
          setIsLoading(false);
          Swal.fire({
            title: "Incidencia eliminada correctamente",
            icon: "success",
            showConfirmButton: false,
            timer: 2000,
          }).then(() => {
            fetchData();
          });
        } catch (err) {
          console.error(err);
          setIsLoading(false);
          Swal.fire({
            title: "Error al intentar eliminar la Incidencia",
            text: err.message || "Ocurrió un error desconocido",
            icon: "error",
            showConfirmButton: false,
            timer: 2000,
          });
        }
      }
    });
  };

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

 const handleRowClick = async (conceptoDeLista) => {
  setIsLoading(true);
  setShowModal(true);
  setConceptoSeleccionado(null); 

  try {
    const fullIncidencia =
      await ConceptosOficioService.getConceptoPorOficioById(
        conceptoDeLista.id
      );
    if (!fullIncidencia || Object.keys(fullIncidencia).length === 0) {
      throw new Error("La respuesta del servicio de detalle vino vacía.");
    }

    let finalDetails = { ...conceptoDeLista, ...fullIncidencia };
    if (
      (fullIncidencia.percepcion_id == 300 ||
        fullIncidencia.codigoEstatal == "60") &&
      fullIncidencia.tipo_calculo == 2 &&
      fullIncidencia.beneficiario?.idRegla
    ) {
      const reglaData = await ReglaService.getReglaById(
        fullIncidencia.beneficiario.idRegla
      );
      
      if (reglaData) {
        finalDetails.reglaDetalle = reglaData; 
      }
    }
    setConceptoSeleccionado(finalDetails);

  } catch (error) {
    console.error("Error al cargar detalle de incidencia:", error);
    Swal.fire("Error", "No se pudo cargar el detalle completo.", "error");
    setShowModal(false);
  } finally {
    setIsLoading(false);
  }
};

  const handleCloseModal = () => {
    setShowModal(false);
    setConceptoSeleccionado(null);
  };

  useEffect(() => {
    fetchData();
  }, []);

  useEffect(() => {
    fetchData();
  }, [page, rowsPerPage]);

  const addActionProps = {
    actionButtonClick: () => navigate("nueva-alta-incidencia"),
    actionButtonTitle: "Añadir Alta de Incidencia",
  };
  const permisoAcciones =
    can("Editar Concepto por Oficio") || can("Eliminar Concepto por Oficio");

  const tableHeads = [
    "Num Empleado",
    "RFC",
    "Clave Estatal",
    // "Clave Federal",
    // "Tipo",
    "Monto",
    "Desde",
    "Hasta",
    ...(permisoAcciones ? ["Acciones"] : []),
  ];

  return (
    <>
      <TableContainer
        title="Lista de Alta de Incidencias"
        tableHeads={tableHeads}
        customFiltro={
          <FiltrosConceptoPorOficio
            filtros={filtros}
            setFiltros={setFiltros}
            onBuscar={handleBuscar}
          />
        }
        {...(can("Agregar Concepto por Oficio") && addActionProps)}
        paginationConfig={{
          type: "lg",
          total: total,
          page: page,
          rowsPerPage: rowsPerPage,
          handleChangePage: handleChangePage,
          handleChangeRowsPerPage: handleChangeRowsPerPage,
        }}
      >
        {conceptos.map((c) => (
          <tr key={c.id}>
            <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {parseInt(c.numeroEmpleado)}
            </td>
            <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.rfc}
            </td>
            <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.codigoEstatal || "—"}
            </td>
            {/* <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.codigoFederal || "—"}
            </td> */}
            {/* <td className="text-center">{c.tipoCalculo}</td> */}
            <td
              className="text-end"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.monto
                ? `$${Number(c.monto).toLocaleString("es-MX", {
                    minimumFractionDigits: 2,
                    maximumFractionDigits: 2,
                  })}`
                : "$0.00"}
            </td>
            <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.desde || "—"}
            </td>
            <td
              className="text-center"
              onClick={() => handleRowClick(c)}
              style={{ cursor: "pointer" }}
            >
              {c.hasta || "—"}
            </td>
            {permisoAcciones && (
              <td className="d-flex justify-content-center gap-3">
                {can("Editar Concepto por Oficio") && (
                  <button
                    className="btn"
                    onClick={() =>
                      navigate(`/nomina/alta-de-incidencias/${c.id}`)
                    }
                  >
                    Editar
                  </button>
                )}
                {can("Eliminar Concepto por Oficio") && (
                  <button className="btn" onClick={() => handleDelete(c.id)}>
                    Eliminar
                  </button>
                )}
              </td>
            )}
          </tr>
        ))}
      </TableContainer>

      <Modal
        show={showModal}
        onHide={handleCloseModal}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalle del Concepto por Oficio</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {isLoading || !conceptoSeleccionado ? (
            <div className="text-center p-5">
              <p>Cargando...</p>
            </div>
          ) : (
            <ConceptoPorOficioDetalle concepto={conceptoSeleccionado} />
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button onClick={handleCloseModal}>Cerrar</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default ListaConceptosPorOficios;
