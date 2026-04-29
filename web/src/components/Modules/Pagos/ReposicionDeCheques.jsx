import React, { useState, useCallback } from "react";
import { Form, Button, Table, Row, Col, InputGroup, Spinner } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import Swal from "sweetalert2";
import { ChequeService } from "@services/nominas/cheques.service";

export default function ReposicionDeCheques() {
  // Estado para la búsqueda
  const [filtro, setFiltro] = useState("");
  const [buscar, setBuscar] = useState("");
  const [resultados, setResultados] = useState([]);
  const [cargando, setCargando] = useState(false);
  const [ultimoFiltro, setUltimoFiltro] = useState(null);

  // Estado para el cheque seleccionado y el formulario de reasignación
  const [seleccionado, setSeleccionado] = useState(null);
  const [nuevoCheque, setNuevoCheque] = useState("");

  // Asumimos que obtienes el ID del usuario logueado de alguna parte
  const usuarioId = 1; // Reemplazar con la lógica real

  const handleBuscar = useCallback(async (lastParams = null) => {
    const paramsToUse = lastParams || { [filtro]: buscar };

    if (!paramsToUse[Object.keys(paramsToUse)[0]]) {
      Swal.fire("Atención", "El campo de búsqueda no puede estar vacío.", "info");
      return;
    }

    setCargando(true);
    setResultados([]);
    setSeleccionado(null);
    setUltimoFiltro(paramsToUse);

    try {
      const response = await ChequeService.getCheques(paramsToUse);
      setResultados(response.data);
      if (response.data.length === 0) {
        Swal.fire("Sin resultados", "No se encontraron cheques con el criterio de búsqueda.", "info");
      }
    } catch (error) {
      const msg = error.response?.data?.message || "No se pudo realizar la búsqueda.";
      Swal.fire("Error", msg, "error");
      console.error(error);
    } finally {
      setCargando(false);
    }
  }, [filtro, buscar]);

  const handleGuardar = async () => {
    if (!nuevoCheque.trim()) {
      Swal.fire("Campo requerido", "El nuevo número de cheque es obligatorio.", "warning");
      return;
    }

    const data = {
      nuevoNumeroCheque: nuevoCheque,
      nuevoMonto: seleccionado.monto,
      nuevaFecha: new Date().toISOString().split("T")[0], // Fecha actual
      usuarioId: usuarioId,
      jobEmpleadoId: seleccionado.empleado.id
    };

    const result = await Swal.fire({
      title: '¿Confirmar Reasignación?',
      html: `Se cancelará el cheque <strong>${seleccionado.numeroCheque}</strong> y se creará el nuevo cheque <strong>${nuevoCheque}</strong>.`,
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Sí, reasignar',
      cancelButtonText: 'No, cancelar'
    });

    if (result.isConfirmed) {
      setCargando(true);
      try {
        await ChequeService.reasignarCheque(seleccionado.id, data);
        Swal.fire('¡Éxito!', 'El cheque ha sido reasignado correctamente.', 'success');
        setNuevoCheque("");
        setSeleccionado(null);
        // Volver a buscar con el último filtro para refrescar la lista
        if (ultimoFiltro) {
          handleBuscar(ultimoFiltro);
        }
      } catch (error) {
        const msg = error.response?.data?.message || "Ocurrió un error al reasignar el cheque.";
        Swal.fire("Error", msg, "error");
      } finally {
        setCargando(false);
      }
    }
  };
  
  const formatCurrency = (value) => {
    return new Intl.NumberFormat('es-MX', {
      style: 'currency',
      currency: 'MXN',
    }).format(value);
  };

  return (
    <div className="container-fluid py-4">
      <Card title="Reposición y Reasignación de Cheques">
        <Row className="align-items-end mb-3">
          <Col md={6}>
            <Form.Label>Buscar por</Form.Label>
            <InputGroup>
              <Form.Select value={filtro} onChange={(e) => setFiltro(e.target.value)} style={{ flex: '0 0 180px' }}>
                <option value="numeroCheque">Número de Cheque</option>
                <option value="rfc">RFC del Empleado</option>
                <option value="numeroQuincena">Número de Quincena</option>
              </Form.Select>
              <Form.Control
                value={buscar}
                onChange={(e) => setBuscar(e.target.value)}
                placeholder="Ingrese el valor a buscar"
              />
            </InputGroup>
          </Col>
          <Col md="auto">
            <Button variant="dark" onClick={() => handleBuscar()} disabled={cargando}>
              {cargando ? <Spinner as="span" animation="border" size="sm" /> : "Buscar"}
            </Button>
          </Col>
        </Row>

        {resultados.length > 0 && (
          <Table striped bordered hover responsive size="sm">
            <thead>
              <tr>
                <th>Nombre del Empleado</th>
                <th>Número del Cheque</th>
                <th>Quincena de Pago</th>
                <th>Descripción Nómina</th>
                <th>Importe</th>
                <th>Estatus</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {resultados.map((c) => (
                <tr key={c.id}>
                  <td>{c.empleado?.nombreCompleto || "N/A"}</td>
                  <td>{c.numeroCheque}</td>
                  <td>{c.jobStatus?.numeroQuincena || "N/A"}</td>
                  <td>{c.jobStatus?.descripcion || "N/A"}</td>
                  <td>{formatCurrency(c.monto)}</td>
                  <td><span className={`badge bg-${c.status === 'ASIGNADO' ? 'success' : 'secondary'}`}>{c.status}</span></td>
                  <td>
                    <Button
                      size="sm"
                      variant="dark"
                      onClick={() => setSeleccionado(c)}
                      disabled={c.status !== 'ASIGNADO'}
                    >
                      Seleccionar
                    </Button>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        )}
      </Card>

      {seleccionado && (
        <Card title="Información del Cheque a Reasignar" className="mt-4">
          <Row className="mb-3 gy-3">
            <Col md={4}>
              <Form.Label><strong>Número de Cheque Actual</strong></Form.Label>
              <Form.Control value={seleccionado.numeroCheque} disabled />
            </Col>
            <Col md={4}>
              <Form.Label><strong>Importe</strong></Form.Label>
              <Form.Control value={formatCurrency(seleccionado.monto)} disabled />
            </Col>
            <Col md={4}>
              <Form.Label><strong>Quincena de Pago</strong></Form.Label>
              <Form.Control value={seleccionado.jobStatus.numeroQuincena} disabled />
            </Col>
            <Col md={12}>
              <Form.Label><strong>Nombre del Empleado</strong></Form.Label>
              <Form.Control value={seleccionado.empleado.nombreCompleto} disabled />
            </Col>
          </Row>

          <hr />

          <Row className="mb-3 align-items-end">
            <Col md={6}>
              <Form.Label>TIPO DE REPOSICIÓN</Form.Label>
              <Form.Select>
                <option value="">Seleccionar...</option>
                <option value="devuelto">Cheque Devuelto</option>
                <option value="reposicion">Reposición de Cheque</option>
                <option value="canje">Canje o Devolución</option>
              </Form.Select>
            </Col>
            <Col md={6}>
              <Form.Label>NUEVO NÚMERO DE CHEQUE</Form.Label>
              <Form.Control
                placeholder="Ej. D-44556"
                value={nuevoCheque}
                onChange={(e) => setNuevoCheque(e.target.value)}
              />
            </Col>
          </Row>

          <Button variant="dark" onClick={handleGuardar} disabled={cargando}>
            {cargando ? <Spinner as="span" animation="border" size="sm" /> : "Guardar Reasignación"}
          </Button>
        </Card>
      )}
    </div>
  );
}