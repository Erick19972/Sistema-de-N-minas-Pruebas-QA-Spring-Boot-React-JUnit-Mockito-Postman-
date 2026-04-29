import TableContainer from "@common/TableContainer";
import EmpleadoService from "@services/empleado.service";
import React, { useEffect, useState } from "react";
import { Button, Form, Row, Col } from "react-bootstrap";
import { loadHook as loadState } from "@utils/lattice-design";
import { useNavigate } from "react-router-dom";
import FormField from "@common/FormField";
import CatalogosService from "@services/catalogos.service";
import TramiteService from "@services/tramite.service";
import Swal from "sweetalert2";

const NuevoTramite = () => {
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(100);
  const [showDetalles, setShowDetalles] = useState(false);
  const [empleados, setEmpleados] = useState([]);
  const [tiposTramite, setTiposTramite] = useState([]);
  const opcionesFiltro = [
    { value: "nombre", title: "Nombre" },
    { value: "rfc", title: "RFC" },
  ];
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [empleadoSeleccionado, setEmpleadoSeleccionado] = useState(null);
  const [plazasEmpleado, setPlazasEmpleado] = useState([]);
  const [tipoTramite, setTipoTramite] = useState("");
  const [conOrden, setConOrden] = useState(false);
  const [conVacante, setConVacante] = useState(false);
  const navigate = useNavigate();

  const onSearch = async (filtro, query) => {
    setIsLoading(true);
    const rfcParam = filtro === "rfc" ? query : null;
    const nombreParam = filtro === "nombre" ? query : null;
    try {
      const empleadosData = await EmpleadoService.getEmpleadosPaginados(
        page,
        rowsPerPage,
        rfcParam,
        nombreParam
      );
      if (empleadosData) {
        setEmpleados(empleadosData.content);
        setTotal(empleadosData.totalElements);
      }
    } catch (error) {
      console.error("Error al buscar empleados:", error);
      setEmpleados([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  };

  const fetchData = async () => {
    setIsLoading(true);
    try {
      const empleadosData = await EmpleadoService.getEmpleadosPaginados(
        page,
        rowsPerPage
      );
          console.log("EMPLEADOS DATA---->",empleadosData)
      if (empleadosData) {
        setEmpleados(empleadosData.content);
        setTotal(empleadosData.totalElements);
      }
    } catch (error) {
      console.error("Error al obtener la lista de empleados:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleRowClick = async (empleado) => {
    setEmpleadoSeleccionado(empleado);
    setShowDetalles(true);
    const plazas = await getPlazas(empleado.idNumeroEmpleado);
    setPlazasEmpleado(plazas);
  };

  const getPlazas = async (empleadoId) => {
    const plazas = await EmpleadoService.getPlazasByEmpleadoId(empleadoId);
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
    setTipoTramite("");
    setConOrden(false);
    setConVacante(false);
  };

  const handleIniciarTramite = async () => {
    const nombreCompleto = `${empleadoSeleccionado.persona?.nombre || ""} ${
      empleadoSeleccionado.persona?.primerApellido || ""
    } ${empleadoSeleccionado.persona?.segundoApellido || ""}`;

    const tramiteSeleccionado = tiposTramite.find(t => t.value == tipoTramite);
    const nombreTramite = tramiteSeleccionado ? tramiteSeleccionado.label : 'No especificado';

    Swal.fire({
      title: "¿Estás seguro?",
      html: `
        <div style="text-align: left; padding-left: 1rem;">
          <p>Se creará un trámite con los siguientes datos:</p>
          <ul style="list-style-type: none; padding: 0;">
            <li><strong>- Empleado:</strong> ${nombreCompleto}</li>
            <li><strong>- Concepto:</strong> ${nombreTramite}</li>
            <li><strong>- Con Orden:</strong> ${conOrden ? "Sí" : "No"}</li>
            <li><strong>- Con Vacante:</strong> ${conVacante ? "Sí" : "No"}</li>
          </ul>
        </div>
      `,
      icon: "question",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, iniciar trámite",
      cancelButtonText: "Cancelar",
    }).then(async (result) => {
      if (result.isConfirmed) {
        const tramite = await TramiteService.createTramite({
          tipoTramiteId: tipoTramite,
          numeroEmpleadoId: empleadoSeleccionado.idNumeroEmpleado,
          conOrden: conOrden,
          conVacante: conVacante,
        });
        
        navigate("/gestion-plazas/tramites/wizard", {
          state: {
            empleado: empleadoSeleccionado,
            tramite: {...tramite, conOrden, conVacante },
          },
        });
      }
    });
  };

  useEffect(() => {
    if (!showDetalles) fetchData();
  }, [page, rowsPerPage, showDetalles]);

  useEffect(() => {
    const fetchCatalogos = async () => {
      const tt = await CatalogosService.getTipoTramite();
      const ttFiltered = tt.filter((t) => t.id !== 1);
      const ttFormatted = ttFiltered.map((t) => ({
        value: t.id,
        label: t.nombre,
      }));
      setTiposTramite(ttFormatted);
    };
    fetchCatalogos();
  }, []);

  return (
    <>
      <div className="p-4">
        {!showDetalles ? (
          <div>
            {empleados && (
              <TableContainer
                id="EmpleadosModal"
                title="Empleados"
                tableHeads={["Número Empleado", "RFC", "Nombre"]}
                opcionesFiltro={opcionesFiltro}
                onSearch={onSearch}
                actionsTh={false}
                paginationConfig={{
                  type: "lg",
                  total: total,
                  page: page,
                  rowsPerPage: rowsPerPage,
                  handleChangePage: handleChangePage,
                  handleChangeRowsPerPage: handleChangeRowsPerPage,
                }}
              >
                {empleados.map((emp) => (
                  <tr
                    key={emp.idNumeroEmpleado}
                    style={{ cursor: "pointer" }}
                    onClick={() => handleRowClick(emp)}
                  >
                    <td>{emp?.numeroEmpleado || "—"}</td>
                    <td>{emp.persona?.rfc || ""}</td>
                    <td>{`${emp.persona?.nombre || ""} ${
                      emp.persona?.primerApellido || ""
                    } ${emp.persona?.segundoApellido || ""}`}</td>
                  </tr>
                ))}
              </TableContainer>
            )}
          </div>
        ) : (
          <div>
            <h4 className="m-0">Detalles del Empleado</h4>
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
                  </Row>
                  <Row>
                    <Col>
                      <FormField
                        name="conOrden"
                        label="Con Orden"
                        type="checkbox"
                        value={conOrden}
                        onChange={(e) => setConOrden(e.target.value)}
                      />
                    </Col>
                    <Col>
                      <FormField
                        name="conVacante"
                        label="Con Vacante"
                        type="checkbox"
                        value={conVacante}
                        onChange={(e) => setConVacante(e.target.value)}
                      />
                    </Col>
                  </Row>
                </Form>
              </>
            ) : (
              <p>No hay datos del empleado.</p>
            )}
            <div className="d-flex justify-content-between mt-4">
              <Button variant="secondary" onClick={handleBack} disabled={!showDetalles}>
                Atrás
              </Button>
              <Button
                variant="primary"
                onClick={handleIniciarTramite}
                disabled={!tipoTramite || !showDetalles}
              >
                Iniciar trámite
              </Button>
            </div>
          </div>
        )}
      </div>
    </>
  );
};

export default NuevoTramite;