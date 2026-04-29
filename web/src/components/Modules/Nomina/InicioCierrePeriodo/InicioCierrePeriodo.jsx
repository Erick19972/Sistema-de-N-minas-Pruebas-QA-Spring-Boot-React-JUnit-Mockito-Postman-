import React, { useMemo, useState } from "react";
import { Button, Table, Modal, Form } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";

export default function InicioCierrePeriodo({
  currentPeriod: currentPeriodProp = "202515",
  history: historyProp = [
    { periodo: "202503", accion: "Cierre", realizadoPor: "Rodrigo Martinez", fechaHora: "12-Feb-2025" },
    { periodo: "202502", accion: "Abierto", realizadoPor: "Rodrigo Martinez", fechaHora: "25-Ene-2025" },
    { periodo: "202501", accion: "Modificación", realizadoPor: "Rodrigo Martinez", fechaHora: "30-Ene-2025" },
    { periodo: "202424", accion: "Cierre", realizadoPor: "Rodrigo Martinez", fechaHora: "30-Ene-2025" },
    { periodo: "202423", accion: "Modificación", realizadoPor: "Rodrigo Martinez", fechaHora: "30-Ene-2025" },
  ],
}) {
  const GUINDA = "#4b0f0f";
  const GUINDA_LIGHT = "#5b1717";

  // Estado local para maqueta
  const [currentPeriod, setCurrentPeriod] = useState(currentPeriodProp);
  const [history, setHistory] = useState(historyProp);

  // Modal
  const [showModal, setShowModal] = useState(false);
  const [actionType, setActionType] = useState("cambiar"); // "cambiar" | "cerrar"
  const [newPeriod, setNewPeriod] = useState(currentPeriodProp);

  const tableHeadStyle = useMemo(
    () => ({
      background: GUINDA,
      color: "#fff",
      borderColor: GUINDA_LIGHT,
      verticalAlign: "middle",
    }),
    []
  );

  const openModal = () => {
    setActionType("cambiar");
    setNewPeriod(currentPeriod);
    setShowModal(true);
  };

  const closeModal = () => setShowModal(false);

  const formatearFechaCorta = (d = new Date()) => {
    // Ej: 15-Ago-2025 07:45
    const opts = { day: "2-digit", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit" };
    return d
      .toLocaleString("es-MX", opts)
      .replace(".", "") // algunos entornos ponen punto en el mes abreviado
      .replace(",", "");
  };

  const handleConfirm = () => {
    const ahora = formatearFechaCorta(new Date());
    if (actionType === "cerrar") {
      // Registra cierre del período actual
      setHistory((prev) => [
        {
          periodo: currentPeriod,
          accion: "Cierre",
          realizadoPor: "Tú",
          fechaHora: ahora,
        },
        ...prev,
      ]);
      // Si quisieras, aquí podrías mantener el período actual o limpiar/cambiar según negocio.
    } else {
      // Cambiar período: actualiza período y registra "Abierto" del nuevo
      setCurrentPeriod(newPeriod || currentPeriod);
      setHistory((prev) => [
        {
          periodo: newPeriod || currentPeriod,
          accion: "Abierto",
          realizadoPor: "Admin Tester",
          fechaHora: ahora,
        },
        ...prev,
      ]);
    }
    setShowModal(false);
  };

  const confirmDisabled = actionType === "cambiar" && !newPeriod?.trim();

  return (
    <section className="py-3 px-4">
      <Card className="border-0 shadow-sm rounded-4 overflow-hidden">
        {/* Encabezado con período actual */}
        <div>
          <div className="py-5 text-center">
            <div
              className="text-uppercase fw-semibold"
              style={{ color: "#6b6b6b", letterSpacing: ".06em" }}
            >
              Período
            </div>
            <div className="fw-bold" style={{ fontSize: 44, lineHeight: 1.1 }}>
              {currentPeriod}
            </div>
            <Button
              className="mt-3 px-4 py-2 rounded-3"
              style={{
                background: GUINDA,
                borderColor: GUINDA,
                boxShadow: "0 6px 0 rgba(0,0,0,.15)",
              }}
              onClick={openModal}
            >
              Cambiar / Cerrar Período
            </Button>
          </div>
        </div>

        {/* Tabla */}
        <div className="px-3 pb-3 pt-2 bg-white">
          <div className="rounded-3 overflow-hidden" style={{ border: "1px solid #eee" }}>
            <Table hover responsive className="mb-0 align-middle">
              <thead>
                <tr>
                  <th className="small fw-semibold ps-3" style={tableHeadStyle}>
                    Periodo
                  </th>
                  <th className="small fw-semibold" style={tableHeadStyle}>
                    Acción
                  </th>
                  <th className="small fw-semibold" style={tableHeadStyle}>
                    Realizado por
                  </th>
                  <th className="small fw-semibold pe-3 text-end" style={tableHeadStyle}>
                    Fecha y hora
                  </th>
                </tr>
              </thead>
              <tbody>
                {history.map((row, i) => (
                  <tr key={i}>
                    <td className="ps-3">{row.periodo}</td>
                    <td>{row.accion}</td>
                    <td>{row.realizadoPor}</td>
                    <td className="pe-3 text-end">{row.fechaHora}</td>
                  </tr>
                ))}
              </tbody>
            </Table>
          </div>
        </div>

        <div />
      </Card>

      {/* Modal Cambiar/Cerrar */}
      <Modal show={showModal} onHide={closeModal} centered>
        <Modal.Header closeButton style={{ borderBottom: "none" }}>
          <Modal.Title className="fw-bold">Cambiar / Cerrar Período</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <div className="mb-3">
            <div className="small text-muted">Período actual</div>
            <div className="fw-bold fs-5">{currentPeriod}</div>
          </div>

          <Form>
            <Form.Label className="fw-semibold mb-2">Acción</Form.Label>
            <div className="d-flex gap-3 mb-3">
              <Form.Check
                type="radio"
                id="rb-cambiar"
                name="accion"
                label="Cambiar período"
                value="cambiar"
                checked={actionType === "cambiar"}
                onChange={(e) => setActionType(e.target.value)}
              />
              <Form.Check
                type="radio"
                id="rb-cerrar"
                name="accion"
                label="Cerrar período actual"
                value="cerrar"
                checked={actionType === "cerrar"}
                onChange={(e) => setActionType(e.target.value)}
              />
            </div>

            {actionType === "cambiar" && (
              <Form.Group className="mb-2">
                <Form.Label className="fw-semibold">Nuevo período</Form.Label>
                <Form.Control
                  placeholder="Ej. 202516"
                  value={newPeriod}
                  onChange={(e) => setNewPeriod(e.target.value)}
                />
                <Form.Text className="text-muted">
                  Formato sugerido: AÑO(4) + QUINCENA(2)
                </Form.Text>
              </Form.Group>
            )}
          </Form>
        </Modal.Body>
        <Modal.Footer style={{ borderTop: "none" }}>
          <Button variant="light" onClick={closeModal}>
            Cancelar
          </Button>
          <Button
            onClick={handleConfirm}
            disabled={confirmDisabled}
            style={{ background: GUINDA, borderColor: GUINDA }}
          >
            Confirmar
          </Button>
        </Modal.Footer>
      </Modal>
    </section>
  );
}
