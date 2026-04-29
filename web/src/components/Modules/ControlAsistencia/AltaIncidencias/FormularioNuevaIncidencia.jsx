import React, { useState, useEffect } from "react";
import { Button, Form, Row, Col } from "react-bootstrap";
import { AsistenciaService } from "@services/asistencia.service";
import JustificantesService from "@services/portal-asistencia/catalogoJustificantes.service";
import Swal from "sweetalert2";

const FormularioNuevaIncidencia = ({
  empleado,
  closeModal,
  refreshIncidencias,
  selectedDate,
}) => {
  console.log(empleado);
  const [tiposAsistencia, setTiposAsistencia] = useState([]);
  const [ justificantes, setJustificantes ] = useState([]);
  const [formData, setFormData] = useState({
    idEmpleado: empleado.idNumeroEmpleado,
    numeroEmpleado: empleado.numeroEmpleado,
    fechaInicio: selectedDate || "",
    fechaFin: selectedDate || "",
    horaInicio: "08:00",
    horaFin: "16:00",
    tipoAsistenciaId: "",
    tipoRegistro: "",
    motivo: "",
    descripcion: "",
  });

  useEffect(() => {
    const fetchTiposAsistencia = async () => {
      try {
        const data = await AsistenciaService.getCatalogoTipoAsistencias();
        setTiposAsistencia(data);
      } catch (error) {
        Swal.fire(
          "Error",
          "No se pudo cargar el catálogo de tipos de asistencia.",
          "error"
        );
      }
    };
    fetchTiposAsistencia();
  }, []);

    useEffect(() => {
    const fetchJustificantes = async () => {
      try {
        const data = await JustificantesService.getJustificantes();
        setJustificantes(data);
      } catch (error) {
        Swal.fire(
          "Error",
          "No se pudo cargar el catálogo de justificantes.",
          "error"
        );
      }
    };
    fetchJustificantes();
  }, []);
  
  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prevState) => {
      const newState = { ...prevState, [name]: value };
      if (name === "tipoAsistenciaId") {
        const tipoSeleccionado = tiposAsistencia.find(
          (t) => t.id == value
        );
        const esJustificado =
          tipoSeleccionado &&
          ["RETARDO JUSTIFICADO", "FALTA JUSTIFICADA"].includes(
            tipoSeleccionado.nombre
          );
        newState.motivo = "";
      }

      const inicio = new Date(`${newState.fechaInicio}T${newState.horaInicio}`);
      const fin = new Date(`${newState.fechaFin}T${newState.horaFin}`);

      if (fin < inicio) {
        if (name === "fechaFin") {
          newState.fechaFin = newState.fechaInicio;
          if (
            new Date(`${newState.fechaInicio}T${newState.horaFin}`) < inicio
          ) {
            newState.horaFin = newState.horaInicio;
          }
        }
        if (name === "horaFin" && newState.fechaFin === newState.fechaInicio) {
          newState.horaFin = newState.horaInicio;
        }
      }
      return newState;
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (
      !formData.tipoAsistenciaId ||
      !formData.tipoRegistro ||
      !formData.motivo
    ) {
      Swal.fire(
        "Campos incompletos",
        "Por favor, complete todos los campos requeridos.",
        "warning"
      );
      return;
    }

    try {
      const payload = {
        ...formData,
        horaInicio: `${formData.horaInicio}:00`,
        horaFin: `${formData.horaFin}:00`,
      };
      await AsistenciaService.createAsistencia(payload);
      Swal.fire(
        "¡Éxito!",
        "El registro de asistencia se ha guardado correctamente.",
        "success"
      );
      refreshIncidencias();
      closeModal();
    } catch (error) {
      Swal.fire(
        "Error",
        "Ocurrió un error al guardar el registro de asistencia.",
        "error"
      );
    }
  };

  const selectedTipoAsistencia = tiposAsistencia.find(
    (t) => t.id == formData.tipoAsistenciaId
  );
  const esTipoJustificado =
    selectedTipoAsistencia &&
    ["RETARDO JUSTIFICADO", "FALTA JUSTIFICADA"].includes(
      selectedTipoAsistencia.nombre
    );

  return (
    <Form onSubmit={handleSubmit}>
      <Row>
        <Col md={6}>
          <Form.Group className="mb-3">
            <Form.Label htmlFor="tipoAsistenciaId">
              Tipo de Asistencia
            </Form.Label>
            <Form.Select
              name="tipoAsistenciaId"
              id="tipoAsistenciaId"
              value={formData.tipoAsistenciaId}
              onChange={handleChange}
              required
            >
              <option value="">Seleccione una opción</option>
              {tiposAsistencia.map((tipo) => (
                <option key={tipo.id} value={tipo.id}>
                  {tipo.nombre}
                </option>
              ))}
            </Form.Select>
          </Form.Group>
        </Col>
        <Col md={6}>
          <Form.Group className="mb-3">
            <Form.Label htmlFor="tipoRegistro">Tipo de Registro</Form.Label>
            <Form.Control
              type="text"
              name="tipoRegistro"
              id="tipoRegistro"
              value={formData.tipoRegistro}
              onChange={handleChange}
              required
            />
          </Form.Group>
        </Col>
      </Row>
      <Row>
        <Col md={12}>
                 <Form.Group className="mb-3">
            <Form.Label htmlFor="motivo">Motivo</Form.Label>
            {esTipoJustificado ? (
              <Form.Select
                name="motivo"
                id="motivo"
                value={formData.motivo}
                onChange={handleChange}
                required
              >
                <option value="">Seleccione un justificante</option>
                {justificantes.map((justificante) => (
                  <option key={justificante.id} value={justificante.nombre}>
                    {justificante.nombre}
                  </option>
                ))}
              </Form.Select>
            ) : (
              <Form.Control
                type="text"
                name="motivo"
                id="motivo"
                value={formData.motivo}
                onChange={handleChange}
                required
              />
            )}
          </Form.Group>

        </Col>
      </Row>
      <Row>
        <Col md={6}>
          <Form.Group className="mb-3">
            <Form.Label>Fecha y Hora de Inicio</Form.Label>
            <div className="d-flex">
              <Form.Control
                type="date"
                name="fechaInicio"
                value={formData.fechaInicio}
                readOnly
                required
              />
              <Form.Control
                type="time"
                name="horaInicio"
                value={formData.horaInicio}
                onChange={handleChange}
                required
                className="ms-2"
              />
            </div>
          </Form.Group>
        </Col>
        <Col md={6}>
          <Form.Group className="mb-3">
            <Form.Label>Fecha y Hora de Fin</Form.Label>
            <div className="d-flex">
              <Form.Control
                type="date"
                name="fechaFin"
                value={formData.fechaFin}
                onChange={handleChange}
                min={formData.fechaInicio}
                required
              />
              <Form.Control
                type="time"
                name="horaFin"
                value={formData.horaFin}
                onChange={handleChange}
                required
                className="ms-2"
              />
            </div>
          </Form.Group>
        </Col>
      </Row>
      <Row>
        <Col md={12}>
          <Form.Group className="mb-3">
            <Form.Label htmlFor="descripcion">Descripción</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              name="descripcion"
              id="descripcion"
              value={formData.descripcion}
              onChange={handleChange}
            />
          </Form.Group>
        </Col>
      </Row>
      <div className="d-flex justify-content-end">
        <Button type="submit">Guardar</Button>
        <Button onClick={closeModal} style={{ marginLeft: "8px" }}>
          Cancelar
        </Button>
      </div>
    </Form>
  );
};

export default FormularioNuevaIncidencia;
