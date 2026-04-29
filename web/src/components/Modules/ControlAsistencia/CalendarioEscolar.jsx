import React, {
  createContext,
  useContext,
  useState,
  useMemo,
  useEffect,
  useCallback,
} from "react";
import { Button, Tooltip, OverlayTrigger } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import CalendarioService from "@services/control-asistencia/calendarioEscolar.service";
import FormDiaFestivo from "./Form";
import { FaPencilAlt, FaTrash } from "react-icons/fa";
import Swal from "sweetalert2";
import ModalCargaMasivaEventos from "./ModalCargaMasiva";

// ----------------- CONTEXT -----------------
const CalendarContext = createContext();
const useCalendar = () => useContext(CalendarContext);

function CalendarProvider({ children }) {
  const [todosLosEventos, setTodosLosEventos] = useState([]);
  const [eventos, setEventos] = useState([]);
  const [periodoActivo, setPeriodoActivo] = useState("2025-2026");
  const [periodosDisponibles, setPeriodosDisponibles] = useState([
    "2025-2026",
    "2024-2025",
  ]);

  const fetchEventos = useCallback(async () => {
    try {
      const diasFestivos = await CalendarioService.getDiasFestivos();
      if (diasFestivos && Array.isArray(diasFestivos)) {
        const eventosTransformados = diasFestivos
          .map((dia) => {
            const startDateString = dia.fecha || dia.fechaInicio;
            if (!startDateString) return null;
            const startDate = startDateString.substring(0, 10);
            const endDate = dia.fechaFin ? dia.fechaFin.substring(0, 10) : null;

            const eventoBase = {
              id: dia.id,
              title: dia.nombre,
              label: "Día Festivo",
              color: dia.color || "#d90429",
              date: startDate,
            };

            if (endDate && startDate !== endDate) {
              eventoBase.range = { start: startDate, end: endDate };
            }

            return eventoBase;
          })
          .filter(Boolean);

        setTodosLosEventos(eventosTransformados);
      }
    } catch (error) {
      console.error("Error al cargar los eventos:", error);
      Swal.fire("Error", "No se pudieron cargar los datos del calendario.", "error");
    }
  }, []);

  useEffect(() => {
    fetchEventos();
  }, [fetchEventos]);

  useEffect(() => {
    if (!periodoActivo) return;
    const [anio_inicio, anio_fin] = periodoActivo.split("-").map(Number);
    const inicioCiclo = new Date(`${anio_inicio}-08-01`);
    const finCiclo = new Date(`${anio_fin}-07-31`);

    const eventosFiltrados = todosLosEventos.filter((evento) => {
      const fechaInicioEvento = new Date(evento.date + "T00:00:00");
      const fechaFinEvento = evento.range
        ? new Date(evento.range.end + "T00:00:00")
        : fechaInicioEvento;
      return fechaInicioEvento <= finCiclo && fechaFinEvento >= inicioCiclo;
    });

    setEventos(eventosFiltrados);
  }, [periodoActivo, todosLosEventos]);

  const value = {
    eventos,
    refreshEventos: fetchEventos,
    periodoActivo,
    setPeriodoActivo,
    periodosDisponibles,
  };

  return <CalendarContext.Provider value={value}>{children}</CalendarContext.Provider>;
}

function MiniCalendario({ mes, anio }) {
  const { eventos } = useCalendar();
  const diasDelMes = new Date(anio, mes + 1, 0).getDate();
  const primerDia = new Date(anio, mes, 1).getDay();
  const celdas = Array.from({ length: primerDia }, () => null).concat(
    [...Array(diasDelMes).keys()].map((n) => n + 1)
  );
  const getFecha = (dia) =>
    `${anio}-${(mes + 1).toString().padStart(2, "0")}-${dia.toString().padStart(2, "0")}`;

  const getEstiloEvento = (fecha) => {
    const evento = eventos.find((e) => {
      if (e.range) return fecha >= e.range.start && fecha <= e.range.end;
      else return e.date === fecha;
    });

    if (!evento) return { border: "1px solid #dee2e6" };

    return {
      backgroundColor: evento.color || "#6c757d",
      color: "white",
      fontWeight: "bold",
      border: "1px solid white",
      borderRadius: "4px",
    };
  };

  // ===== TOOL TIP: obtener todos los eventos de una fecha =====
  const getEventosDelDia = (fecha) => {
    if (!fecha) return [];
    return eventos.filter((e) =>
      e.range ? fecha >= e.range.start && fecha <= e.range.end : e.date === fecha
    );
  };
  // ===== FIN TOOL TIP =====

  return (
    <table
      className="table text-center small"
      style={{ marginBottom: 0, borderCollapse: "separate", borderSpacing: "2px" }}
    >
      <thead>
        <tr>{["D", "L", "M", "M", "J", "V", "S"].map((d) => <th key={d}>{d}</th>)}</tr>
      </thead>
      <tbody>
        {Array.from({ length: Math.ceil(celdas.length / 7) }).map((_, row) => (
          <tr key={row}>
            {celdas.slice(row * 7, row * 7 + 7).map((dia, idx) => {
              const fecha = dia ? getFecha(dia) : null;

              const eventosDelDia = fecha ? getEventosDelDia(fecha) : [];
              const overlay =
                eventosDelDia.length > 0 ? (
                  <Tooltip id={`tt-${fecha}`}>
                    <div className="text-start">
                      {eventosDelDia.map((e) => (
                        <div
                          key={`${e.id}-${fecha}`}
                          style={{ display: "flex", alignItems: "center", gap: 8 }}
                        >
                          <span
                            style={{
                              width: 10,
                              height: 10,
                              borderRadius: "50%",
                              background: e.color || "#6c757d",
                              display: "inline-block",
                            }}
                          />
                          {e.title}
                        </div>
                      ))}
                    </div>
                  </Tooltip>
                ) : null;

              const cell = (
                <td
                  key={idx}
                  style={{
                    width: 32,
                    height: 32,
                    padding: 4,
                    fontSize: 12,
                    verticalAlign: "middle",
                    ...(fecha ? getEstiloEvento(fecha) : { border: "none" }),
                  }}
                >
                  {dia || ""}
                </td>
              );

              if (overlay) {
                return (
                  <OverlayTrigger key={`${idx}-ot`} placement="top" overlay={overlay} delay={{ show: 200, hide: 100 }}>
                    {cell}
                  </OverlayTrigger>
                );
              }

              return cell;
            })}
          </tr>
        ))}
      </tbody>
    </table>
  );
}

