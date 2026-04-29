import React, { useState, useEffect } from "react";
import FullCalendar from "@fullcalendar/react";
import dayGridPlugin from "@fullcalendar/daygrid";
import esLocale from "@fullcalendar/core/locales/es";
import { parseISO, eachDayOfInterval } from "date-fns";
import AltaIncidenciaModal from "./AltaIncidenciaModal";
import { AsistenciaService } from "@services/asistencia.service";

const colores = {
  permiso: "#00cc66",
  incapacidad: "#f400ff",
  falta: "#e03b24",
  retardo: "#ffcc00",
  vacaciones: "#c19a6b",
  descanso: "#d3d3f3",
};

function getColorPorTipo(tipoId) {
  switch (tipoId) {
    case 8:
      return colores.permiso;
    case 6:
      return colores.retardo;
    case 7:
      return colores.falta;
    default:
      return "#ccc";
  }
}

function getNombreTipo(tipoId) {
  switch (tipoId) {
    case 8:
      return "ENTRADA";
    case 6:
      return 'RETARDO "A"';
    case 7:
      return 'RETARDO "B"';
    default:
      return "";
  }
}

function generarEventos(data) {
  if (!data || !data.length) return [];

  const eventos = [];
  const resumenPorDia = {};
  const now = new Date();
  const year = now.getFullYear();
  const month = now.getMonth();
  const startOfMonth = new Date(year, month, 1);
  const endOfMonth = new Date(year, month + 1, 0);

  eachDayOfInterval({ start: startOfMonth, end: endOfMonth }).forEach((day) => {
    const isoDate = day.toISOString().split("T")[0];
    resumenPorDia[isoDate] = [];
    if (day.getDay() === 0 || day.getDay() === 6) {
      eventos.push({
        title: getNombreTipo(data.tipoAsistenciaId),
        start: isoDate,
        display: "background",
        backgroundColor: getColorPorTipo(data.tipoAsistenciaId),
      });
    }
  });

  data.forEach((inc) => {
    const start = parseISO(inc.fechaInicio);
    const end = parseISO(inc.fechaFin);
    eachDayOfInterval({ start, end }).forEach((day) => {
      const isoDate = day.toISOString().split("T")[0];
      if (resumenPorDia[isoDate]) {
        resumenPorDia[isoDate].push(inc);
      }
    });
  });

  Object.entries(resumenPorDia).forEach(([fecha, incidencias]) => {
    if (incidencias.length > 0) {
      const backgroundColor = getColorPorTipo(incidencias[0].tipoAsistenciaId);
      const title = getNombreTipo(incidencias[0].tipoAsistenciaId);
      eventos.push({
        title,
        start: fecha,
        backgroundColor,
        textColor: backgroundColor == "#ffcc00" ? "black" : "white",
        borderColor: "#000",
        extendedProps: { incidencias },
      });
    }
  });

  return eventos;
}

export default function AltaIncidenciasCalendar({ empleado }) {
  const [showModal, setShowModal] = useState(false);
  const [selectedDate, setSelectedDate] = useState(null);
  const [incidenciasDelDia, setIncidenciasDelDia] = useState([]);
  const [asistenciasData, setAsistenciasData] = useState([]);

  const fetchData = async () => {
    if (!empleado) return;
    try {
      const data = await AsistenciaService.getAsistenciasByEmpleado(
        empleado.idNumeroEmpleado
      );
      setAsistenciasData(data || []);
    } catch (error) {
      console.error("No se pudieron cargar las asistencias:", error);
      setAsistenciasData([]);
    }
  };

  useEffect(() => {
    fetchData();
  }, [empleado]);

  const handleDateClick = (info) => {
    const date = info.date || info.event.start;
    const dayOfWeek = new Date(date).getDay();

    if (dayOfWeek === 0 || dayOfWeek === 6) return;

    setSelectedDate(date);
    setIncidenciasDelDia(info.event?.extendedProps?.incidencias || []);
    setShowModal(true);
  };

  const eventos = generarEventos(asistenciasData);

  return (
    <>
      <style>{`
                .fc-daygrid-day.fc-day-disabled { background: #d3d3f3; }
                .fc-event { cursor: pointer; }
            `}</style>

      <FullCalendar
        plugins={[dayGridPlugin]}
        initialView="dayGridMonth"
        locales={[esLocale]}
        locale="es"
        initialDate={new Date()}
        events={eventos}
        dayCellDidMount={(info) => {
          if (info.isWeekend) {
            info.el.classList.add("fc-day-disabled");
          } else {
            info.el.addEventListener("click", () => handleDateClick(info));
          }
        }}
        eventClick={handleDateClick}
      />

      <AltaIncidenciaModal
        show={showModal}
        onClose={() => setShowModal(false)}
        selectedDate={selectedDate}
        incidencias={incidenciasDelDia}
        empleado={empleado}
        refreshData={fetchData}
      />
    </>
  );
}
