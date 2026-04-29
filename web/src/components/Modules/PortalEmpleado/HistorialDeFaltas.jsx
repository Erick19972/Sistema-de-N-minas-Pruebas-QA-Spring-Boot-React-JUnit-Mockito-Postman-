import { Badge, Button, Form } from "react-bootstrap";
import { useEffect, useState } from "react";
import TableContainer from "@common/TableContainer";

export default function HistorialDeFaltas({ rfc }) { 
  

  const historialOrdenado = [...historialFaltasData].sort((a, b) => {
    const parseDate = (dateStr) => {
      const [day, month, year] = dateStr.split('/');
      return new Date(`${year}-${month}-${day}`);
    };

    const dateA = parseDate(a.fechaSolicitud);
    const dateB = parseDate(b.fechaSolicitud);
    
    return dateB - dateA; 
  });

  const incidenciasFinales = historialOrdenado.slice(0, 20);

  return (
    <TableContainer
      id="historial-faltas"
      title="Historia de Faltas de Empleado" 
      tableHeads={tableHeads}
      opcionesFiltro={opcionesFiltro}
    >
      {incidenciasFinales.length > 0 ? (
        incidenciasFinales.map((historialFaltas, index) => {
          return (
            <tr key={index}>
              <td>{historialFaltas.tipo}</td>
              <td>{historialFaltas.fechaSolicitud}</td>
              <td>{historialFaltas.periodo}</td>
              <td>
                {historialFaltas.estado === "APROBADO" ? (
                  <span className="badge bg-success">
                    {historialFaltas.estado}
                  </span>
                ) : historialFaltas.estado === "PENDIENTE" ? (
                  <span className="badge bg-warning text-dark">
                    {historialFaltas.estado}
                  </span>
                ) : historialFaltas.estado === "INJUSTIFICADA" ? (
                  <span className="badge bg-danger">
                    {historialFaltas.estado}
                  </span>
                ) : (
                  historialFaltas.estado
                )}
              </td>
              <td>{historialFaltas.motivo}</td>
              <td>{historialFaltas.observaciones}</td>
            </tr>
          );
        })
      ) : (
        <tr>
          <td colSpan={tableHeads.length} className="text-center">
              No hay incidencias para mostrar.
          </td>
        </tr>
      )}
    </TableContainer>
  );
}

const tableHeads = [
  "Tipo",
  "Fecha Solicitud",
  "Periodo",
  "Estado",
  "Motivo",
  "Observaciones",
];

const opcionesFiltro = [
  { title: "Tipo", value: "tipo" },
  { title: "Fecha Solicitud", value: "fechaSolicitud" },
  { title: "Periodo", value: "periodo" },
  { title: "Estado", value: "estado" },
];

const historialFaltasData = [
  {
    id: 1,
    tipo: "ECONÓMICO",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "APROBADO",
    motivo: "Asuntos personales",
    observaciones: "Documentación completa",
  },
  {
    id: 2,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "PENDIENTE",
    motivo: "Capacitación profesional",
    observaciones: "En revisión",
  },
  {
    id: 3,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "INJUSTIFICADA",
    motivo: "Sin motivo",
    observaciones: "En revisión",
  },
  {
    id: 4,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "INJUSTIFICADA",
    motivo: "Sin motivo",
    observaciones: "En revisión",
  },
  {
    id: 5,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "INJUSTIFICADA",
    motivo: "Sin motivo",
    observaciones: "En revisión",
  },
  {
    id: 6,
    tipo: "ECONÓMICO",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "APROBADO",
    motivo: "Asuntos personales",
    observaciones: "Documentación completa",
  },
  {
    id: 7,
    tipo: "ECONÓMICO",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "APROBADO",
    motivo: "Asuntos personales",
    observaciones: "Documentación completa",
  },
  {
    id: 8,
    tipo: "ECONÓMICO",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "APROBADO",
    motivo: "Asuntos personales",
    observaciones: "Documentación completa",
  },
  {
    id: 9,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "INJUSTIFICADA",
    motivo: "Sin motivo",
    observaciones: "En revisión",
  },
  {
    id: 10,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "INJUSTIFICADA",
    motivo: "Sin motivo",
    observaciones: "En revisión",
  },
  {
    id: 11,
    tipo: "TEMPORAL",
    fechaSolicitud: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    estado: "PENDIENTE",
    motivo: "Capacitación profesional",
    observaciones: "En revisión",
  },
];