const MESES_ESCOLARES = [
  { mes: "Agosto", mesIndex: 7 },
  { mes: "Septiembre", mesIndex: 8 },
  { mes: "Octubre", mesIndex: 9 },
  { mes: "Noviembre", mesIndex: 10 },
  { mes: "Diciembre", mesIndex: 11 },
  { mes: "Enero", mesIndex: 0 },
  { mes: "Febrero", mesIndex: 1 },
  { mes: "Marzo", mesIndex: 2 },
  { mes: "Abril", mesIndex: 3 },
  { mes: "Mayo", mesIndex: 4 },
  { mes: "Junio", mesIndex: 5 },
  { mes: "Julio", mesIndex: 6 },
];

function CalendarioView() {
  const { eventos, refreshEventos, periodoActivo, setPeriodoActivo, periodosDisponibles } =
    useCalendar();
  const [showForm, setShowForm] = useState(false);
  const [eventoSeleccionado, setEventoSeleccionado] = useState(null);

  // ===== EDITAR GRUPO (por título) =====
  const [segmentosIniciales, setSegmentosIniciales] = useState([]);
  const [editarGrupo, setEditarGrupo] = useState(false);
  // ===== FIN EDITAR GRUPO =====

  const [showCargaMasiva, setShowCargaMasiva] = useState(false);

  const cicloEscolarMeses = useMemo(() => {
    if (!periodoActivo) return [];
    const [anio_inicio, anio_fin] = periodoActivo.split("-").map(Number);
    return MESES_ESCOLARES.map((m) => ({ ...m, anio: m.mesIndex >= 7 ? anio_inicio : anio_fin }));
  }, [periodoActivo]);

  // ⚠️ Ya no usamos este editar directo
  const handleEditar = (evento) => {
    setEventoSeleccionado(evento);
    setEditarGrupo(false);
    setSegmentosIniciales([]);
    setShowForm(true);
  };

  // ✅ Editar por TÍTULO: recolecta todas las fechas/rangos con ese título y las manda al modal
  const handleEditarPorTitulo = (titulo) => {
    const key = (titulo || "").trim().toLowerCase();
    const grupo = eventos.filter(
      (ev) => (ev.title || "").trim().toLowerCase() === key
    );

    if (grupo.length === 0) return;

    // Tomamos color del primero; puedes cambiar a una lógica de mayoría si quieres
    const color = grupo[0].color || "#d90429";

    // Para mostrar datos básicos arriba del modal (nombre/color) usamos el primero
    setEventoSeleccionado({ ...grupo[0], color });

    // Convertimos a segmentos
    const segs = grupo.map((ev) => ({
      id: ev.id,
      fecha: ev.date,
      fechaFin: ev.range ? ev.range.end : null,
      color: ev.color || color,
    }));

    setSegmentosIniciales(segs);
    setEditarGrupo(true);
    setShowForm(true);
  };

  const handleAgregar = () => {
    setEventoSeleccionado(null);
    setEditarGrupo(false);
    setSegmentosIniciales([]);
    setShowForm(true);
  };

  const handleSaveSuccess = () => {
    refreshEventos();
  };

  const handleEliminar = (evento) => {
    Swal.fire({
      title: "¿Estás seguro?",
      text: `No podrás revertir la eliminación de "${evento.title}".`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, ¡eliminar!",
      cancelButtonText: "Cancelar",
    }).then(async (result) => {
      if (result.isConfirmed) {
        try {
          await CalendarioService.deleteDiaFestivo(evento.id);
          Swal.fire("¡Eliminado!", "El evento ha sido eliminado.", "success");
          refreshEventos();
        } catch (error) {
          Swal.fire("Error", "No se pudo eliminar el evento.", "error");
        }
      }
    });
  };

  const eventosOrdenados = useMemo(() => {
    if (!eventos) return [];
    return [...eventos].sort((a, b) => new Date(a.date) - new Date(b.date));
  }, [eventos]);

  // DEDUP por título
  const eventosUnicosPorTitulo = useMemo(() => {
    const vistos = new Set();
    return eventosOrdenados.filter((ev) => {
      const key = (ev.title || "").trim().toLowerCase();
      if (vistos.has(key)) return false;
      vistos.add(key);
      return true;
    });
  }, [eventosOrdenados]);

  const renderTooltip = (props, text) => (
    <Tooltip id="button-tooltip" {...props}>
      {text}
    </Tooltip>
  );

  return (
    <>
      <div className="container-fluid p-4 bg-light">
        <div className="d-flex flex-lg-row flex-column-reverse gap-3">
          <div className="flex-grow-1">
            <div className="row g-3">
              {cicloEscolarMeses.map(({ mes, anio, mesIndex }) => (
                <div className="col-12 col-md-6 col-lg-4 h-100" key={`${mes}-${anio}`}>
                  <Card title={`${mes} ${anio}`} className="h-100">
                    <div className="p-2" style={{ minHeight: "240px" }}>
                      <MiniCalendario mes={mesIndex} anio={anio} />
                    </div>
                  </Card>
                </div>
              ))}
            </div>
          </div>

          <div className="w-100" style={{ maxWidth: "100%" }}>
            <Card title="Resumen del Ciclo" className="w-100">
              <div className="p-3">
                <div className="mb-3">
                  <label htmlFor="periodo-select" className="form-label fw-bold">
                    Ciclo Escolar
                  </label>
                  <select
                    id="periodo-select"
                    className="form-select"
                    value={periodoActivo}
                    onChange={(e) => setPeriodoActivo(e.target.value)}
                  >
                    {periodosDisponibles.map((p) => (
                      <option key={p} value={p}>
                        {p}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="d-grid gap-2 mb-3">
                  <Button variant="primary" onClick={handleAgregar}>
                    Agregar Evento
                  </Button>
                  <Button variant="outline-secondary" onClick={() => setShowCargaMasiva(true)}>
                    Carga Masiva
                  </Button>
                </div>

                <hr />
                <h6 className="fw-bold">Acotaciones</h6>
                <ul
                  className="list-unstyled"
                  style={{ maxHeight: "350px", overflowY: "auto", paddingRight: "10px" }}
                >
                  {eventosUnicosPorTitulo.map((evento) => (
                    <li
                      className="mb-2 d-flex justify-content-between align-items-center"
                      key={`${evento.title}`}
                    >
                      <div className="d-flex align-items-center">
                        <span
                          className="me-2"
                          style={{
                            backgroundColor: evento.color,
                            width: "12px",
                            height: "12px",
                            borderRadius: "50%",
                            display: "inline-block",
                          }}
                        />
                        <span className="small">{evento.title}</span>
                      </div>
                      <div className="d-flex align-items-center">
                        <OverlayTrigger
                          placement="top"
                          delay={{ show: 250, hide: 400 }}
                          overlay={(props) => renderTooltip(props, "Editar")}
                        >
                          {/* 👇 Al editar, abrimos por TÍTULO con todos sus segmentos */}
                          <Button
                            variant="link"
                            size="sm"
                            className="text-secondary p-1"
                            onClick={() => handleEditarPorTitulo(evento.title)}
                          >
                            <FaPencilAlt />
                          </Button>
                        </OverlayTrigger>
                        <OverlayTrigger
                          placement="top"
                          delay={{ show: 250, hide: 400 }}
                          overlay={(props) => renderTooltip(props, "Eliminar (uno)")}
                        >
                          <Button
                            variant="link"
                            size="sm"
                            className="text-danger p-1 ms-2"
                            onClick={() => handleEliminar(evento)}
                          >
                            <FaTrash />
                          </Button>
                        </OverlayTrigger>
                      </div>
                    </li>
                  ))}
                </ul>
              </div>
            </Card>
          </div>
        </div>
      </div>

      <FormDiaFestivo
        show={showForm}
        onHide={() => setShowForm(false)}
        onSaveSuccess={handleSaveSuccess}
        eventoAEditar={eventoSeleccionado}
        // ===== EDITAR GRUPO (por título) =====
        editarGrupo={editarGrupo}
        segmentosIniciales={segmentosIniciales}
        // ===== FIN EDITAR GRUPO =====
      />

      <ModalCargaMasivaEventos
        show={showCargaMasiva}
        onClose={() => setShowCargaMasiva(false)}
        onSaveSuccess={() => {
          setShowCargaMasiva(false);
          refreshEventos();
        }}
      />
    </>
  );
}

export default function CalendarioEscolar() {
  return (
    <CalendarProvider>
      <CalendarioView />
    </CalendarProvider>
  );
}
