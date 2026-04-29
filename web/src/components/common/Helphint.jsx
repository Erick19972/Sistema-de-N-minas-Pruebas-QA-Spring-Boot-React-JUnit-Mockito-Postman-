import { useId, useMemo, useState } from "react";
import { OverlayTrigger, Popover, Modal, Button } from "react-bootstrap";

/**
 * HelpHint — componente de ayuda reutilizable para SIAPSEZ
 *
 * Props principales:
 * - title:        string | ReactNode     → Título del contenido de ayuda.
 * - children:     ReactNode              → Contenido (texto, listas, imágenes, etc.).
 * - mode:         "popover" | "modal"    → Cómo se muestra la ayuda (default: "popover").
 * - trigger:      "click" | "hover"      → Disparador para popover (default: "click").
 * - placement:    bootstrap placement    → "top" | "bottom" | "left" | "right" | ... (default: "right").
 * - icon:         "question" | "info"    → Ícono del botón (default: "question").
 * - label:        string                 → Texto accesible/tooltip del botón (default: "Ayuda").
 * - btnText:      string                 → Si quieres botón con texto (p. ej. "Ayuda").
 * - size:         "sm" | "md" | "lg"     → Tamaño visual del botón (default: "md").
 * - variant:      "guinda" | "outline"   → Estilo de botón (default: "guinda").
 * - floating:     boolean                → Posición fija abajo/derecha (default: false).
 * - offset:       { bottom, right }      → Ajuste de posición cuando floating = true.
 * - learnMore:    { label, href }        → Enlace opcional “Saber más”.
 * - onOpen:       () => void             → Callback al abrir (modal o popover).
 * - onClose:      () => void             → Callback al cerrar (modal o popover).
 *
 * Notas:
 * - En "modal" se usa <Modal> de react-bootstrap con botón Cerrar.
 * - En "popover" se usa <OverlayTrigger>/<Popover>. Puedes usar trigger="hover" o "click".
 * - Sin dependencias extra de íconos: SVG inline.
 * - Colores SIAPSEZ via CSS vars (con fallback).
 */

