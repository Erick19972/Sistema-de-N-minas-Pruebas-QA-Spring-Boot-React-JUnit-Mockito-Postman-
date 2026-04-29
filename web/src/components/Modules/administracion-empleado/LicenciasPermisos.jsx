import React, { useState, useEffect } from "react";
import { Form, Button, Badge } from "react-bootstrap";
import { FaFilePdf, FaFileExcel } from "react-icons/fa";
import Card from "../../utilities/card/Card";
import { permisosService } from "./services/permisosService";
import { useSelector } from "react-redux";

const LicenciasPermisos = () => {
  const [permisos, setPermisos] = useState([]);
  const [tipoFiltro, setTipoFiltro] = useState("todos");
  const [fechaInicio, setFechaInicio] = useState("");
  const [fechaFin, setFechaFin] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const tramitesJustificables = [
    { value: 1, label: "Pase de entrada" },
    { value: 2, label: "Pase de salida" },
    { value: 3, label: "Permiso por evento" },
    { value: 4, label: "Comisión por servicio" },
    { value: 5, label: "Consulta médica" },
    { value: 6, label: "Cuidados maternales" },
    { value: 7, label: "Lactancia" },
    { value: 8, label: "Licencia médica" },
    { value: 9, label: "Incapacidad por gravidez" },
    { value: 10, label: "Incapacidad médica" },
    { value: 11, label: "Licencia sin goce de sueldo" },
    { value: 12, label: "Permiso económico" },
    { value: 13, label: "Permiso matrimonial" },
    { value: 14, label: "Permiso por defunción" },
    { value: 15, label: "Beca comisión" },
    { value: 16, label: "Día inhábil" },
    { value: 17, label: "Toma de edificio" },
    { value: 18, label: "Contingencia ambiental" },
    { value: 19, label: "Evento institucional" },
    { value: 20, label: "Vacaciones" },
    { value: 21, label: "Receso escolar" },
    { value: 22, label: "Falla del sistema de registro de asistencia" },
    { value: 23, label: "Cuidados familiares" },
    { value: 24, label: "Cuidados paternales" },
    { value: 25, label: "Asistir a honores a la bandera" },
    { value: 26, label: "En proceso de cambio de adscripción" },
    { value: 27, label: "Falla en la lectura de huella digital" },
    { value: 28, label: "Reunión o comisión sindical" },
    { value: 29, label: "Permiso por el día del servidor público" },
    { value: 30, label: "Falla de luz" },
    { value: 31, label: "Para crianza de hijos menores de 2 años" },
    { value: 32, label: "Licencia pre-pensionaria" },
  ];

  // const empleadoId = useSelector(state => state.user.empleadoId);

  useEffect(() => {
    cargarPermisos();
  }, []);

  const cargarPermisos = async () => {
    try {
      setLoading(true);
      setError(null);
      const data = await permisosService.obtenerPermisos();
      setPermisos(data);
    } catch (err) {
      setError("Error al cargar los permisos");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const aplicarFiltros = async () => {
    try {
      setLoading(true);
      setError(null);
      const filtros = {
        tipo: tipoFiltro !== "todos" ? tipoFiltro : null,
        fechaInicio,
        fechaFin,
      };
      const data = await permisosService.filtrarPermisos(filtros);
      setPermisos(data);
    } catch (err) {
      setError("Error al filtrar los permisos");
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const exportarPDF = async () => {
    try {
      await permisosService.exportarPDF(permisos);
    } catch (err) {
      setError("Error al exportar PDF");
      console.error(err);
    }
  };

  const exportarExcel = async () => {
    try {
      await permisosService.exportarExcel(permisos);
    } catch (err) {
      setError("Error al exportar Excel");
      console.error(err);
    }
  };

  return (
    <Card title="Licencias y Permisos">
      <div className="mb-4">
        <div className="row g-3 mb-4">
          <div className="col-md-3">
            <Form.Select
              value={tipoFiltro}
              onChange={(e) => setTipoFiltro(e.target.value)}
            >
              <option value="todos">Todos los tipos</option>
              {/* <option value="ECONOMICO">Económico</option>
              <option value="TEMPORAL">Temporal</option>
              <option value="BAJA">Baja definitiva</option> */}
              {tramitesJustificables.map((d) => (
                <option value={d.value}>{d.label}</option>
              ))}
            </Form.Select>
          </div>
          <div className="col-md-3">
            <Form.Control
              type="date"
              value={fechaInicio}
              onChange={(e) => setFechaInicio(e.target.value)}
            />
          </div>
          <div className="col-md-3">
            <Form.Control
              type="date"
              value={fechaFin}
              onChange={(e) => setFechaFin(e.target.value)}
            />
          </div>
          <div className="col-md-3 d-flex gap-2">
            <Button
              variant="outline-primary"
              onClick={aplicarFiltros}
              disabled={loading}
            >
              Filtrar
            </Button>
            {/* <Button 
                            variant="outline-success" 
                            onClick={exportarExcel}
                            disabled={loading}
                        >
                            <FaFileExcel className="me-2" />
                            Excel
                        </Button> */}
            <Button
              variant="outline-danger"
              onClick={exportarPDF}
              disabled={loading}
            >
              <FaFilePdf className="me-2" />
              PDF
            </Button>
          </div>
        </div>

        {error && (
          <div className="alert alert-danger" role="alert">
            {error}
          </div>
        )}

        <div className="table-responsive">
          <table className="table table-hover">
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Fecha Solicitud</th>
                <th>Período</th>
                <th>Estado</th>
                <th>Motivo</th>
                <th>Observaciones</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="6" className="text-center">
                    <div className="spinner-border text-primary" role="status">
                      <span className="visually-hidden">Cargando...</span>
                    </div>
                  </td>
                </tr>
              ) : permisos.length === 0 ? (
                <tr>
                  <td colSpan="6" className="text-center">
                    No se encontraron permisos
                  </td>
                </tr>
              ) : (
                permisos.map((permiso) => (
                  <tr key={permiso.id}>
                    <td>{permiso.tipoPermiso}</td>
                    <td>
                      {new Date(permiso.fechaSolicitud).toLocaleDateString()}
                    </td>
                    <td>
                      {new Date(permiso.fechaInicio).toLocaleDateString()} -
                      {new Date(permiso.fechaFin).toLocaleDateString()}
                    </td>
                    <td>
                      <Badge
                        bg={
                          permiso.status === "APROBADO"
                            ? "success"
                            : permiso.status === "PENDIENTE"
                            ? "warning"
                            : "danger"
                        }
                      >
                        {permiso.status}
                      </Badge>
                    </td>
                    <td>{permiso.motivo}</td>
                    <td>{permiso.observaciones}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </Card>
  );
};

export default LicenciasPermisos;
