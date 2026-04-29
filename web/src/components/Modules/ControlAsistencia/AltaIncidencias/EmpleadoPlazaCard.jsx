import React, { useEffect, useState, useCallback } from "react";
import {
  Row,
  Col,
  ListGroup,
  Badge,
  Button,
  Modal,
  Form,
  InputGroup,
  FormControl,
  Alert,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { JustificanteService } from "@services/control-asistencia/justificantes.service";
import DocumentosAdicionalesService from "@services/documentosAdicionales.service";
import FormJustificantes from "../AltaIncidencias/FormJustificantes";
import { FaEye, FaCheck, FaTimes } from "react-icons/fa";
import { loadHook } from "@utils/lattice-design";

const EmpleadoPlazaCard = ({ empleadoConPlazas }) => {
  const [justificantes, setJustificantes] = useState([]);
  const [showAddModal, setShowAddModal] = useState(false);
  const [showViewDocModal, setShowViewDocModal] = useState(false);
  const [showRechazarModal, setShowRechazarModal] = useState(false);
  const [showAprobarModal, setShowAprobarModal] = useState(false);
  const [selectedJustificante, setSelectedJustificante] = useState(null);
  const [documentUrl, setDocumentUrl] = useState("");
  const [motivoRechazo, setMotivoRechazo] = useState("");
  const [file, setFile] = useState(null);
  const [usuario] = loadHook("useUsuario");

  const { empleado, plazas } = empleadoConPlazas;
  const { persona } = empleado;
  const nombreCompleto = `${persona.nombre} ${persona.primerApellido} ${
    persona.segundoApellido || ""
  }`.trim();

  const fetchJustificantes = useCallback(async () => {
    try {
      const { data } = await JustificanteService.getByEmpleadoId(
        empleado.idNumeroEmpleado
      );
      setJustificantes(data.content);
    } catch (error) {
      console.error("Error al obtener justificantes:", error);
    }
  }, [empleado.idNumeroEmpleado]);

  useEffect(() => {
    fetchJustificantes();
  }, [fetchJustificantes]);

  const handleCloseAndReload = () => {
    setShowAddModal(false);
    fetchJustificantes();
  };

  const handleVerDocumento = async (documentoId) => {
    if (!documentoId) {
      alert("Este justificante no tiene un documento adjunto.");
      return;
    }
    try {
      const response = await DocumentosAdicionalesService.getFileById(
        documentoId
      );
      const file = new Blob([response], { type: "application/pdf" });
      const fileURL = URL.createObjectURL(file);
      setDocumentUrl(fileURL);
      setShowViewDocModal(true);
    } catch (error) {
      console.error("Error al obtener el documento:", error);
    }
  };

  const handleAprobarClick = (justificante) => {
    setSelectedJustificante(justificante);
    setShowAprobarModal(true);
  };

  const handleRechazarClick = (justificante) => {
    setSelectedJustificante(justificante);
    setMotivoRechazo("");
    setShowRechazarModal(true);
  };

  const handleAprobarSubmit = async () => {
    if (!file) {
      alert("Por favor, selecciona un archivo para subir.");
      return;
    }
    try {
      // Como el justificante ya tiene un documento, lo actualizamos
      const aprobacionData = {
        usuarioAprobadorId: usuario.id,
        estatus: "APROBADO",
      };
      // Aquí asumimos que tienes un servicio para actualizar el documento.
      // Si no es así, necesitarás crearlo.
      // await DocumentosAdicionalesService.update(selectedJustificante.documentoAdicionalId, file);
      await JustificanteService.aprobar(
        selectedJustificante.id,
        aprobacionData
      );

      setShowAprobarModal(false);
      fetchJustificantes();
    } catch (error) {
      console.error("Error al aprobar el justificante:", error);
    }
  };

  const handleRechazarSubmit = async () => {
    if (!motivoRechazo) {
      alert("Debes especificar un motivo de rechazo.");
      return;
    }
    const rechazoData = {
      usuarioAprobadorId: usuario.id,
      motivoRechazo,
    };
    try {
      await JustificanteService.rechazar(selectedJustificante.id, rechazoData);
      setShowRechazarModal(false);
      fetchJustificantes();
    } catch (error) {
      console.error("Error al rechazar el justificante:", error);
    }
  };

  const getStatusVariant = (status) => {
    switch (status) {
      case "APROBADO":
        return "success";
      case "RECHAZADO":
        return "danger";
      case "PENDIENTE":
      default:
        return "warning";
    }
  };

  const renderDato = (etiqueta, valor) => (
    <Col md={6} className="mb-2">
      <strong>{etiqueta}:</strong>
      <span className="ms-2">
        {valor || <span className="text-muted">--</span>}
      </span>
    </Col>
  );

  const renderAccionesJustificante = (justificante) => {
    switch (justificante.estatus) {
      case "PENDIENTE":
        return (
          <>
            <Button
              variant="outline-info"
              size="sm"
              className="me-2"
              onClick={() =>
                handleVerDocumento(justificante.documentoAdicionalId)
              }
            >
              <FaEye /> Ver Documento
            </Button>
            <Button
              variant="outline-success"
              size="sm"
              className="me-2"
              onClick={() => handleAprobarClick(justificante)}
            >
              <FaCheck /> Autorizar
            </Button>
            <Button
              variant="outline-danger"
              size="sm"
              onClick={() => handleRechazarClick(justificante)}
            >
              <FaTimes /> Rechazar
            </Button>
          </>
        );
      case "APROBADO":
        return (
          <Button
            variant="info"
            size="sm"
            onClick={() =>
              handleVerDocumento(justificante.documentoAdicionalId)
            }
          >
            <FaEye /> Ver Documento Firmado
          </Button>
        );
      case "RECHAZADO":
        return (
          <Alert variant="danger" className="mb-0 py-1 px-2">
            <small>
              <strong>Motivo:</strong> {justificante.motivoRechazo}
            </small>
          </Alert>
        );
      default:
        return null;
    }
  };

  return (
    <Card title={`Detalles de: ${nombreCompleto}`}>
      <h5 className="mt-4">Justificantes</h5>
      <hr />
      {justificantes && justificantes.length > 0 ? (
        <ListGroup variant="flush">
          {justificantes.map((justificante) => (
            <ListGroup.Item key={justificante.id} className="p-3">
              <Row className="align-items-center">
                <Col>
                  <div className="fw-bold fs-6">
                    {justificante.tipoJustificanteNombre}
                  </div>
                  {justificante.fechaInicio == justificante.fechaFin ? (
                    <span className="text-muted small">
                      Del {justificante.fechaInicio} al {justificante.fechaFin}
                    </span>
                  ) : (
                    <span className="text-muted small">
                      {justificante.fechaInicio}
                    </span>
                  )}
                  <br />
                  {justificante.horaInicio && justificante.horaFin && (
                    <span className="text-muted small">
                      {justificante.horaInicio} - {justificante.horaFin}
                    </span>
                  )}
                </Col>
                <Col md="auto">
                  <Badge bg={getStatusVariant(justificante.estatus)}>
                    {justificante.estatus}
                  </Badge>
                </Col>
              </Row>
              <Row className="mt-2">
                <Col className="text-end">
                  {renderAccionesJustificante(justificante)}
                </Col>
              </Row>
            </ListGroup.Item>
          ))}
        </ListGroup>
      ) : (
        <p className="text-muted">
          Este empleado no tiene justificantes registrados.
        </p>
      )}
      <div className="text-end mt-3">
        <Button variant="primary" onClick={() => setShowAddModal(true)}>
          Añadir Justificante
        </Button>
      </div>

      {/* Modal para añadir justificante */}
      <Modal show={showAddModal} onHide={handleCloseAndReload} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>Añadir Nuevo Justificante</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <FormJustificantes
            empleado={empleado}
            onClose={handleCloseAndReload}
          />
        </Modal.Body>
      </Modal>

      {/* Modal para ver documento */}
      <Modal show={showViewDocModal} onHide={() => setShowViewDocModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Visor de Documento</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <iframe
            src={documentUrl}
            width="100%"
            height="500px"
            title="documento"
          ></iframe>
        </Modal.Body>
      </Modal>

      {/* Modal para aprobar */}
      <Modal show={showAprobarModal} onHide={() => setShowAprobarModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Aprobar Justificante</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <p>Para aprobar, por favor sube el justificante firmado.</p>
          <Form.Group controlId="formFile" className="mb-3">
            <Form.Label>Documento firmado</Form.Label>
            <Form.Control
              type="file"
              onChange={(e) => setFile(e.target.files[0])}
            />
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button
            variant="secondary"
            onClick={() => setShowAprobarModal(false)}
          >
            Cancelar
          </Button>
          <Button variant="success" onClick={handleAprobarSubmit}>
            Aprobar y Subir
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Modal para rechazar */}
      <Modal
        show={showRechazarModal}
        onHide={() => setShowRechazarModal(false)}
      >
        <Modal.Header closeButton>
          <Modal.Title>Rechazar Justificante</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form.Group>
            <Form.Label>Motivo del Rechazo</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              value={motivoRechazo}
              onChange={(e) => setMotivoRechazo(e.target.value)}
              placeholder="Describe el motivo del rechazo..."
            />
          </Form.Group>
        </Modal.Body>
        <Modal.Footer>
          <Button
            variant="secondary"
            onClick={() => setShowRechazarModal(false)}
          >
            Cancelar
          </Button>
          <Button variant="danger" onClick={handleRechazarSubmit}>
            Rechazar
          </Button>
        </Modal.Footer>
      </Modal>
    </Card>
  );
};

export default EmpleadoPlazaCard;
