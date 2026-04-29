import { useState, useEffect } from "react";
import { Modal, Button, Form, InputGroup, Collapse } from "react-bootstrap";
import CalendarioService from "@services/control-asistencia/calendarioEscolar.service";
import Swal from "sweetalert2";

const FormDiaFestivo = ({
  show,
  onHide,
  onSaveSuccess,
  eventoAEditar,
  editarGrupo = false,
  segmentosIniciales = [],
}) => {
  const [nombre, setNombre] = useState("");
  const [error, setError] = useState("");
  const [isSaving, setIsSaving] = useState(false);
  const [tipoEvento, setTipoEvento] = useState("unico");
  const [fecha, setFecha] = useState("");
  const [fechaInicio, setFechaInicio] = useState("");
  const [fechaFin, setFechaFin] = useState("");
  const [color, setColor] = useState("#d90429");

  // selección múltiple
  const [multiEnabled, setMultiEnabled] = useState(false);
  const [segmentos, setSegmentos] = useState([]); // {id?, fecha, fechaFin}

  useEffect(() => {
    if (!show) return;

    if (editarGrupo && segmentosIniciales.length > 0) {
      setNombre((eventoAEditar?.title || "").toString());
      setColor(eventoAEditar?.color || "#d90429");
      setTipoEvento("unico"); // por defecto, puedes alternar a rango
      setFecha("");
      setFechaInicio("");
      setFechaFin("");
      setMultiEnabled(true);
      setSegmentos(
        segmentosIniciales.map((s) => ({
          id: s.id,
          fecha: s.fecha,
          fechaFin: s.fechaFin ?? null,
        }))
      );
      setError("");
      return;
    }

    if (eventoAEditar) {
      setNombre(eventoAEditar.title);
      setColor(eventoAEditar.color || "#d90429");

      if (eventoAEditar.range) {
        setTipoEvento("rango");
        setFechaInicio(eventoAEditar.range.start);
        setFechaFin(eventoAEditar.range.end);
        setFecha("");
      } else {
        setTipoEvento("unico");
        setFecha(eventoAEditar.date);
        setFechaInicio("");
        setFechaFin("");
      }
      setMultiEnabled(false);
      setSegmentos([]);
      setError("");
    } else {
      setNombre("");
      setFecha("");
      setFechaInicio("");
      setFechaFin("");
      setTipoEvento("unico");
      setColor("#d90429");
      setMultiEnabled(false);
      setSegmentos([]);
      setError("");
    }
  }, [show, editarGrupo, segmentosIniciales, eventoAEditar]);

  const agregarSegmento = () => {
    if (tipoEvento === "unico") {
      if (!fecha) return setError("Selecciona una fecha para agregar a la lista.");
      const nuevo = { fecha, fechaFin: null };
      if (segmentos.some((s) => s.fecha === fecha && s.fechaFin === null)) {
        return setError("Esa fecha ya está en la lista.");
      }
      setSegmentos((prev) => [...prev, nuevo]);
      setError("");
      Swal.fire("Agregado", `Fecha: ${fecha}`, "success");
    } else {
      if (!fechaInicio || !fechaFin) return setError("Selecciona inicio y fin para el rango.");
      if (fechaInicio > fechaFin) return setError("El inicio no puede ser posterior al fin.");
      const nuevo = { fecha: fechaInicio, fechaFin };
      if (segmentos.some((s) => s.fecha === fechaInicio && s.fechaFin === fechaFin)) {
        return setError("Ese rango ya está en la lista.");
      }
      setSegmentos((prev) => [...prev, nuevo]);
      setError("");
      Swal.fire("Agregado", `Rango: ${fechaInicio} → ${fechaFin}`, "success");
    }
  };

  const quitarSegmento = (idx) => setSegmentos((prev) => prev.filter((_, i) => i !== idx));
  const limpiarLista = () => setSegmentos([]);

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (!nombre || !color) return setError("Por favor, completa todos los campos.");

    if (editarGrupo) {
      setError("");
      setIsSaving(true);
      try {
        // borrar originales
        for (const s of segmentosIniciales) {
          if (s.id) {
            try {
              await CalendarioService.deleteDiaFestivo(s.id);
            } catch (e) {
              console.warn("No se pudo borrar un segmento:", s.id, e);
            }
          }
        }
        // crear nuevos (si lista vacía, solo quedan borrados)
        for (const seg of segmentos) {
          const payloadItem = {
            nombre,
            fecha: seg.fecha,
            fechaFin: seg.fechaFin,
            color,
            periodo: new Date(seg.fecha).getFullYear(),
          };
          await CalendarioService.createDiaFestivo(payloadItem);
        }

        await Swal.fire("¡Guardado!", "Se actualizaron las fechas del evento.", "success");
        onSaveSuccess();
        onHide();
      } catch (err) {
        console.error("Error al actualizar el grupo:", err);
        setError("No se pudieron actualizar todas las fechas. Intenta de nuevo.");
        Swal.fire("Error", "No se pudieron actualizar todas las fechas.", "error");
      } finally {
        setIsSaving(false);
      }
      return;
    }

    // Agregar múltiple (no edición)
    const esEdicion = Boolean(eventoAEditar);
    if (!esEdicion && multiEnabled && segmentos.length > 0) {
      setError("");
      setIsSaving(true);
      try {
        for (const seg of segmentos) {
          const payloadItem = {
            nombre,
            fecha: seg.fecha,
            fechaFin: seg.fechaFin,
            color,
            periodo: new Date(seg.fecha).getFullYear(),
          };
          await CalendarioService.createDiaFestivo(payloadItem);
        }
        await Swal.fire("¡Guardado!", "Se crearon todos los eventos.", "success");
        onSaveSuccess();
        onHide();
      } catch (err) {
        console.error("Error al crear eventos:", err);
        setError("No se pudieron guardar todos los eventos. Inténtalo de nuevo.");
        Swal.fire("Error", "No se pudieron guardar todos los eventos.", "error");
      } finally {
        setIsSaving(false);
      }
      return;
    }

    // Flujo original single
    if (
      (tipoEvento === "unico" && !fecha) ||
      (tipoEvento === "rango" && (!fechaInicio || !fechaFin))
    ) {
      return setError("Por favor, completa todos los campos.");
    }
    if (tipoEvento === "rango" && fechaInicio > fechaFin) {
      return setError("La fecha de inicio no puede ser posterior a la fecha de fin.");
    }

    setError("");
    setIsSaving(true);
    const payload = {
      nombre: nombre,
      fecha: tipoEvento === "unico" ? fecha : fechaInicio,
      fechaFin: tipoEvento === "unico" ? null : fechaFin,
      color: color,
      periodo: new Date(tipoEvento === "unico" ? fecha : fechaInicio).getFullYear(),
    };

    try {
      let responseMessage = "";
      if (eventoAEditar) {
        await CalendarioService.updateDiaFestivo(eventoAEditar.id, payload);
        responseMessage = "El evento se ha actualizado exitosamente.";
      } else {
        await CalendarioService.createDiaFestivo(payload);
        responseMessage = "El evento se ha creado exitosamente.";
      }
      Swal.fire({
        title: "¡Guardado!",
        text: responseMessage,
        icon: "success",
        confirmButtonColor: "#3085d6",
      }).then(() => {
        onSaveSuccess();
        onHide();
      });
    } catch (err) {
      console.error("Error al guardar:", err);
      setError("No se pudo guardar el evento. Inténtalo de nuevo.");
      Swal.fire({ title: "Error", text: "No se pudo guardar el evento.", icon: "error" });
    } finally {
      setIsSaving(false);
    }
  };

  const handleClose = () => onHide();

  return (
    <Modal show={show} onHide={handleClose} centered size="lg">
      <Modal.Header closeButton>
        <Modal.Title>{eventoAEditar ? "Editar Evento" : "Agregar Nuevo Evento"}</Modal.Title>
      </Modal.Header>
      {/* 🔧 Anti-jump: mantener alto del body y scroll estable */}
      <Modal.Body style={{ minHeight: 520, overflowY: "auto", scrollbarGutter: "stable both-edges" }}>
        <Form onSubmit={handleSubmit}>
          <Form.Group className="mb-3" controlId="formNombre">
            <Form.Label>Nombre del evento</Form.Label>
            <Form.Control
              type="text"
              placeholder="Ej: Aniversario de la Revolución"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              required
            />
          </Form.Group>

          <Form.Group className="mb-2">
            <Form.Label>Tipo de evento</Form.Label>
            <div>
              <Form.Check
                inline
                type="radio"
                label="Un solo día"
                name="tipoEvento"
                id="tipoUnico"
                checked={tipoEvento === "unico"}
                onChange={() => setTipoEvento("unico")}
              />
              <Form.Check
                inline
                type="radio"
                label="Varios días"
                name="tipoEvento"
                id="tipoRango"
                checked={tipoEvento === "rango"}
                onChange={() => setTipoEvento("rango")}
              />
            </div>
          </Form.Group>

          {!eventoAEditar ? (
            <Form.Group className="mb-3">
              <Form.Check
                type="switch"
                id="switch-multi"
                label="Añadir varios eventos"
                checked={multiEnabled}
                onChange={(e) => setMultiEnabled(e.target.checked)}
              />
            </Form.Group>
          ) : editarGrupo ? (
            <Form.Group className="mb-3">
              <Form.Check type="switch" id="switch-multi" label="Editar varias fechas del evento" checked readOnly />
            </Form.Group>
          ) : null}

          {tipoEvento === "unico" ? (
            <Form.Group className="mb-3" controlId="formFecha">
              <Form.Label>Fecha</Form.Label>
              <InputGroup>
                <Form.Control
                  type="date"
                  value={fecha}
                  onChange={(e) => setFecha(e.target.value)}
                  required={!editarGrupo}
                />
                {(!eventoAEditar && multiEnabled) || editarGrupo ? (
                  <Button
                    type="button"
                    variant="outline-primary"
                    onClick={agregarSegmento}
                    style={{ minWidth: 160 }}
                  >
                    Agregar a la lista
                  </Button>
                ) : (
                  <Button
                    type="button"
                    variant="outline-primary"
                    disabled
                    style={{ visibility: "hidden", minWidth: 160 }}
                  >
                    placeholder
                  </Button>
                )}
              </InputGroup>
            </Form.Group>
          ) : (
            <>
              <div className="row">
                <div className="col-md-6">
                  <Form.Group className="mb-3" controlId="formFechaInicio">
                    <Form.Label>Fecha de inicio</Form.Label>
                    <Form.Control
                      type="date"
                      value={fechaInicio}
                      onChange={(e) => setFechaInicio(e.target.value)}
                      required={!editarGrupo}
                    />
                  </Form.Group>
                </div>
                <div className="col-md-6">
                  <Form.Group className="mb-3" controlId="formFechaFin">
                    <Form.Label>Fecha de fin</Form.Label>
                    <Form.Control
                      type="date"
                      value={fechaFin}
                      onChange={(e) => setFechaFin(e.target.value)}
                      required={!editarGrupo}
                    />
                  </Form.Group>
                </div>
              </div>

              {((!eventoAEditar && multiEnabled) || editarGrupo) && (
                <div className="d-flex justify-content-end mb-3">
                  <Button type="button" variant="outline-primary" onClick={agregarSegmento}>
                    Agregar a la lista
                  </Button>
                </div>
              )}
            </>
          )}

          <Form.Group className="mb-3" controlId="formColor">
            <Form.Label>Color de la etiqueta</Form.Label>
            <Form.Control
              type="color"
              value={color}
              onChange={(e) => setColor(e.target.value)}
              title="Elige un color para el evento"
              required
            />
          </Form.Group>

          <Collapse in={((!eventoAEditar && multiEnabled) || editarGrupo)}>
            <div>
              {(segmentos.length > 0 || editarGrupo) && (
                <div className="mb-3">
                  <div className="d-flex justify-content-between align-items-center">
                    <strong>
                      {editarGrupo ? "Fechas del evento" : "Eventos en la lista"} ({segmentos.length})
                    </strong>
                    <Button size="sm" variant="outline-danger" onClick={limpiarLista} type="button">
                      Limpiar lista
                    </Button>
                  </div>

                  {/* 🔧 Anti-jump: contenedor con altura fija y gutter estable */}
                  <ul
                    className="mt-2 mb-0"
                    style={{
                      height: 180,                 // altura fija (antes solo maxHeight)
                      overflowY: "auto",
                      paddingRight: 8,            // evita que el contenido choque con el scroll
                      scrollbarGutter: "stable both-edges", // reserva ancho del scroll
                    }}
                  >
                    {segmentos.length === 0 ? (
                      // placeholder invisible para mantener alto sin saltos
                      <li style={{ visibility: "hidden" }}>placeholder</li>
                    ) : (
                      segmentos.map((s, i) => (
                        <li
                          key={`${s.id ?? "nuevo"}-${s.fecha}-${s.fechaFin ?? "x"}-${i}`}
                          className="d-flex justify-content-between align-items-center"
                          style={{ minHeight: 28 }} // 🔧 Anti-jump: alto mínimo por ítem
                        >
                          <span className="small">
                            {s.fechaFin ? `${s.fecha} → ${s.fechaFin}` : s.fecha}
                          </span>
                          <Button
                            size="sm"
                            variant="link"
                            onClick={() => quitarSegmento(i)}
                            style={{ minWidth: 56, textAlign: "right" }} // 🔧 Anti-jump: ancho fijo del botón
                          >
                            Quitar
                          </Button>
                        </li>
                      ))
                    )}
                  </ul>
                </div>
              )}
              <div className="alert alert-info py-2 mb-0">
                {editarGrupo
                  ? "Al guardar, se reemplazarán todas las fechas del evento por las que están en la lista (puede quedar vacío)."
                  : "Se guardará un evento por cada fecha o rango de la lista."}
              </div>
            </div>
          </Collapse>

          {error && <p className="text-danger small mt-2">{error}</p>}

          <div className="d-flex justify-content-end gap-2 mt-4">
            <Button variant="outline-secondary" onClick={onHide} type="button">
              Cancelar
            </Button>
            <Button variant="primary" type="submit" disabled={isSaving}>
              {isSaving ? "Guardando..." : "Guardar Evento"}
            </Button>
          </div>
        </Form>
      </Modal.Body>
    </Modal>
  );
};

export default FormDiaFestivo;
