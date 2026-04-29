import { useState, useMemo, useEffect } from "react";
import {
  Container,
  Row,
  Col,
  Form,
  Button,
  Modal,
  Table,
  Spinner,
  Alert,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { axiosInstance } from "@utils/axios.config";

const GUINDA = "#4b0f0f";
const GUINDA_LIGHT = "#5b1717";

const initialState = {
  idNumeroEmpleado: null,
  nombre: "",
  primerApellido: "",
  segundoApellido: "",
  numEmpleado: "",
  rfc: "",
  numIMSS: "",
  estudios: "",
  centroTrabajo: "",
  banco: "",
  cuenta: "",
};

export default function AltaDeInterinos() {
  const [interino, setInterino] = useState(initialState);
  const [guardando, setGuardando] = useState(false);
  const [mensaje, setMensaje] = useState({ tipo: "", texto: "" });

  const styles = `
     .btn-guinda{ background:${GUINDA}; border-color:${GUINDA}; }
     .btn-guinda:hover{ background:${GUINDA_LIGHT}; border-color:${GUINDA_LIGHT}; }
     .siapsez-select, .siapsez-input { border-color: ${GUINDA}; }
     .tabla-interinos thead th { position: sticky; top: 0; background: #fff; z-index: 1; }
     .tabla-interinos tbody tr:hover { background: #fff8f8; cursor: pointer; }
   `;

  const handleChange = (e) => {
    const { name, value } = e.target;
    setInterino((prevState) => ({
      ...prevState,
      [name]: value,
    }));
  };

  const limpiarFormulario = () => {
    setInterino(initialState);
  };

  const handleGuardar = async () => {
    if (
      !interino.nombre.trim() ||
      !interino.primerApellido.trim() ||
      !interino.rfc.trim()
    ) {
      setMensaje({
        tipo: "danger",
        texto: "Nombre, Primer Apellido y RFC son campos obligatorios.",
      });
      return;
    }
    setGuardando(true);
    setMensaje({ tipo: "", texto: "" });

    const body = {
      nombre: interino.nombre,
      primerApellido: interino.primerApellido,
      segundoApellido: interino.segundoApellido,
      rfc: interino.rfc,
      numeroEmpleado: interino.numEmpleado,
      nss: interino.numIMSS,
      estudios: interino.estudios,
      cuentaClabe: interino.cuenta,
      metodoPago: "TRANSFERENCIA",
      banco: interino.banco,
    };

    try {
      await axiosInstance.post("/recursos_humanos/empleados/interinos", body);
      setMensaje({
        tipo: "success",
        texto: "Interino registrado correctamente.",
      });
      limpiarFormulario();
    } catch (error) {
      console.error("Error al guardar el interino:", error);
      const errorMsg =
        error.response?.data?.message ||
        "Ocurrió un error al guardar el interino. Revisa los datos.";
      setMensaje({ tipo: "danger", texto: errorMsg });
    } finally {
      setGuardando(false);
    }
  };

  return (
    <Container fluid className="py-4">
      <style>{styles}</style>
      <Row className="justify-content-center">
        <Col xs={12} lg={10} xl={9} xxl={8}>
          <Card title="Alta de Nuevo Interino" className="mt-2">
            <Row className="g-3">
              <Col md={4}>
                <Form.Label>Nombre(s)</Form.Label>
                <Form.Control
                  name="nombre"
                  className="siapsez-input"
                  value={interino.nombre}
                  onChange={handleChange}
                />
              </Col>
              <Col md={4}>
                <Form.Label>Primer Apellido</Form.Label>
                <Form.Control
                  name="primerApellido"
                  className="siapsez-input"
                  value={interino.primerApellido}
                  onChange={handleChange}
                />
              </Col>
              <Col md={4}>
                <Form.Label>Segundo Apellido</Form.Label>
                <Form.Control
                  name="segundoApellido"
                  className="siapsez-input"
                  value={interino.segundoApellido}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Número de empleado</Form.Label>
                <Form.Control
                  name="numEmpleado"
                  className="siapsez-input"
                  value={interino.numEmpleado}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Registro Federal de Contribuyentes</Form.Label>
                <Form.Control
                  name="rfc"
                  className="siapsez-input"
                  value={interino.rfc}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Número de afiliación al IMSS</Form.Label>
                <Form.Control
                  name="numIMSS"
                  className="siapsez-input"
                  value={interino.numIMSS}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Estudios</Form.Label>
                <Form.Control
                  name="estudios"
                  className="siapsez-input"
                  value={interino.estudios}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Centro de trabajo</Form.Label>
                <Form.Control
                  name="centroTrabajo"
                  className="siapsez-input"
                  value={interino.centroTrabajo}
                  onChange={handleChange}
                />
              </Col>
              <Col md={6}>
                <Form.Label>Banco donde se depositará el sueldo</Form.Label>
                <Form.Select
                  name="banco"
                  className="siapsez-select"
                  value={interino.banco}
                  onChange={handleChange}
                >
                  <option value="">Selecciona…</option>
                  <option>BBVA</option>
                  <option>Banorte</option>
                  <option>Santander</option>
                  <option>HSBC</option>
                  <option>Banco Azteca</option>
                </Form.Select>
              </Col>
              <Col md={12}>
                <Form.Label>Cuenta bancaria o CLABE</Form.Label>
                <Form.Control
                  name="cuenta"
                  className="siapsez-input"
                  value={interino.cuenta}
                  onChange={handleChange}
                />
              </Col>
              <Col xs={12} className="mt-3">
                {mensaje.texto && (
                  <Alert variant={mensaje.tipo} className="text-center">
                    {mensaje.texto}
                  </Alert>
                )}
              </Col>
              <Col md={12} className="d-flex gap-2">
                <Button
                  className="btn-guinda"
                  onClick={handleGuardar}
                  disabled={guardando}
                >
                  {guardando ? (
                    <>
                      <Spinner
                        as="span"
                        animation="border"
                        size="sm"
                        role="status"
                        aria-hidden="true"
                      />{" "}
                      Guardando...
                    </>
                  ) : (
                    "Guardar Interino"
                  )}
                </Button>
              </Col>
            </Row>
          </Card>
        </Col>
      </Row>
    </Container>
  );
}