export default function HelpHint({
  title = "Ayuda",
  children = null,
  mode = "popover",
  trigger = "click", // "hover" | "click"
  placement = "right",
  icon = "question", // "info"
  label = "Ayuda",
  btnText, // si lo envías, el botón muestra texto + icono
  size = "md",
  variant = "guinda", // "guinda" | "outline"
  floating = false,
  offset = { bottom: 24, right: 24 },
  learnMore, // { label, href }
  onOpen,
  onClose,
}) {
  const [showModal, setShowModal] = useState(false);
  const id = useId();

  const sz = size === "sm" ? 28 : size === "lg" ? 44 : 36;

  const classBtnBase =
    "d-inline-flex align-items-center justify-content-center rounded-pill fw-semibold";
  const classBtnVariant =
    variant === "outline"
      ? "bg-transparent border border-2"
      : "text-white border-0";
  const classBtnPadding = btnText
    ? "px-3 py-2"
    : "p-0";
  const classFloating = floating
    ? "position-fixed"
    : "";

  const styles = {
    button: {
      width: btnText ? "auto" : sz,
      height: btnText ? "auto" : sz,
      gap: btnText ? 8 : 0,
      ...(floating && {
        bottom: offset.bottom ?? 24,
        right: offset.right ?? 24,
        zIndex: 1050,
      }),
      background:
        variant === "outline"
          ? "transparent"
          : "var(--siapsez-guinda, #4b0f0f)",
      color:
        variant === "outline"
          ? "var(--siapsez-guinda, #4b0f0f)"
          : "#fff",
      borderColor: "var(--siapsez-guinda, #4b0f0f)",
      boxShadow: "0 2px 10px rgba(0,0,0,.12)",
    },
    buttonHover: {
      background:
        variant === "outline"
          ? "rgba(75,15,15,.08)"
          : "var(--siapsez-guinda-600, #5b1717)",
    },
    icon: { display: "block", width: btnText ? 18 : sz * 0.55, height: "auto" },
  };

  const Icon = useMemo(() => {
    if (icon === "info") {
      return (
        <svg viewBox="0 0 24 24" style={styles.icon} aria-hidden="true">
          <circle cx="12" cy="12" r="10" fill="currentColor" opacity=".12" />
          <path d="M12 17v-6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
          <circle cx="12" cy="8" r="1.5" fill="currentColor" />
        </svg>
      );
    }
    // question (default)
    return (
      <svg viewBox="0 0 24 24" style={styles.icon} aria-hidden="true">
        <circle cx="12" cy="12" r="10" fill="currentColor" opacity=".12" />
        <path
          d="M9.5 9a2.5 2.5 0 1 1 3.9 2.05c-.8.53-1.4 1.03-1.4 1.95M12 17.25h.01"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          fill="none"
        />
      </svg>
    );
  }, [icon]);

  const Btn = (
    <button
      type="button"
      aria-label={label}
      className={`${classBtnBase} ${classBtnVariant} ${classBtnPadding} ${classFloating}`}
      style={styles.button}
      onMouseEnter={mode === "popover" && trigger === "hover" ? onOpen : undefined}
      onFocus={mode === "popover" && trigger === "hover" ? onOpen : undefined}
      onClick={() => {
        if (mode === "modal") {
          onOpen && onOpen();
          setShowModal(true);
        }
      }}
      onKeyDown={(e) => {
        if (mode === "modal" && (e.key === "Enter" || e.key === " ")) {
          e.preventDefault();
          onOpen && onOpen();
          setShowModal(true);
        }
      }}
      onMouseOver={(e) => {
        // efecto hover simple sin CSS module
        e.currentTarget.style.background =
          styles.buttonHover.background;
      }}
      onMouseOut={(e) => {
        e.currentTarget.style.background = styles.button.background;
      }}
    >
      {Icon}
      {btnText && <span>{btnText}</span>}
    </button>
  );

  if (mode === "modal") {
    return (
      <>
        {Btn}
        <Modal
          show={showModal}
          onHide={() => {
            setShowModal(false);
            onClose && onClose();
          }}
          centered
          aria-labelledby={`help-hint-${id}-title`}
        >
          <Modal.Header closeButton className="border-0">
            <Modal.Title id={`help-hint-${id}-title`} className="fw-semibold">
              {title}
            </Modal.Title>
          </Modal.Header>
          <Modal.Body className="pt-0">
            {children}
            {learnMore?.href && (
              <div className="mt-3">
                <a
                  href={learnMore.href}
                  target="_blank"
                  rel="noreferrer"
                  className="text-decoration-none"
                  style={{ color: "var(--siapsez-guinda, #4b0f0f)" }}
                >
                  {learnMore.label || "Saber más"}
                </a>
              </div>
            )}
          </Modal.Body>
          <Modal.Footer className="border-0">
            <Button
              variant="outline-secondary"
              onClick={() => {
                setShowModal(false);
                onClose && onClose();
              }}
            >
              Cerrar
            </Button>
            <Button
              style={{
                background: "var(--siapsez-guinda, #4b0f0f)",
                borderColor: "var(--siapsez-guinda, #4b0f0f)",
              }}
              onClick={() => {
                setShowModal(false);
                onClose && onClose();
              }}
            >
              Entendido
            </Button>
          </Modal.Footer>
        </Modal>
      </>
    );
  }

  // POP Over
  const pop = (
    <Popover id={`help-hint-popover-${id}`}>
      {title && (
        <Popover.Header as="h3" className="fw-semibold">
          {title}
        </Popover.Header>
      )}
      <Popover.Body>
        {children}
        {learnMore?.href && (
          <div className="mt-2">
            <a
              href={learnMore.href}
              target="_blank"
              rel="noreferrer"
              className="text-decoration-none"
              style={{ color: "var(--siapsez-guinda, #4b0f0f)" }}
            >
              {learnMore.label || "Saber más"}
            </a>
          </div>
        )}
      </Popover.Body>
    </Popover>
  );

  return (
    <OverlayTrigger
      placement={placement}
      trigger={trigger === "hover" ? ["hover", "focus"] : ["click"]}
      overlay={pop}
      onToggle={(next) => {
        if (next) onOpen && onOpen();
        else onClose && onClose();
      }}
      rootClose
    >
      {Btn}
    </OverlayTrigger>
  );
}
