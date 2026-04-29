import React, { useEffect, useState } from "react";
import { Button, Form, Alert, Spinner, Badge } from "react-bootstrap";
import Card from "../../utilities/card/Card";
import { relojChecadorService } from "../../../services/control-asistencia/relojChecador.service";
import { AsistenciaService } from "@services/asistencia.service";
import TableContainer from "@common/TableContainer";
import Swal from "sweetalert2";
import { formatFecha } from "@utils/main";
import { loadHook as loadState } from "@utils/lattice-design";

const tableHeads = [
  "ID",
  "Usuario",
  "Fecha",
  "Hora",
  "Registros Procesados",
  "Estado",
];

const getTipoAsistenciaInfo = (idTipoAsistencia, tipoAsistencias) => {
  if (!Array.isArray(tipoAsistencias)) {
    return "Cargando...";
  }
  const tipo = tipoAsistencias.find(
    (tipoAsistencia) => Number(tipoAsistencia.id) === Number(idTipoAsistencia)
  );
  return tipo ? tipo.nombre : "No especificado";
};

const asistenciasTableHeads = [
  "Núm. Empleado",
  "RFC",
  "Nombre del Empleado",
  "Tipo de Asistencia",
  "Tipo de Registro",
  "Fecha de Incidencia",
  "Motivo",
  "Descripción",
];

const getIdUsuarioLogeado = () => {
  try {
    const usuarioData = localStorage.getItem("SIAPSEZ-usuario");
    if (usuarioData) {
      const usuario = JSON.parse(usuarioData);
      return usuario.id;
    }
    return null;
  } catch (error) {
    console.error(
      "Error al obtener el ID del usuario desde localStorage:",
      error
    );
    return null;
  }
};

