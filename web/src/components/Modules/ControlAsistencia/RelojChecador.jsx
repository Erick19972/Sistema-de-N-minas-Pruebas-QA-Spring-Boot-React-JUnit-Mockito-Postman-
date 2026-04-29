import React, { useState, useEffect } from "react";
import { Container, Card, Table, Form, Button } from "react-bootstrap";

export default function RelojChecador() {
  const [horaActual, setHoraActual] = useState(new Date());
  const [codigoEmpleado, setCodigoEmpleado] = useState("");

  const empleados = [
    { nombre: "Guillermo Alonso Perez Cabrera", hora: "07:10:25" },
    { nombre: "Rodrigo Fernando Martinez Rodriguez", hora: "07:09:01" },
    { nombre: "Rebeca Mariela Gutierrez Rojas", hora: "07:00:12" },
    { nombre: "Jesus Ernesto Lopez Fernandez", hora: "06:54:59" },
    { nombre: "Ana Lucia Torres Gomez", hora: "06:50:45" },
    { nombre: "Carlos Alberto Ramirez Salazar", hora: "06:49:30" },
    { nombre: "Patricia Elena Morales Jimenez", hora: "06:48:15" },
    { nombre: "Sofia Isabel Mendoza Vargas", hora: "06:47:00" },
    { nombre: "Luis Miguel Hernandez Soto", hora: "06:46:45" },
    { nombre: "Mariana Gabriela Castro Ruiz", hora: "06:45:30" },
    { nombre: "Fernando Javier Torres Lopez", hora: "06:44:15" },
    { nombre: "Valeria Andrea Jimenez Perez", hora: "06:43:00" },
    { nombre: "Diego Alejandro Ramirez Morales", hora: "06:41:45" },
    { nombre: "Isabel Cristina Herrera Sanchez", hora: "06:40:30" },
    { nombre: "Oscar Daniel Gomez Rivera", hora: "06:39:15" },
    { nombre: "Camila Fernanda Ruiz Torres", hora: "06:38:00" },
    { nombre: "Andres Felipe Martinez Lopez", hora: "06:36:45" },
    { nombre: "Natalia Valentina Perez Gonzalez", hora: "06:35:30" },
    { nombre: "Juan Sebastian Hernandez Ramirez", hora: "06:34:15" },
    { nombre: "Laura Isabella Castro Jimenez", hora: "06:33:00" },
  ];

  useEffect(() => {
    const timer = setInterval(() => setHoraActual(new Date()), 1000);
    return () => clearInterval(timer);
  }, []);

  const formatearHora = (fecha) =>
    fecha.toLocaleTimeString("es-MX", { hour12: false });

  const formatearFecha = (fecha) =>
    fecha.toLocaleDateString("es-MX", {
      weekday: "long",
      year: "numeric",
      month: "long",
      day: "numeric",
    });

  const registrarEntrada = () => {
    console.log("Empleado registrado:", codigoEmpleado);
    setCodigoEmpleado("");
  };

  return (
    <Container className="d-flex justify-content-center align-items-center min-vh-100 w-100">
      <Card className="p-5 shadow" style={{ maxWidth: "1000px", width: "100%", height: "80%" }}>
        <h1 className="display-2 text-center">{formatearHora(horaActual)}</h1>
        <p className="display-5 text-center mb-4">
          {formatearFecha(horaActual)}
        </p>

        <Form.Group className="mb-3 text-center">
          <Form.Label className="fw-bold">Código de Empleado</Form.Label>
          <Form.Control
            type="text"
            value={codigoEmpleado}
            onChange={(e) => setCodigoEmpleado(e.target.value)}
            className="text-center mx-auto"
            style={{ maxWidth: "300px" }}
          />
        </Form.Group>

        <div className="text-center mb-4">
          <Button
            onClick={registrarEntrada}
            className="w-100"
            style={{ backgroundColor: "#5b0a0a", borderColor: "#5b0a0a" }}
          >
            Registrar entrada
          </Button>
        </div>

        <Table bordered hover responsive>
          <thead>
            <tr className="text-center">
              <th>Nombre</th>
              <th>Horario</th>
            </tr>
          </thead>
          <tbody>
            {empleados.map((emp, i) => (
              <tr key={i} className="text-center">
                <td>{emp.nombre}</td>
                <td>{emp.hora}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>
    </Container>
  );
}
