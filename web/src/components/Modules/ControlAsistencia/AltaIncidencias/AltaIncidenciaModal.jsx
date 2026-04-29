// AltaIncidenciaModal.jsx
import React, { useState } from "react";
import { Modal, Button } from "react-bootstrap";
import { format, parseISO } from "date-fns";
import { es } from "date-fns/locale";
import FormularioNuevaIncidencia from "./FormularioNuevaIncidencia";

// Función auxiliar para obtener el color
function getColor(tipoId) {
  const colores = {
    permiso: "#00cc66",
    retardo: "#ffcc00",
    falta: "#e03b24",
    vacaciones: "#c19a6b",
  };
  switch (tipoId) {
    case 1:
      return colores.permiso;
    case 2:
      return colores.retardo;
    case 3:
      return colores.falta;
    case 4:
      return colores.vacaciones;
    default:
      return "#ccc";
  }
}

export default function AltaIncidenciaModal({
  show,
  onClose,
  selectedDate,
  incidencias,
  empleado,
  refreshData,
}) {
  const [showFormModal, setShowFormModal] = useState(false);

  if (!selectedDate) return null;

  const formattedDate = format(selectedDate, "EEEE d 'de' MMMM", {
    locale: es,
  });
  const dateForForm = format(selectedDate, "yyyy-MM-dd");

  const handleCloseForm = () => {
    setShowFormModal(false);
  };

  // Esta función se pasará al formulario para que pueda refrescar los datos del calendario.
  const handleRefreshAndClose = () => {
    refreshData(); // Llama a la función para recargar datos en el componente padre.
    onClose(); // Cierra el modal principal de incidencias.
  };

  return (
    <>
      <Modal show={show && !showFormModal} onHide={onClose} size="lg" centered>
        <Modal.Header closeButton>
          <Modal.Title>{formattedDate}</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {incidencias.length > 0 ? (
            incidencias.map((inc, i) => (
              <div
                key={i}
                className="p-3 mb-3"
                style={{
                  borderLeft: `6px solid ${getColor(inc.tipoAsistenciaId)}`,
                  background: "#f9f9f9",
                }}
              >
                <h6 className="mb-1">{inc.motivo}</h6>
                <small>
                  <strong>Descripción:</strong> {inc.descripcion}
                </small>
                <br />
                <small>
                  <strong>Periodo:</strong>{" "}
                  {format(parseISO(inc.fechaInicio), "dd/MM/yyyy")} -{" "}
                  {format(parseISO(inc.fechaFin), "dd/MM/yyyy")}
                </small>
                <br />
                <small>
                  <strong>Horario:</strong> {inc.horaInicio} - {inc.horaFin}
                </small>
              </div>
            ))
          ) : (
            <p className="text-muted">No hay registros para esta fecha.</p>
          )}
        </Modal.Body>
        <Modal.Footer className="d-flex justify-content-between">
          <Button onClick={() => setShowFormModal(true)}>
            <i className="fas fa-plus"></i> Añadir Registro
          </Button>
          <Button onClick={onClose}>Cerrar</Button>
        </Modal.Footer>
      </Modal>

      {/* Modal para el formulario */}
      <Modal show={showFormModal} onHide={handleCloseForm} size="lg" centered>
        <Modal.Header closeButton>
          <Modal.Title>Nuevo Registro de Asistencia</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <FormularioNuevaIncidencia
            empleado={empleado}
            closeModal={handleCloseForm}
            refreshIncidencias={handleRefreshAndClose}
            selectedDate={dateForForm}
          />
        </Modal.Body>
      </Modal>
    </>
  );
}
