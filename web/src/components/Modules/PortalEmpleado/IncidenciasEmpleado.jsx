import { Badge, Button, Form } from "react-bootstrap";
import { useEffect, useState } from "react";
import TableContainer from "@common/TableContainer";

export default function IncidenciasEmpleado() {
  const [historialFaltas, setHistorialFaltas] = useState(null);

  return (
    <TableContainer
      id="incidencias-empleado"
      title="Incidencias de Empleado"
      tableHeads={tableHeads}
      opcionesFiltro={opcionesFiltro}
    >
      {historialFaltasData.map((historialFaltas, index) => {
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
                historialFaltas.estado // Si no coincide con ningún estado conocido, mostrar el texto sin clase
              )}
            </td>
            <td>{historialFaltas.motivo}</td>
            <td>{historialFaltas.observaciones}</td>
          </tr>
        );
      })}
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

//     const [historialFaltas, setHistorialFaltas] = useState([]);

//     useEffect(() => {
//         axios
//             .get("/public/data/historial-faltas.json")
//             .then((historialFaltasResp) => {
//                 // console.log(historialFaltasResp.data);
//                 setHistorialFaltas(historialFaltasResp.data);
//             });
//     }, []);

//     return (
//         <div className="my-3">
//             <div className="d-flex gap-3 mb-4 align-items-center">
//                 <Form.Control
//                     className="w-20"
//                     type="text"
//                     placeholder="Todos los Tipos"
//                 />
//                 <Form.Control
//                     className="w-20"
//                     type="text"
//                     placeholder="Fecha Inicio"
//                 />
//                 <Form.Control
//                     className="w-20"
//                     type="text"
//                     placeholder="Fecha Fin"
//                 />
//                 <Button className="px-4">Filtrar</Button>
//                 <Button className="px-4">Excel</Button>
//                 <Button className="px-4">PDF</Button>
//             </div>

//             <div className="table-responsive">
//                 <table className="table table-hover table-striped">
//                     <thead>
//                         <tr>
//                             <th>Tipo</th>
//                             <th>Fecha Solicitud</th>
//                             <th>Periodo</th>
// <th>Estado</th>
//                             <th>Motivo</th>
//                             <th>Observaciones</th>
//                         </tr>
//                     </thead>
//                     <tbody>
//                         {historialFaltas.map((hf) => {
//                             return <DataExample key={hf.id}  data={hf} />;
//                         })}
//                     </tbody>
//                 </table>
//             </div>
//         </div>
//     );
// }

// function DataExample({ data }) {
//     let badgeBG = ""
//     switch (data.estado) {
//         case "APROBADO":
//             badgeBG = "success"
//             break;
//         case "PENDIENTE":
//             badgeBG = "warning"
//             break;
//         case "INJUSTIFICADA":
//             badgeBG = "danger"
//             break;
//         default: break;
//     }

//     return (
//         <tr>
//             <td>{data.tipo}</td>
//             <td>{data.fechaSolicitud}</td>
//             <td>{data.periodo}</td>
//             <td>
//                 <Badge className="p-2" bg={badgeBG}>{data.estado}</Badge>
//             </td>
//             <td>{data.motivo}</td>
//             <td>{data.observaciones}</td>
//         </tr>
//     );
// }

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
