import { createTheme, ThemeProvider } from "@mui/material";
import { esES } from "@mui/material/locale";
import React, { useState, useCallback, useEffect, useRef } from "react";
import {
  Form,
  Button,
  Table,
  Row,
  Col,
  InputGroup,
  Spinner,
  Alert,
  Tooltip,
  OverlayTrigger,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";
import { ChequeService } from "@services/nominas/cheques.service";
import { FaBan } from "react-icons/fa6";
import { FaExchangeAlt } from "react-icons/fa";
import { useLocation } from "react-router-dom";

const MUItheme = createTheme(esES);

export default function BuscarCheques() {
  const location = useLocation();
  const folioCheque = location.state?.folioCheque;
  const [brandTheme] = loadState("useTheme");
  const [filtro, setFiltro] = useState("numeroCheque");
  const [buscar, setBuscar] = useState("");
  const [resultados, setResultados] = useState([]);
  const [cargando, setCargando] = useState(false);
  const [ultimoFiltro, setUltimoFiltro] = useState(null);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [seleccionado, setSeleccionado] = useState(null);
  const [nuevoCheque, setNuevoCheque] = useState("");
  const [tipoReposicion, setTipoReposicion] = useState("");
  const usuarioId = 1;

  // 2. Ref para controlar que la búsqueda inicial solo se ejecute una vez
  const busquedaInicialRealizada = useRef(false);

  const handleBuscar = useCallback(
    async (lastParams = null) => {
      const paramsToUse = lastParams || { [filtro]: buscar };

      if (!paramsToUse[Object.keys(paramsToUse)[0]]) {
        Swal.fire(
          "Atención",
          "El campo de búsqueda no puede estar vacío.",
          "info"
        );
        return;
      }

      setCargando(true);
      setResultados([]);
      setSeleccionado(null);
      setBusquedaRealizada(true);
      setUltimoFiltro(paramsToUse);

      try {
        const response = await ChequeService.getCheques(paramsToUse);
        setResultados(response.data);
      } catch (error) {
        const msg =
          error.response?.data?.message || "No se pudo realizar la búsqueda.";
        Swal.fire("Error", msg, "error");
        console.error(error);
      } finally {
        setCargando(false);
      }
    },
    [filtro, buscar]
  );

  const handleGuardarReasignacion = async () => {
    if (!tipoReposicion) {
      Swal.fire(
        "Campo requerido",
        "Debe seleccionar un tipo de reposición.",
        "warning"
      );
      return;
    }
    if (!nuevoCheque.trim()) {
      Swal.fire(
        "Campo requerido",
        "El nuevo número de cheque es obligatorio.",
        "warning"
      );
      return;
    }

    const data = {
      nuevoNumeroCheque: nuevoCheque,
      nuevoMonto: seleccionado.monto,
      nuevaFecha: new Date().toISOString().split("T")[0],
      usuarioId: usuarioId,
      jobEmpleadoId: seleccionado.empleado.id,
      tipoReposicion: tipoReposicion,
    };

    const result = await Swal.fire({
      title: "¿Confirmar Reasignación?",
      html: `Se cancelará el cheque <strong>${seleccionado.numeroCheque}</strong> y se creará el nuevo cheque <strong>${nuevoCheque}</strong>.`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, reasignar",
      cancelButtonText: "Cancelar",
    });

    if (result.isConfirmed) {
      setCargando(true);
      try {
        await ChequeService.reasignarCheque(seleccionado.id, data);
        Swal.fire(
          "¡Éxito!",
          "El cheque ha sido reasignado correctamente.",
          "success"
        );
        setNuevoCheque("");
        setTipoReposicion("");
        setSeleccionado(null);
        if (ultimoFiltro) {
          handleBuscar(ultimoFiltro);
        }
      } catch (error) {
        const msg =
          error.response?.data?.message ||
          "Ocurrió un error al reasignar el cheque.";
        Swal.fire("Error", msg, "error");
      } finally {
        setCargando(false);
      }
    }
  };

  const handleCancelarCheque = async (cheque) => {
    const result = await Swal.fire({
      title: "¿Estás seguro?",
      html: `Esta acción cancelará permanentemente el cheque <strong>${cheque.numeroCheque}</strong>. No se podrá revertir.`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#d33",
      cancelButtonColor: "#3085d6",
      confirmButtonText: "Sí, cancelar cheque",
      cancelButtonText: "No, volver",
    });

    if (result.isConfirmed) {
      setCargando(true);
      try {
        await ChequeService.cancelarCheque(cheque.id, { usuarioId });
        console.log("Llamada a API para cancelar cheque:", cheque.id);

        await Swal.fire(
          "¡Cancelado!",
          "El cheque ha sido cancelado correctamente.",
          "success"
        );

        if (ultimoFiltro) {
          handleBuscar(ultimoFiltro);
        }
      } catch (error) {
        const msg =
          error.response?.data?.message ||
          "Ocurrió un error al cancelar el cheque.";
        Swal.fire("Error", msg, "error");
      } finally {
        setCargando(false);
      }
    }
  };

  const formatCurrency = (value) => {
    return new Intl.NumberFormat("es-MX", {
      style: "currency",
      currency: "MXN",
    }).format(value);
  };

  const renderTablaContenido = () => {
    if (cargando) {
      return (
        <div className="text-center p-5">
          <Spinner animation="border" variant={brandTheme} />
          <p className="mt-2">Cargando...</p>
        </div>
      );
    }
    if (resultados.length > 0) {
      return (
        <Table responsive hover striped className="mt-3">
          <thead>
            <tr className="text-center">
              <th className={`bg-${brandTheme} text-white`}>
                RFC
              </th>
              <th className={`bg-${brandTheme} text-white`}>
                Nombre del Empleado
              </th>
              <th className={`bg-${brandTheme} text-white`}>
                Número del Cheque
              </th>
              <th className={`bg-${brandTheme} text-white`}>
                Quincena de Pago
              </th>
              <th className={`bg-${brandTheme} text-white`}>
                Descripción Nómina
              </th>
              <th className={`bg-${brandTheme} text-white`}>Importe</th>
              <th className={`bg-${brandTheme} text-white`}>Estatus</th>
              <th className={`bg-${brandTheme} text-white`}>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {resultados.map((c) => (
              <tr className="text-center align-middle" key={c.id}>
                <td>{c.empleado?.rfc || "N/A"}</td>
                <td>{c.empleado?.nombreCompleto || "N/A"}</td>
                <td>{c.numeroCheque}</td>
                <td>{c.jobStatus?.numeroQuincena || "N/A"}</td>
                <td>{c.jobStatus?.descripcion || "N/A"}</td>
                <td>{formatCurrency(c.monto)}</td>
                <td>
                  <span
                    className={`badge bg-${
                      c.status === "ASIGNADO"
                        ? "success"
                        : c.status === "CANCELADO"
                        ? "danger"
                        : "warning"
                    }`}
                  >
                    {c.status}
                  </span>
                </td>
                <td>
                  <div className="d-flex align-items-center justify-content-center">
                    <OverlayTrigger
                      placement="top"
                      overlay={
                        <Tooltip id="tooltip-reasignar">Reasignar</Tooltip>
                      }
                    >
                      <Button
                        size="sm"
                        className="me-2"
                        onClick={() => setSeleccionado(c)}
                        disabled={c.status !== "ASIGNADO"}
                      >
                        <FaExchangeAlt />
                      </Button>
                    </OverlayTrigger>

                    <OverlayTrigger
                      placement="top"
                      overlay={
                        <Tooltip id="tooltip-cancelar">Cancelar</Tooltip>
                      }
                    >
                      <Button
                        size="sm"
                        onClick={() => handleCancelarCheque(c)}
                        disabled={c.status !== "ASIGNADO"}
                      >
                        <FaBan />
                      </Button>
                    </OverlayTrigger>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </Table>
      );
    }
    if (busquedaRealizada && resultados.length === 0) {
      return (
        <Alert variant="info" className="mt-4 text-center">
          No se encontraron cheques que coincidan con el criterio de búsqueda.
        </Alert>
      );
    }
    return (
      <Alert variant="light" className="mt-4 text-center">
        Realice una búsqueda para ver los resultados.
      </Alert>
    );
  };

  useEffect(() => {
    if (folioCheque && !busquedaInicialRealizada.current) {
      const params = { numeroCheque: folioCheque };

      setFiltro("numeroCheque");
      setBuscar(folioCheque);

      handleBuscar(params);

      busquedaInicialRealizada.current = true;
    }
  }, [folioCheque, handleBuscar]);

  return (
    <ThemeProvider theme={MUItheme}>
      <div className="container-fluid py-4">
        <Card title="Reasignación y Cancelación de Cheques">
          <Row className="align-items-end mb-3">
            <Col md={6} lg={5}>
              <Form.Label htmlFor="filtro-busqueda">Buscar por</Form.Label>
              <InputGroup id="filtro-busqueda">
                <Form.Select
                  value={filtro}
                  onChange={(e) => setFiltro(e.target.value)}
                  style={{ flex: "0 0 180px" }}
                >
                  <option value="numeroCheque">Número de Cheque</option>
                  <option value="rfc">RFC del Empleado</option>
                  <option value="numeroQuincena">Número de Quincena</option>
                </Form.Select>
                <Form.Control
                  value={buscar}
                  onChange={(e) => setBuscar(e.target.value.toUpperCase())}
                  placeholder="Ingrese el valor a buscar"
                  onKeyUp={(e) => e.key === "Enter" && handleBuscar()}
                />
              </InputGroup>
            </Col>
            <Col md="auto" className="mt-3 mt-md-0">
              <Button
                variant="dark"
                onClick={() => handleBuscar()}
                disabled={cargando}
                className="w-100"
              >
                {cargando && !seleccionado ? (
                  <>
                    <Spinner as="span" animation="border" size="sm" />{" "}
                    Buscando...
                  </>
                ) : (
                  "Buscar"
                )}
              </Button>
            </Col>
          </Row>

          {renderTablaContenido()}
        </Card>

        {seleccionado && (
          <Card
            title="Formulario de Reasignación de Cheque"
            className="mt-4 border-primary"
          >
            <Row className="mb-3 gy-3">
              <Col md={12}>
                <Form.Label>
                  <strong>Nombre del Empleado</strong>
                </Form.Label>
                <Form.Control
                  value={seleccionado.empleado.nombreCompleto}
                  disabled
                  readOnly
                />
              </Col>
              <Col md={4}>
                <Form.Label>
                  <strong>Número de Cheque Actual</strong>
                </Form.Label>
                <Form.Control
                  value={seleccionado.numeroCheque}
                  disabled
                  readOnly
                />
              </Col>
              <Col md={4}>
                <Form.Label>
                  <strong>Importe</strong>
                </Form.Label>
                <Form.Control
                  value={formatCurrency(seleccionado.monto)}
                  disabled
                  readOnly
                />
              </Col>
              <Col md={4}>
                <Form.Label>
                  <strong>Quincena de Pago</strong>
                </Form.Label>
                <Form.Control
                  value={seleccionado.jobStatus.numeroQuincena}
                  disabled
                  readOnly
                />
              </Col>
            </Row>

            <hr />

            <Row className="mb-3 align-items-end">
              <Col md={6}>
                <Form.Label htmlFor="tipo-reposicion">
                  <strong>TIPO DE REPOSICIÓN*</strong>
                </Form.Label>
                <Form.Select
                  id="tipo-reposicion"
                  value={tipoReposicion}
                  onChange={(e) => setTipoReposicion(e.target.value)}
                >
                  <option value="">Seleccionar un motivo...</option>
                  <option value="DEVUELTO">Cheque Devuelto</option>
                  <option value="REPOSICION">Reposición (Extravío/Robo)</option>
                  <option value="CANJE">Canje o Devolución</option>
                  <option value="ERROR">Error en Emisión</option>
                </Form.Select>
              </Col>
              <Col md={6}>
                <Form.Label htmlFor="nuevo-cheque">
                  <strong>NUEVO NÚMERO DE CHEQUE*</strong>
                </Form.Label>
                <Form.Control
                  id="nuevo-cheque"
                  placeholder="Ej. D-44556"
                  value={nuevoCheque}
                  onChange={(e) => setNuevoCheque(e.target.value)}
                />
              </Col>
            </Row>

            <div className="d-flex justify-content-end gap-2 mt-4">
              <Button variant="secondary" onClick={() => setSeleccionado(null)}>
                Cerrar
              </Button>
              <Button
                variant="primary"
                onClick={handleGuardarReasignacion}
                disabled={cargando}
              >
                {cargando ? (
                  <>
                    <Spinner as="span" animation="border" size="sm" />{" "}
                    Guardando...
                  </>
                ) : (
                  "Guardar Reasignación"
                )}
              </Button>
            </div>
          </Card>
        )}
      </div>
    </ThemeProvider>
  );
}
