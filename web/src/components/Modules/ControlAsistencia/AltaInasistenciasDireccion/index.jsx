import { useState } from "react";
import { Container, Row, Col } from "react-bootstrap";
import Opciones from "./Opciones";
import DetallesCentroDeTrabajo from "./DetallesCentroDeTrabajo";
import TablaEmpleados from "./TablaEmpleados";
import ModalAltaInasistencias from "./ModalAltaInasistencias";

export default function AltaInasistenciasDireccion() {
  const [query, setQuery] = useState("");
  const [empleadoQuery, setEmpleadoQuery] = useState("");
  const [currentCCT, setCurrentCCT] = useState(null);
  const [showModal, setShowModal] = useState(false);
  const [currentEmpleado, setCurrentEmpleado] = useState(null);
  const [hideOptionsCol, setHideOptionsCol] = useState(false);

  // 🔹 Periodo actual (puedes hacerlo dinámico más adelante si viene del backend)
  const periodoActual = "202515";

  return (
    <Container fluid className="py-4">
      {/* ---------- Encabezado de Período ---------- */}
      <div
        className="d-flex flex-column mb-4"
        style={{
          fontFamily: "Inter, sans-serif",
        }}
      >
        <span
          style={{
            fontSize: "0.9rem",
            letterSpacing: "1px",
            color: "#6c757d", // gris elegante
            textTransform: "uppercase",
            fontWeight: "500",
          }}
        >
          Período
        </span>
        <span
          style={{
            fontSize: "2rem",
            fontWeight: "700",
            color: "#1c1c1c", // negro elegante
            lineHeight: "1",
          }}
        >
          {periodoActual}
        </span>
      </div>

      {/* ---------- Contenido principal ---------- */}
      <Row className="justify-content-center">
        <Col>
          <Row className="g-3 align-items-stretch">
            {/* Columna izquierda (Opciones) */}
            {!hideOptionsCol && (
              <Col lg={5}>
                <Opciones
                  query={query}
                  setQuery={setQuery}
                  setCurrentCCT={(val) => {
                    setCurrentCCT(val);
                    if (!val) setHideOptionsCol(false);
                  }}
                  currentCCT={currentCCT}
                  empleadoQuery={empleadoQuery}
                  setEmpleadoQuery={setEmpleadoQuery}
                  onHide={() => setHideOptionsCol(true)} // 👈 al seleccionar CCT se oculta columna
                />
              </Col>
            )}

            {/* Columna derecha (DetallesCentroDeTrabajo) */}
            <Col lg={hideOptionsCol ? 12 : 7}>
              {currentCCT && (
                <DetallesCentroDeTrabajo
                  currentCCT={currentCCT}
                  setCurrentCCT={(val) => {
                    setCurrentCCT(val);
                    if (!val) setHideOptionsCol(false);
                  }}
                />
              )}
            </Col>
          </Row>

          {/* ---------- Tabla de Empleados ---------- */}
          {currentCCT && (
            <TablaEmpleados
              currentCCT={currentCCT}
              setCurrentEmpleado={(emp) => {
                setCurrentEmpleado(emp);
                setShowModal(true);
                setHideOptionsCol(true); // al abrir modal, se expande también
              }}
              setShowModal={setShowModal}
              empleadoQuery={empleadoQuery}
            />
          )}
        </Col>
      </Row>

      {/* ---------- Modal de Alta de Inasistencias ---------- */}
      <ModalAltaInasistencias
        show={showModal}
        setShow={setShowModal}
        currentEmpleado={currentEmpleado}
        setCurrentEmpleado={setCurrentEmpleado}
      />
    </Container>
  );
}
