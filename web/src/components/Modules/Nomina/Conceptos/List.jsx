import TableContainer from "@common/TableContainer";
import ConceptosService from "@services/nominas/conceptos.service";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";
import { Modal, Button } from "react-bootstrap";
import ConceptoDetalle from "./ConceptoDetalle";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import Swal from "sweetalert2";
import ReglaService from "@services/regla.service";
import FiltrosConcepto from "./FiltrosConcepto";

const ListaConceptos = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [conceptos, setConceptos] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(0);
  const [filtros, setFiltros] = useState({
    cveEstatal: "",
    cveFederal: "",
    descripcion: "",
    tipoConcepto: "",
    tipo: "",
  });

  const [showModal, setShowModal] = useState(false);
  const [selectedConcepto, setSelectedConcepto] = useState(null);

  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.CONCEPTO);

  const fetchData = async () => {
    setIsLoading(true);
    const response = await ConceptosService.getConceptos(
      page,
      rowsPerPage,
      filtros
    );
    console.log(response);
    setConceptos(response.content);
    setTotal(response.totalElements);
    setIsLoading(false);
  };

  const handleBuscar = () => {
    setPage(0);
    fetchData();
  };

  const handleDelete = (id) => {
    Swal.fire({
      title: "¿Estás seguro de querer eliminar?",
      text: "Se borrarán todos los datos",
      icon: "question",
      cancelButtonText: "Cancelar",
      showCancelButton: true,
      confirmButtonText: "Confirmar",
    }).then((response) => {
      if (response.isConfirmed) {
        setIsLoading(true);
        ConceptosService.deleteConcepto(id)
          .then((response) => {
            setIsLoading(false);
            Swal.fire({
              title: "Concepto eliminado correctamente",
              icon: "success",
              showConfirmButton: false,
              timer: 2000,
            }).then(() => {
              fetchData();
            });
          })
          .catch((err) => {
            setIsLoading(false);
            Swal.fire({
              title: "Error al intentar eliminar la Concepto",
              icon: "error",
              showConfirmButton: false,
              timer: 2000,
            });
          });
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

  const handleRowClick = async (concepto) => {
    setShowModal(true);
   setSelectedConcepto({ 
    ...concepto, 
    contenidoRegla: "Cargando...", 
    isrPersonalizadoFormula: "Cargando..." 
  });

  let conceptoCompleto = { ...concepto };
  try {
    const [reglaData, reglaIsrData] = await Promise.all([
      concepto.idRegla ? ReglaService.getReglaById(concepto.idRegla) : Promise.resolve(null),   
      concepto.idReglaIsrPersonalizado ? ReglaService.getReglaById(concepto.idReglaIsrPersonalizado) : Promise.resolve(null)
    ]);
    if (reglaData) {
      conceptoCompleto = {
        ...conceptoCompleto,
        contenidoRegla: reglaData.contenidoRegla || "Fórmula no especificada.",
        tipoRegla: reglaData.tipoRegla || "No especificado.",
      };
    }
    if (reglaIsrData) {
      conceptoCompleto = {
        ...conceptoCompleto,
        isrPersonalizadoFormula: reglaIsrData.contenidoRegla || "Fórmula no especificada.",
        tipoReglaIsrPersonalizado: reglaIsrData.tipoRegla || "No especificado.",
        isrPersonalizadoFormulaDescription: reglaIsrData.descripcion || "Sin descripción.",
      };
    }
  } catch (error) {
    console.error("Error al obtener los detalles de las reglas:", error);
    Swal.fire("Error", "No se pudieron cargar los detalles de las fórmulas.", "error");
    conceptoCompleto.contenidoRegla = "Error al cargar";
    conceptoCompleto.isrPersonalizadoFormula = "Error al cargar";
  }
  setSelectedConcepto(conceptoCompleto);
};

  const closeModal = () => {
    setShowModal(false);
    setSelectedConcepto(null);
  };

  useEffect(() => {
    fetchData();
  }, [page, rowsPerPage]);

  const addActionProps = {
    actionButtonClick: () => navigate("/nomina/configuracion-de-nomina/conceptos/nuevo-concepto"),
    actionButtonTitle: "Agregar Concepto",
  };
  
  const tableHeads = [
    "Código Estatal",
    "Código Federal",
    "Descripción",
    "Tipo de Concepto",
    "Tipo",
    ...(can("Editar Concepto") ? ["Acciones"] : []),
  ];

  return (
    <>
      <TableContainer
        title="Lista de Conceptos"
        tableHeads={tableHeads}
        customFiltro={
          <FiltrosConcepto
            filtros={filtros}
            setFiltros={setFiltros}
            onBuscar={handleBuscar}
          />
        }
        {...(can("Agregar Concepto") && addActionProps)}
        paginationConfig={{
          type: "lg",
          total: total,
          page: page,
          rowsPerPage: rowsPerPage,
          handleChangePage: handleChangePage,
          handleChangeRowsPerPage: handleChangeRowsPerPage,
        }}
      >
        {conceptos.map((concepto) => (
          <tr key={concepto.id} className="text-center">
            <td
              onClick={() => handleRowClick(concepto)}
              style={{ cursor: "pointer" }}
            >
              {concepto.codigoEstatal}
            </td>
            <td
              onClick={() => handleRowClick(concepto)}
              style={{ cursor: "pointer" }}
            >
              {concepto.codigoFederal}
            </td>
            <td
              onClick={() => handleRowClick(concepto)}
              style={{ cursor: "pointer" }}
            >
              {concepto.descripcion}
            </td>
            <td
              onClick={() => handleRowClick(concepto)}
              style={{ cursor: "pointer" }}
            >
              <span
                className={`badge ${
                  concepto.tipoConcepto === "P" ? "bg-success" : "bg-danger"
                }`}
              >
                {concepto.tipoConcepto === "P" ? "Percepción" : "Deducción"}
              </span>
            </td>
            <td
              onClick={() => handleRowClick(concepto)}
              style={{ cursor: "pointer" }}
            >
              {concepto.tipo}
            </td>
            <td className="d-flex justify-content-center gap-3">
              {can("Editar Concepto") && (
                <button
                  className="btn"
                  onClick={() => {
                    navigate(
                      `/nomina/configuracion-de-nomina/conceptos/editar-concepto/${concepto.id}`
                    );
                  }}
                >
                  Editar
                </button>
              )}
              {can("Eliminar Concepto") && (
              <button className="btn" onClick={() => handleDelete(concepto.id)}>
                Eliminar
              </button>
              )}
            </td>
          </tr>
        ))}
      </TableContainer>

      <Modal
        show={showModal}
        onHide={closeModal}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalles del Concepto</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <ConceptoDetalle concepto={selectedConcepto} />
        </Modal.Body>
        <Modal.Footer>
          <Button onClick={closeModal}>Cerrar</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default ListaConceptos;
