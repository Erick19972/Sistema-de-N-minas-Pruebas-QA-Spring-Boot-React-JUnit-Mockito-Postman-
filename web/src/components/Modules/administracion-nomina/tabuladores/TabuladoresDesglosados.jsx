import TabuladoresService from "@services/nominas/tabuladores.service";
import { useEffect, useState } from "react";
import { loadHook as loadState } from "@utils/lattice-design";
import TableContainer from "@common/TableContainer";
import { useNavigate } from "react-router-dom";
import { Button, Dropdown, Modal } from "react-bootstrap";
import { BsThreeDotsVertical } from "react-icons/bs";
import Swal from "sweetalert2";
import TabuladorDetalle from "./TabuladorDetalle";
import FiltroTabuladores from "./FiltroTabuladores";

const TabuladoresDesglosados = ({ tab, onChangeView = () => {} }) => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [tabuladores, setTabuladores] = useState([]);
  const [tabuladorSeleccionado, setTabuladorSeleccionado] = useState(null);
  const [showModal, setShowModal] = useState();
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState();
  const tableHeads = [
    "Tipo",
    "Clave Federal",
    "Puesto",
    "Categoría",
    "Código Estatal",
    "Código Federal",
    "Descripción",
    "Monto",
    "Acciones",
  ];
  const [filtros, setFiltros] = useState({
    cveFed: "",
    puesto: "",
    categoria: "",
    cveFedId: null,
    puestoId: null,
    categoriaId: null,
  });

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const fetchData = async () => {
    setIsLoading(true);
    try {
      const response = await TabuladoresService.getTabuladores({
        tabuladorNombreId: tab.tabId,
        cveFedId: filtros.cveFedId,
        puestoId: filtros.puestoId,
        categoriaId: filtros.categoriaId,
        page,
        size: rowsPerPage,
      });
      setTabuladores(response.content || []);
      setTotal(response.totalElements || 0);
    } catch (error) {
      console.error("Error al obtener tabuladores:", error);
      setTabuladores([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  };

  const handleRowClick = (tab) => {
    setTabuladorSeleccionado(tab);
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setTabuladorSeleccionado(null);
  };

  const handleEdit = (id) => {
    navigate("editar-tabulador", {
      state: { tabId: id, nombreTabId: tab.tabId },
    });
  };

  const handleDelete = async (id) => {
    Swal.fire({
      title: "¿Estás seguro de querer eliminar el tabulador?",
      text: "No se podrá recuperar la información una vez eliminada.",
      icon: "question",
      confirmButtonText: "Confirmar",
      showCancelButton: true,
      cancelButtonText: "Cancelar",
    }).then((response) => {
      if (response.isConfirmed) {
        setIsLoading(true);
        TabuladoresService.deleteTabulador(id)
          .then(() => {
            setIsLoading(false);
            Swal.fire({
              title: "¡Tabulador eliminado con éxito!",
              icon: "success",
              showConfirmButton: false,
              timer: 2000,
            }).then(() => fetchData());
          })
          .catch((err) => {
            console.error(err);
            setIsLoading(false);
            Swal.fire({
              title: "Error al intentar eliminar el tabulador",
              icon: "warning",
              showConfirmButton: false,
              timer: 2000,
            });
          });
      }
    });
  };

  const handleBuscar = () => {
    if (page !== 0) {
      setPage(0);
    } else {
      fetchData();
    }
  };

  useEffect(() => {
    if (tab.tabId) {
      fetchData();
    }
  }, [page, rowsPerPage, tab.tabId]);

  useEffect(() => {
    if (!tab.tabId) {
      navigate("/nomina/configuracion-de-nomina/tabuladores");
    }
    fetchData();
  }, []);

  return (
    <>
      <TableContainer
        title={`${tab.nombre} - ${tab.descripcion}`}
        tableHeads={tableHeads}
        actionButtonClick={() =>
          navigate("crear-tabulador", {
            state: {
              nombreTabId: tab.tabId,
            },
          })
        }
        actionButtonTitle="Crear Tabulador"
        secondActionButtonClick={() => onChangeView()}
        secondActionButtonTitle="Agrupados"
        customFiltro={
          <FiltroTabuladores
            filtros={filtros}
            setFiltros={setFiltros}
            onSearch={handleBuscar}
          />
        }
        paginationConfig={{
          type: "lg",
          total: total,
          page: page,
          rowsPerPage: rowsPerPage,
          handleChangePage: handleChangePage,
          handleChangeRowsPerPage: handleChangeRowsPerPage,
        }}
      >
        {tabuladores.length > 0 ? (
          tabuladores.map((t) => (
            <tr>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.tabulador.nombre}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.cveFed.cvefed}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.puesto.name}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.categoria.name || "-"}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.percepcion.codigoEstatal}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.percepcion.codigoFederal}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.percepcion.descripcion}
              </td>
              <td
                onClick={() => handleRowClick(t)}
                style={{ cursor: "pointer" }}
              >
                {t.ammount}
              </td>
              <td>
                <Dropdown align="end">
                  <Dropdown.Toggle
                    as="div"
                    className="bg-red-500 text-white rounded-circle d-flex align-items-center justify-content-center"
                    style={{
                      width: "36px",
                      height: "36px",
                      cursor: "pointer",
                    }}
                  >
                    <BsThreeDotsVertical size={20} />
                  </Dropdown.Toggle>

                  <Dropdown.Menu>
                    <Dropdown.Item onClick={() => handleEdit(t.id)}>
                      Editar
                    </Dropdown.Item>
                    <Dropdown.Item onClick={() => handleDelete(t.id)}>
                      Eliminar
                    </Dropdown.Item>
                  </Dropdown.Menu>
                </Dropdown>
              </td>
            </tr>
          ))
        ) : (
          <tr>
            <td
              className="text-center fs-6 fw-bold"
              colSpan={tableHeads.length}
            >
              No existen tabuladores asignados
            </td>
          </tr>
        )}
      </TableContainer>
      <Modal
        show={showModal}
        onHide={closeModal}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalles del Tabulador</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <TabuladorDetalle tab={tabuladorSeleccionado} />
        </Modal.Body>
        <Modal.Footer>
          <Button onClick={closeModal}>Cerrar</Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default TabuladoresDesglosados;
