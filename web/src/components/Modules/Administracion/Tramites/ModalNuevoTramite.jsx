import TableContainer from "@common/TableContainer";
import EmpleadoService from "@services/empleado.service";
import React, { useEffect, useState } from "react";
import { Modal, Button, Form, Row, Col } from "react-bootstrap";
import { loadHook as loadState } from "@utils/lattice-design";
import { useNavigate } from "react-router-dom";
import FormField from "@common/FormField";
import CatalogosService from "@services/catalogos.service";
import TramiteService from "@services/tramite.service";

const ModalNuevoTramite = ({ show, handleClose }) => {
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [showDetalles, setShowDetalles] = useState(false);
  const [empleados, setEmpleados] = useState(null);
  const [tiposTramite, setTiposTramite] = useState([]);
  const [opcionesFiltro] = loadState("useOpcionesFiltro");
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [empleadoSeleccionado, setEmpleadoSeleccionado] = useState(null);
  const [plazasEmpleado, setPlazasEmpleado] = useState([]);
  const [tipoTramite, setTipoTramite] = useState();
  const [select2, setSelect2] = useState("2");
  const navigate = useNavigate();

  const fetchData = async () => {
    setIsLoading(true);
    const empleadosData = await EmpleadoService.getEmpleadosPaginados(
      page,
      rowsPerPage
    );
    setEmpleados(empleadosData);
    setIsLoading(false);
  };

  const handleRowClick = async (empleado) => {
    setEmpleadoSeleccionado(empleado);
    setShowDetalles(true);
    const plazas = await getPlazas(empleado.idNumeroEmpleado);
    setPlazasEmpleado(plazas);
  };

  const getPlazas = async (empleadoId) => {
    const plazas = await EmpleadoService.getPlazasByEmpleadoId(empleadoId);
    console.log(plazas);
    return plazas.plazas_actuales;
  };

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleBack = () => {
    setShowDetalles(false);
    setEmpleadoSeleccionado(null);
    setPlazasEmpleado([]);
  };

  const handleIniciarTramite = async () => {
    const tramite = await TramiteService.createTramite({
      tipoTramiteId: tipoTramite,
      numeroEmpleadoId: empleadoSeleccionado.idNumeroEmpleado,
    });
    console.log(tramite);
    navigate("/gestion-plazas/tramites/wizard", {
      state: {
        empleado: empleadoSeleccionado,
        tramite: tramite,
      },
    });

    handleClose();
  };

  useEffect(() => {
    if (show) fetchData();
  }, [page, rowsPerPage, show]);

  useEffect(() => {
    if (!show) {
      setPage(0);
      setRowsPerPage(10);
    }
  }, [show]);

  useEffect(() => {
  const fetchCatalogos = async () => {
    const tt = await CatalogosService.getTipoTramite();
    const ttFiltered = tt.filter(t => t.id !== 1);
    const ttFormatted = ttFiltered.map(t => ({ value: t.id, label: t.nombre }));
    setTiposTramite(ttFormatted);
  };
  fetchCatalogos();
}, []);


  return (
    <>
      {/* Modal 1: Lista de empleados */}
      <Modal
        show={show && !showDetalles}
        onHide={handleClose}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton className="px-4">
          <h4 className="m-0">Empleados</h4>
        </Modal.Header>
        <Modal.Body className="p-4">
          {empleados && (
            <TableContainer
              id="EmpleadosModal"
              title="Empleados"
              tableHeads={["ID", "RFC", "Nombre"]}
              opcionesFiltro={opcionesFiltro}
              actionsTh={false}
              paginationConfig={{
                type: "lg",
                total: empleados.totalElements,
                page: page,
                rowsPerPage: rowsPerPage,
                handleChangePage: handleChangePage,
                handleChangeRowsPerPage: handleChangeRowsPerPage,
              }}
            >
              {empleados.content.map((emp) => (
                <tr
                  key={emp.idNumeroEmpleado}
                  style={{ cursor: "pointer" }}
                  onClick={() => handleRowClick(emp)}
                >
                  <td>{emp.idNumeroEmpleado}</td>
                  <td>{emp.persona?.rfc || ""}</td>
                  <td>{`${emp.persona?.nombre || ""} ${
                    emp.persona?.primerApellido || ""
                  } ${emp.persona?.segundoApellido || ""}`}</td>
                </tr>
              ))}
            </TableContainer>
          )}
        </Modal.Body>
      </Modal>

      {/* Modal 2: Detalles e iniciar trámite */}
      <Modal
        show={showDetalles}
        onHide={() => handleBack()}
        dialogClassName="modal-xl-custom"
        centered
      >
        <Modal.Header closeButton>
          <Modal.Title>Detalles del Empleado</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {empleadoSeleccionado ? (
            <>
              <Row>
                <Col>
                  <h5>Informacion General</h5>
                  <hr />
                  <p>
                    <strong>ID:</strong> {empleadoSeleccionado.idNumeroEmpleado}
                  </p>
                  <p>
                    <strong>RFC:</strong>{" "}
                    {empleadoSeleccionado.persona?.rfc || ""}
                  </p>
                  <p>
                    <strong>Nombre:</strong>{" "}
                    {`${empleadoSeleccionado.persona?.nombre || ""} ${
                      empleadoSeleccionado.persona?.primerApellido || ""
                    } ${empleadoSeleccionado.persona?.segundoApellido || ""}`}
                  </p>
                </Col>
                <Col>
                  <h5>{plazasEmpleado.length > 1 ? "Plazas" : "Plaza"}</h5>
                  <hr />
                  {plazasEmpleado.length > 0 ? (
                    plazasEmpleado.map((plaza, index) => (
                      <div key={index}>
                        <p>
                          <strong>CCT:</strong> {plaza.claveCct}
                        </p>
                        <p>
                          <strong>N. Plaza:</strong> {plaza.conPlaza}
                        </p>
                        <p>
                          <strong>Categoria:</strong> {plaza.categoriaPuesto}
                        </p>
                      </div>
                    ))
                  ) : (
                    <p>
                      <strong>No hay plazas asignadas a este empleado.</strong>
                    </p>
                  )}
                </Col>
              </Row>
              <hr />

              <Form>
                <Row className="mb-3">
                  <Col>
                    <FormField
                      name="tipoTramite"
                      label="Tipo de Trámite"
                      placeholder="Seleccione un tipo de trámite"
                      type="select"
                      value={tipoTramite}
                      options={tiposTramite}
                      onChange={(e) => setTipoTramite(e.target.value)}
                    />
                  </Col>
                  {/* <Col>
                    <Form.Group>
                      <Form.Label>Opción 2</Form.Label>
                      <Form.Select
                        value={select2}
                        onChange={(e) => setSelect2(e.target.value)}
                      >
                        <option value="">Seleccione...</option>
                        <option value="opcionX">Opción X</option>
                        <option value="opcionY">Opción Y</option>
                      </Form.Select>
                    </Form.Group>
                  </Col> */}
                </Row>
              </Form>
            </>
          ) : (
            <p>No hay datos del empleado.</p>
          )}
        </Modal.Body>
        <Modal.Footer className="d-flex justify-content-between">
          <Button variant="secondary" onClick={handleBack}>
            Atrás
          </Button>
          <Button
            variant="primary"
            onClick={handleIniciarTramite}
            disabled={!tipoTramite || !select2}
          >
            Iniciar trámite
          </Button>
        </Modal.Footer>
      </Modal>
    </>
  );
};

export default ModalNuevoTramite;
