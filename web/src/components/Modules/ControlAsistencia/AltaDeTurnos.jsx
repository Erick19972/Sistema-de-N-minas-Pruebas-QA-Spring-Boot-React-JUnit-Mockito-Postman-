import React from "react";
import { Form, Button, Row, Col } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";

const empleadosMock = [
  { nombre: "Maria Guadalupe Ramos Rodriguez", id: "MGRR26283BJ64" },
  { nombre: "Maria Del Carmen López García", id: "MARF56215AG51" },
  { nombre: "Maria Del Socorro Martínez Priego", id: "MEFJ56215AG51" },
  { nombre: "Maria Del Carmen López Pérez", id: "MEFJ56215AG51" },
];

const diasSemana = [
  "Lunes",
  "Martes",
  "Miércoles",
  "Jueves",
  "Viernes",
  "Sábado",
  "Domingo",
];

const generarOpcionesHorario = () => {
  const opciones = [];
  for (let h = 7; h <= 22; h++) {
    for (let m = 0; m <= 30; m += 30) {
      const hh = h.toString().padStart(2, "0");
      const mm = m.toString().padStart(2, "0");
      opciones.push(
        <option
          key={`${hh}:${mm}`}
          value={`${hh}:${mm}`}
        >{`${hh}:${mm}`}</option>
      );
    }
  }
  return opciones;
};

export default function AltaDeTurnos() {
  return (
    <div className="container-fluid py-4">
      <Row>
        <Col md={8}>
          <Card title="Alta de Turnos" className="mb-4">

            <Row className="mb-3">

              <Col>
                <Form.Label>Nombre</Form.Label>
                <Form.Control placeholder="Nuevo Horario" />
              </Col>
              
              <Col md="auto" className="d-flex align-items-end">
                <Button size="lg" variant="dark">Crear</Button>
              </Col>
            </Row>

            {/* Select de tipo de asistencia */}
            {/* <Row className="mb-4">
              <Col>
                <Form.Label>Tipo de Asistencias</Form.Label>
                <Form.Select>
                  <option>Reloj Checador</option>
                  <option>Carga de Asistencias</option>
                  <option>Carga de Incidencias</option>
                </Form.Select>
              </Col>
              <Col md="auto" className="d-flex align-items-end">
                <Button variant="secondary">Cargar Archivo</Button>
              </Col>
            </Row> */}

            <hr />

            <h5>Horario de Trabajo</h5>
            {diasSemana.map((dia) => (
              <Row key={dia} className="align-items-center mb-2">
                <Col md={3}>
                  <Form.Check label={<strong>{dia}</strong>} />
                </Col>
                <Col md={4}>
                  <Form.Select>{generarOpcionesHorario()}</Form.Select>
                </Col>
                <Col md={4}>
                  <Form.Select>{generarOpcionesHorario()}</Form.Select>
                </Col>
              </Row>
            ))}

            <div className="d-flex justify-content-start gap-3 mt-4">
              <Button size="m" variant="dark">Guardar</Button>
              <Button size="m" variant="secondary">Eliminar</Button>
            </div>
          </Card>
        </Col>
      </Row>
    </div>
  );
}
