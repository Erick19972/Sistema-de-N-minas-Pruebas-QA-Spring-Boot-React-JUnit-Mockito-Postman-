import TableContainer from "@common/TableContainer";
import { use } from "react";
import { useState, useEffect } from "react";
import { Badge } from "react-bootstrap";

export default function ControlDePlazasPresupuestales() {
  const [page, setPage] = useState(null);
  const [total, setTotal] = useState(null);
  const handleChange = (event, value) => {
    setPage(value);
  };
  useEffect(() => {
    setPage(1);
    setTotal(plazasPresupuestales.length);
  }, []);
  return (
    <TableContainer
      title={"Control de Plazas Presupuestales"}
      tableHeads={tableHeads}
      opcionesFiltro={opcionesFiltro}
      actionsTh={true}
      paginationConfig={{ type: "md", page, total, handleChange }}
    >
      {plazasPresupuestales.map((plaza) => {
        return <TR_PlazaPresupuestal key={plaza.idPlaza} plaza={plaza} />;
      })}
    </TableContainer>
  );
}

function TR_PlazaPresupuestal({ plaza }) {
  let bgConfig = "";
  switch (plaza.estadoPlaza) {
    case "Vacante":
      bgConfig = "success";
      break;
    case "Autorizada":
      bgConfig = "primary";
      break;
    case "Cancelada":
      bgConfig = "danger";
      break;
    case "Ocupada":
      bgConfig = "warning";
      break;
    default:
      break;
  }
  return (
    <tr>
      <td>{plaza.idPlaza}</td>
      <td>{plaza.centroTrabajo}</td>
      <td>{plaza.tipoPlaza}</td>
      <td>
        <Badge bg={bgConfig}>{plaza.estadoPlaza}</Badge>
      </td>
      <td>{plaza.fechaAsignacion}</td>
      <td>{plaza.horas}</td>
      <td>{plaza.estadoPresupuesto}</td>
      <td className="d-flex gap-3">
        <button>Dividir</button>
        <button>Editar</button>
      </td>
    </tr>
  );
}

const opcionesFiltro = [
  {
    value: "id",
    title: "ID",
  },
  {
    value: "centro-trabajo",
    title: "Centro de Trabajo",
  },
  {
    value: "tipo-plaza",
    title: "Tipo de Plaza",
  },
  {
    value: "estado-plaza",
    title: "Estado de Plaza",
  },
  {
    value: "fecha",
    title: "Fecha",
  },
];

const tableHeads = [
  "ID",
  "Centro de trabajo",
  "Tipo de Plaza",
  "Estado de plaza",
  "Fecha de Asignación o Cancelación",
  "Horas",
  "Estado de presupuesto",
];

const plazasPresupuestales = [
  {
    idPlaza: "01",
    centroTrabajo: "32DPR08510",
    tipoPlaza: "Docente",
    estadoPlaza: "Vacante",
    fechaAsignacion: "20/Nov/2024",
    horas: "25",
    estadoPresupuesto: "$ 7,500.00",
  },
  {
    idPlaza: "02",
    centroTrabajo: "32DPR0757J",
    tipoPlaza: "Docente",
    estadoPlaza: "Autorizada",
    fechaAsignacion: "22/Nov/2024",
    horas: "40",
    estadoPresupuesto: "$ 7,500.00",
  },
  {
    idPlaza: "03",
    centroTrabajo: "32DPR0475B",
    tipoPlaza: "Supervisor",
    estadoPlaza: "Cancelada",
    fechaAsignacion: "25/Nov/2024",
    horas: "25",
    estadoPresupuesto: "$ 9,500.00",
  },
  {
    idPlaza: "04",
    centroTrabajo: "32DPR0487G",
    tipoPlaza: "Director",
    estadoPlaza: "Ocupada",
    fechaAsignacion: "25/Nov/2024",
    horas: "10",
    estadoPresupuesto: "$ 8,500.00",
  },
  {
    idPlaza: "05",
    centroTrabajo: "32DPR1238G",
    tipoPlaza: "Docente",
    estadoPlaza: "Ocupada",
    fechaAsignacion: "15/Nov/2024",
    horas: "40",
    estadoPresupuesto: "$ 7,500.00",
  },
];