const LogsSincronizacion = () => {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [logsPage, setLogsPage] = useState(0);
  const [logsRowsPerPage, setLogsRowsPerPage] = useState(10);
  const [logsTotal, setLogsTotal] = useState(0);
  const [filtrosLogs, setFiltrosLogs] = useState({
    fechaInicio: "",
    fechaFin: "",
  });
  // Estados para la tabla de Asistencias
  const [asistencias, setAsistencias] = useState([]);
  const [loadingAsistencias, setLoadingAsistencias] = useState(false);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(0);
  const [haSincronizado, setHaSincronizado] = useState(false);
  const [filtros, setFiltros] = useState({
    rfc: "",
    tipoRegistro: "",
    tipoAsistenciaId: "",
    nombreEmpleado: "",
    desde: "",
    hasta: "",
  });

  // Estados generales
  const [tipoAsistencias, setTipoAsistencias] = useState([]);
  const [fechaInicio, setFechaInicio] = useState("");
  const [fechaFin, setFechaFin] = useState("");
  const [error, setError] = useState(null);
  const [sincronizando, setSincronizando] = useState(false);
  const [usuario] = loadState("useUsuario");
  // const idUsuarioLogeado = getIdUsuarioLogeado();
  const idUsuarioLogeado = usuario?.id;

  useEffect(() => {
    cargarLogs();
  }, [logsPage, logsRowsPerPage, filtrosLogs]);

  useEffect(() => {
    cargarTipoAsistencias();
  }, []);

  useEffect(() => {
    cargarAsistencias();
  }, [page, rowsPerPage, filtros, haSincronizado]);

  const handleFiltrar = () => {
    if (!fechaInicio || !fechaFin) {
      Swal.fire({
        icon: "warning",
        title: "Fechas no seleccionadas",
        text: "Por favor, selecciona una fecha de inicio y una fecha de fin.",
      });
      return;
    }

    setPage(0);
    setFiltros({ ...filtros, desde: fechaInicio, hasta: fechaFin });

    setHaSincronizado(true);

    setLogsPage(0);
    setFiltrosLogs({ fechaInicio: fechaInicio, fechaFin: fechaFin });
  };

  const cargarLogs = async () => {
    setLoading(true);
    try {
      const data = await relojChecadorService.getRelojChecadorSincronizar(
        logsPage,
        logsRowsPerPage,
        filtrosLogs.fechaInicio,
        filtrosLogs.fechaFin
      );
      setLogs(data?.content || []);
      setLogsTotal(data?.totalElements || 0);
    } catch (err) {
      setError("Error al cargar los logs");
      setLogs([]);
    } finally {
      setLoading(false);
    }
  };

  const cargarAsistencias = async () => {
    setLoadingAsistencias(true);
    try {
      const response = await AsistenciaService.getAsistencias(
        page,
        rowsPerPage,
        filtros
      );
      console.log(response)
      setAsistencias(response?.content || []);
      setTotal(response?.totalElements || 0);
    } catch (err) {
      console.error("Error al cargar asistencias:", err);
      if (!sincronizando) {
        Swal.fire({
          icon: "error",
          title: "Error al Cargar Asistencias",
          text: "No se pudieron obtener los registros. Revisa la consola para más detalles.",
        });
      }
      setAsistencias([]);
    } finally {
      setLoadingAsistencias(false);
    }
  };

  // Para la tabla de Asistencias
  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(parseInt(event.target.value, 10));
    setPage(0);
  };

  const handleChangePage = (_, newPage) => {
    setPage(newPage);
  };
  // Para la tabla de Logs
  const handleLogsChangeRowsPerPage = (event) => {
    setLogsRowsPerPage(parseInt(event.target.value, 10));
    setLogsPage(0);
  };
  const handleLogsChangePage = (_, newPage) => {
    setLogsPage(newPage);
  };

  const handleSincronizar = async () => {
    if (!fechaInicio || !fechaFin) {
      Swal.fire({
        icon: "warning",
        title: "Fechas no seleccionadas",
        text: "Por favor, selecciona una fecha de inicio y una fecha de fin.",
      });
      return;
    }

    setSincronizando(true);

    Swal.fire({
      title: "Sincronizando...",
      text: "Por favor, espere mientras se procesan los registros.",
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      },
    });

    try {
      const payload = {
        attendanceReportRequest: {
          queryInfo: {
            beginTime: `${fechaInicio}T00:00:00 06:00`,
            endTime: `${fechaFin}T23:59:59 06:00`,
            sortInfo: {
              sortField: 1,
              sortType: 1,
            },
          },
        },
      };
      const res = await relojChecadorService.sincronizarRelojChecador(
        payload,
        idUsuarioLogeado
      );
      Swal.fire({
        icon: "success",
        title: "¡Sincronización Completada!",
        html:
          `<b>Empleados Procesados:</b> ${res?.empleadosProcesados ?? 0}<br>` +
          `<b>Entradas:</b> ${res?.entradasInsertadas ?? 0}<br>` +
          `<b>Salidas:</b> ${res?.salidasInsertadas ?? 0}<br>` +
          `<b>Faltas:</b> ${res?.faltasInsertadas ?? 0}`,
      });

      setPage(0);
      setFiltros({ ...filtros, desde: fechaInicio, hasta: fechaFin });
      setHaSincronizado(true); 
    
      setLogsPage(0);
      setFiltrosLogs({ fechaInicio: "", fechaFin: "" });
    } catch (err) {
      const errorMsg =
        err.response?.data?.message ||
        err.response?.data?.error ||
        "Ocurrió un error inesperado durante la sincronización.";
      ("Ocurrió un error inesperado durante la sincronización.");
      Swal.fire({
        icon: "error",
        title: "Error de Sincronización",
        text: errorMsg,
      });
    } finally {
      setSincronizando(false);
      setLoadingAsistencias(false);
    }
  };

  const handleRefreshAsistencias = () => {
    Swal.fire({
      title: "Actualizando Asistencias...",
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
        cargarAsistencias().then(() => {
          Swal.close();
        });
      },
    });
  };

  function NombreCompleto(empleado) {
    if (!empleado?.persona) {
      return "Empleado no especificado";
    }
    const { nombre, primerApellido, segundoApellido } = empleado.persona;
    return `${nombre || ""} ${primerApellido || ""} ${
      segundoApellido || ""
    }`.trim();
  }

  const cargarTipoAsistencias = async () => {
    try {
      const data = await AsistenciaService.getCatalogoTipoAsistencias();
      setTipoAsistencias(Array.isArray(data) ? data : []);
    } catch (error) {
      console.error("Error al cargar los tipos de asistencia:", error);
      setTipoAsistencias([]);
    }
  };

  return (
    <Card title="Logs de Sincronización">
      {error && <Alert variant="danger">{error}</Alert>}

      <div className="row g-3 align-items-end mb-4">
        <div className="col-md-auto">
          <Form.Label>Fecha Inicio</Form.Label>
          <Form.Control
            type="date"
            value={fechaInicio}
            onChange={(e) => setFechaInicio(e.target.value)}
          />
        </div>
        <div className="col-md-auto">
          <Form.Label>Fecha Fin</Form.Label>
          <Form.Control
            type="date"
            value={fechaFin}
            onChange={(e) => setFechaFin(e.target.value)}
          />
        </div>
        <div className="col-md-auto">
          <Button
            variant="primary"
            onClick={handleFiltrar}
            disabled={loadingAsistencias}
          >
            Filtrar
          </Button>
        </div>
        <div className="col-md-auto">
          <Button
            variant="primary"
            onClick={handleSincronizar}
            disabled={sincronizando}
            style={{ minWidth: "120px" }}
          >
            {sincronizando ? (
              <Spinner as="span" animation="border" size="sm" />
            ) : (
              "Sincronizar"
            )}
          </Button>
        </div>
        {/* <div className="col-md d-flex justify-content-end gap-2">
          <Button
            variant="secondary"
            onClick={handleRefreshAsistencias}
            disabled={sincronizando || loadingAsistencias}
          >
            Refrescar Asistencias
          </Button>
        </div>  */}
      </div>

      <TableContainer
        id="tabla-logs-sincronizacion"
        title="Logs de Sincronización"
        tableHeads={tableHeads}
        paginationConfig={{
          type: "lg",
          total: logsTotal,
          page: logsPage,
          rowsPerPage: logsRowsPerPage,
          handleChangePage: handleLogsChangePage,
          handleChangeRowsPerPage: handleLogsChangeRowsPerPage,
        }}
      >
        {!loading && logs.length === 0 && (
          <tr>
            <td colSpan={tableHeads.length} className="text-center">
              No hay logs para mostrar.
            </td>
          </tr>
        )}
        {loading && (
          <tr>
            <td colSpan={tableHeads.length} className="text-center">
              <Spinner animation="border" variant="primary" />
            </td>
          </tr>
        )}
        {!loading &&
          logs.map((log) => {
            const fecha = new Date(log.fechaSincronizacion);
            return (
              <tr key={log.id}>
                <td>{log.id}</td>
                <td>{log.idUsuario}</td>
                <td>{fecha.toLocaleDateString()}</td>
                <td>{fecha.toLocaleTimeString()}</td>
                <td>{log.numeroEmpleadosProcesados || "N/A"}</td>
                <td>
                  <Badge bg={log.estatus === "EXITOSA" ? "success" : "danger"}>
                    {log.estatus}
                  </Badge>
                </td>
              </tr>
            );
          })}
      </TableContainer>

      <hr className="my-5" />
      <TableContainer
        id="tabla-registros-asistencia"
        title="Ultimos Registros de Asistencia"
        tableHeads={asistenciasTableHeads}
        paginationConfig={{
          type: "lg",
          total: total,
          page: page,
          rowsPerPage: rowsPerPage,
          handleChangePage: handleChangePage,
          handleChangeRowsPerPage: handleChangeRowsPerPage,
        }}
      >
        {loadingAsistencias && (
          <tr>
            <td colSpan={asistenciasTableHeads.length} className="text-center">
              <Spinner animation="border" variant="primary" />
            </td>
          </tr>
        )}
        {!loadingAsistencias && asistencias.length === 0 && (
          <tr>
            <td colSpan={asistenciasTableHeads.length} className="text-center">
              No hay registros de asistencia para mostrar.
            </td>
          </tr>
        )}
        {!loadingAsistencias &&
          asistencias.map((item) => (
            <tr key={item.id}>
              <td>{item.empleado?.numeroEmpleado ?? "N/A"}</td>
              <td>{item.empleado?.persona?.rfc ?? "N/A"}</td>
              <td>
                <p style={{ width: "15rem" }}>
                  {NombreCompleto(item.empleado)}
                </p>
              </td>
              <td>
                <Badge>
                  {getTipoAsistenciaInfo(
                    item.tipoAsistenciaId,
                    tipoAsistencias
                  )}
                </Badge>
              </td>
              <td>
                <p
                  style={{ width: "10rem" }}
                  className={`${item.tipoRegistro ? "" : "text-muted fs-8"}`}
                >
                  {item.tipoRegistro ?? "(No especificado)"}
                </p>
              </td>
              <td>
                <p style={{ width: "15rem" }}>
                  {item.fechaInicio ? formatFecha(item.fechaInicio) : "N/A"}
                </p>
              </td>
              <td>
                <p
                  style={{ width: "10rem" }}
                  className={`${item.motivo ? "" : "text-muted fs-8"}`}
                >
                  {item.motivo ?? "(No especificado)"}
                </p>
              </td>
              <td>
                <p
                  style={{ width: "15rem" }}
                  className={`${item.descripcion ? "" : "text-muted fs-8"}`}
                >
                  {item.descripcion ?? "(No especificado)"}
                </p>
              </td>
            </tr>
          ))}
      </TableContainer>
    </Card>
  );
};

export default LogsSincronizacion;
