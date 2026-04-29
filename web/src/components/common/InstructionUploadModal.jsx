import React from "react";
import { Modal, Button, Alert, Form, ListGroup, Spinner } from "react-bootstrap";

/**
 * InstructionUploadModal.jsx
 * 
 * Modal reutilizable con instrucciones y carga de archivo.
 * 
 * Props:
 * - show (bool): controla visibilidad
 * - title (string): título del modal
 * - instructions (array de strings): lista de pasos o instrucciones
 * - onClose (fn): handler para cerrar
 * - onFileChange (fn): handler del input file
 * - onSubmit (fn): acción del botón principal
 * - fileData (array): contenido del archivo procesado
 * - isLoading (bool): indica procesamiento
 * - error (string): mensaje de error opcional
 * - accept (string): tipos de archivo permitidos (por defecto ".xlsx")
 * - confirmText (string): texto botón confirmar (default "Guardar")
 * - cancelText (string): texto botón cancelar (default "Cancelar")
 * - listLabel (string): texto opcional antes del listado (por ejemplo “Resumen de…”)
 */
export default function InstructionUploadModal({
  show = false,
  title = "Carga Masiva",
  instructions = [],
  onClose,
  onFileChange,
  onSubmit,
  fileData = [],
  isLoading = false,
  error = "",
  accept = ".xlsx",
  confirmText = "Guardar",
  cancelText = "Cancelar",
  listLabel = "",
}) {
  return (
    <Modal show={show} onHide={onClose} size="lg" centered>
      <Modal.Header closeButton>
        <Modal.Title>{title}</Modal.Title>
      </Modal.Header>

      <Modal.Body>
        {/* Instrucciones */}
        <Alert variant="info">
          <p className="mb-1 fw-bold">Instrucciones:</p>
          <ul className="mb-0 small">
            {instructions.map((item, idx) => (
              <li key={idx}>{item}</li>
            ))}
          </ul>
        </Alert>

        {/* Campo de carga */}
        <Form.Group controlId="formFile" className="mb-3">
          <Form.Label>Seleccionar archivo</Form.Label>
          <Form.Control type="file" accept={accept} onChange={onFileChange} />
        </Form.Group>

        {/* Estado de carga */}
        {isLoading && (
          <div className="text-center my-3">
            <Spinner animation="border" role="status">
              <span className="visually-hidden">Procesando...</span>
            </Spinner>
            <p className="mt-2">Procesando archivo...</p>
          </div>
        )}

        {/* Error */}
        {error && <Alert variant="danger">{error}</Alert>}

        {/* Listado de datos */}
        {fileData.length > 0 && !isLoading && (
          <>
            {listLabel && <p className="fw-bold mb-2">{listLabel}</p>}
            <ListGroup style={{ maxHeight: "200px", overflowY: "auto" }}>
              {fileData.map((item, index) => (
                <ListGroup.Item key={index} className="d-flex justify-content-between">
                  <span>{item.nombre || item.titulo || item.name}</span>
                  <small className="text-muted">{item.fecha || item.date}</small>
                </ListGroup.Item>
              ))}
            </ListGroup>
          </>
        )}
      </Modal.Body>

      <Modal.Footer>
        <Button variant="outline-secondary" onClick={onClose}>
          {cancelText}
        </Button>
        <Button
          variant="primary"
          onClick={onSubmit}
          disabled={fileData.length === 0 || isLoading}
        >
          {isLoading ? "Guardando..." : confirmText}
        </Button>
      </Modal.Footer>
    </Modal>
  );
}
