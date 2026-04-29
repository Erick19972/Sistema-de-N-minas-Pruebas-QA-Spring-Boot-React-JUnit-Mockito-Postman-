import { useState } from "react";
import FullCalendar from "@fullcalendar/react";
import dayGridPlugin from "@fullcalendar/daygrid";
import esLocale from "@fullcalendar/core/locales/es";
import { format, parseISO, eachDayOfInterval } from "date-fns";
import { es } from "date-fns/locale";
import { Button, Modal } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";

const colores = {
  falta: "#e03b24",       
  retardoA: "#f400ff",     
  retardoB: "#ffcc00",    
  justificante: "#00cc66", 
  vacaciones: "#c19a6b",   
  descanso: "#d3d3f3"      
};

const incidenciasData = [
  { tipo: "ECONÓMICO", fechaSolicitud: "2025-07-09", periodoInicio: "2025-07-09", periodoFin: "2025-07-16", estado: "APROBADO", motivo: "Asuntos personales", observaciones: "Documentación completa" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-01", periodoInicio: "2025-07-01", periodoFin: "2025-07-05", estado: "PENDIENTE", motivo: "Capacitación profesional", observaciones: "En revisión" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-20", periodoInicio: "2025-07-20", periodoFin: "2025-07-22", estado: "INJUSTIFICADA", motivo: "Sin motivo", observaciones: "En revisión" },
  
  { tipo: "ECONÓMICO", fechaSolicitud: "2025-07-10", periodoInicio: "2025-07-10", periodoFin: "2025-07-10", estado: "PENDIENTE", motivo: "Permiso médico", observaciones: "Esperando confirmación" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-10", periodoInicio: "2025-07-10", periodoFin: "2025-07-10", estado: "APROBADO", motivo: "Visita a cliente", observaciones: "Viaje de negocios" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-10", periodoInicio: "2025-07-10", periodoFin: "2025-07-10", estado: "INJUSTIFICADA", motivo: "Problema personal", observaciones: "No se presentó documentación" },
  
  { tipo: "VACACIONES", fechaSolicitud: "2025-07-15", periodoInicio: "2025-07-15", periodoFin: "2025-07-15", estado: "APROBADO", motivo: "Día de descanso", observaciones: "Compensatorio" },
  { tipo: "RETARDO", fechaSolicitud: "2025-07-15", periodoInicio: "2025-07-15", periodoFin: "2025-07-15", estado: "PENDIENTE", motivo: "Tráfico intenso", observaciones: "Llegada 30 min tarde" },

  { tipo: "ECONÓMICO", fechaSolicitud: "2025-07-18", periodoInicio: "2025-07-18", periodoFin: "2025-07-18", estado: "APROBADO", motivo: "Pago de servicios", observaciones: "Factura adjunta" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-18", periodoInicio: "2025-07-18", periodoFin: "2025-07-18", estado: "INJUSTIFICADA", motivo: "Emergencia familiar", observaciones: "Aviso de última hora" },
  { tipo: "RETARDO", fechaSolicitud: "2025-07-18", periodoInicio: "2025-07-18", periodoFin: "2025-07-18", estado: "RETARDOA", motivo: "Cita personal", observaciones: "Llegada tarde por 1 hora" },

  { tipo: "VACACIONES", fechaSolicitud: "2025-07-28", periodoInicio: "2025-07-28", periodoFin: "2025-07-30", estado: "APROBADO", motivo: "Vacaciones anuales", observaciones: "Aprobadas por gerencia" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-29", periodoInicio: "2025-07-29", periodoFin: "2025-07-29", estado: "PENDIENTE", motivo: "Cita con el dentista", observaciones: "Requiere confirmación" },
  { tipo: "TEMPORAL", fechaSolicitud: "2025-07-22", periodoInicio: "2025-07-22", periodoFin: "2025-07-22", estado: "PENDIENTE", motivo: "Mantenimiento", observaciones: "Fuera de oficina" },
  
  { tipo: "VACACIONES", fechaSolicitud: "2025-07-23", periodoInicio: "2025-07-23", periodoFin: "2025-07-23", estado: "APROBADO", motivo: "Permiso personal", observaciones: "Día libre solicitado" },
  { tipo: "RETARDO", fechaSolicitud: "2025-07-23", periodoInicio: "2025-07-23", periodoFin: "2025-07-23", estado: "RETARDOA", motivo: "Cita médica", observaciones: "Llegada 45 min tarde" },
  { tipo: "RETARDO", fechaSolicitud: "2025-07-23", periodoInicio: "2025-07-23", periodoFin: "2025-07-23", estado: "RETARDOB", motivo: "Cita médica", observaciones: "Llegada 45 min tarde" }
];

function getGravedad(estado) {
  switch (estado) {
    case "RETARDOB": return 4;
    case "INJUSTIFICADA": return 4;
    case "RETARDOA": return 3;
    case "RETARDO": return 3;
    case "PENDIENTE": return 2;
    case "APROBADO": return 1;
    case "VACACIONES": return 0;
    case "DESCANSO": return -1;
    default: return -1;
  }
}

function getColorIncidenciaMasGrave(incidencias) {
  if (!incidencias || incidencias.length === 0) {
    return "#444";
  }

  let colorMasGrave = "#444";
  let gravedadMaxima = -2;

  incidencias.forEach(inc => {
    const gravedadActual = getGravedad(inc.estado);
    if (gravedadActual > gravedadMaxima) {
      gravedadMaxima = gravedadActual;
      colorMasGrave = getColor(inc.estado);
    }
  });

  return colorMasGrave;
}


function generarEventosIncidencias(year, month, data) {
  const eventos = [];
  const endMonth = new Date(year, month + 1, 0);
  const resumenPorDia = {};

  for (let day = 1; day <= endMonth.getDate(); day++) {
    const date = new Date(year, month, day);
    const isoDate = date.toISOString().split("T")[0];
    const dayOfWeek = date.getDay();

    resumenPorDia[isoDate] = [];

    if (dayOfWeek === 0 || dayOfWeek === 6) {
      eventos.push({
        title: "",
        start: isoDate,
        display: "background",
        backgroundColor: colores.descanso
      });
    }
  }

  data.forEach((inc) => {
    const start = parseISO(inc.periodoInicio);
    const end = parseISO(inc.periodoFin);
    eachDayOfInterval({ start, end }).forEach((day) => {
      const isoDate = day.toISOString().split("T")[0];
      const dayOfWeek = day.getDay();
      if (day.getMonth() === month && day.getFullYear() === year) {
        if (dayOfWeek !== 0 && dayOfWeek !== 6) {
          if (!resumenPorDia[isoDate]) {
            resumenPorDia[isoDate] = [];
          }
          resumenPorDia[isoDate].push(inc);
        }
      }
    });
  });

  Object.entries(resumenPorDia).forEach(([fecha, incidencias]) => {
    const date = parseISO(fecha);
    const dayOfWeek = date.getDay();

    if (incidencias.length > 0) {
      if (dayOfWeek !== 0 && dayOfWeek !== 6) {
        const backgroundColor = getColorIncidenciaMasGrave(incidencias);

        eventos.push({
          title: `${incidencias.length} incidencia${incidencias.length > 1 ? 's' : ''}`,
          start: fecha,
          backgroundColor: backgroundColor,
          textColor: "white",
          borderColor: "#000",
          extendedProps: { incidencias }
        });
      }
    }
  });

  return eventos;
}

export default function TarjetaChecadora() {
  const [show, setShow] = useState(false);
  const [currentDate, setCurrentDate] = useState(null);
  const [incidenciasDelDia, setIncidenciasDelDia] = useState([]);

  const handleShow = (info) => {
    const date = info.date || info.event.start;
    const formatted = format(date, "EEEE d 'de' MMMM", { locale: es });
    const clickedISO = format(date, "yyyy-MM-dd");
    const dayOfWeek = new Date(date).getDay();

    if ((dayOfWeek === 0 || dayOfWeek === 6) && !info.event?.extendedProps?.incidencias) {
      return; 
    }

    setCurrentDate(formatted);

    let incidencias = info.event?.extendedProps?.incidencias;
    if (!incidencias) {
      const clicked = parseISO(clickedISO);
      incidencias = incidenciasData.filter(inc => {
        const start = parseISO(inc.periodoInicio);
        const end = parseISO(inc.periodoFin);
        const incDayOfWeek = new Date(inc.periodoInicio).getDay(); 
        return clicked >= start && clicked <= end && incDayOfWeek !== 0 && incDayOfWeek !== 6;
      });
    }

    setIncidenciasDelDia(incidencias);
    setShow(true);
  };

  const eventos = generarEventosIncidencias(2025, 6, incidenciasData);

  return (
    <div id="MesCalendar">
      <Card title="Registrar Asistencias">
        <h6 className="mb-2 fw-bold">Incidencias:</h6>
        <Legend />

        <style>
          {`
            .fc-daygrid-day:hover, #MesCalendar .fc-day-today:hover {
              cursor: pointer;
              background-color: rgba(32, 141, 236, 0.18);
            }
            .fc-event {
              cursor: pointer;
              font-size: 0.75em;
              border-radius: 4px;
              padding: 2px 4px;
              margin-bottom: 2px;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
            }
            .fc-daygrid-day {
              background-color: transparent !important;
            }
            .fc-event-main-frame {
                border-color: transparent !important;
            }
          `}
        </style>

        <FullCalendar
          plugins={[dayGridPlugin]}
          initialView="dayGridMonth"
          locales={[esLocale]}
          locale="es"
          initialDate="2025-07-01"
          events={eventos}
          dayCellDidMount={(info) => {
            info.el.addEventListener("click", () => handleShow(info));
          }}
          eventClick={(info) => {
            handleShow(info);
          }}
        />

        <ModalAcciones
          show={show}
          onClose={() => setShow(false)}
          currentDate={currentDate}
          incidencias={incidenciasDelDia}
        />
      </Card>
    </div>
  );
}

function ModalAcciones({ show, onClose, currentDate, incidencias }) {
  return (
    <Modal show={show} onHide={onClose} size="lg" centered>
      <Modal.Header closeButton>
        <Modal.Title>{currentDate}</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        {incidencias.length > 0 ? (
          <div>
            {incidencias.map((inc, i) => (
              <div
                key={i}
                className="p-3 mb-3"
                style={{
                  borderLeft: `6px solid ${getColor(inc.estado)}`,
                  background: "#f9f9f9"
                }}
              >
                <h6 className="mb-1">{inc.tipo} - {inc.estado}</h6>
                <small><strong>Motivo:</strong> {inc.motivo}</small><br />
                <small><strong>Periodo:</strong> {format(parseISO(inc.periodoInicio), 'dd/MM/yyyy')} - {format(parseISO(inc.periodoFin), 'dd/MM/yyyy')}</small><br />
                <small><strong>Observaciones:</strong> {inc.observaciones}</small>
              </div>
            ))}
          </div>
        ) : (
          <p className="text-muted">No hay incidencias registradas para esta fecha.</p>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onClose}>Cerrar</Button>
      </Modal.Footer>
    </Modal>
  );
}

function getColor(estado) {
  switch (estado) {
    case "APROBADO": return colores.justificante;
    case "PENDIENTE": return colores.retardoB; 
    case "INJUSTIFICADA": return colores.falta;
    case "RETARDOA": return colores.retardoA;
    case "VACACIONES": return colores.vacaciones;
    case "DESCANSO": return colores.descanso;
    default: return "#ccc";
  }
}