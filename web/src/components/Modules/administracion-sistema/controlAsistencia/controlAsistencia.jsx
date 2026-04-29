import React, { useState } from "react";
import "./controlAsistencia.css";
import Table from "@utilitiesComponents/table/Table";
import Card from "@utilitiesComponents/card/Card";

const AttendanceTable = () => {
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [filterType, setFilterType] = useState("");

  const columns = [
    {
      header: "Fecha",
      accessorKey: "fecha",
      filterFn: "includesString",
    },
    {
      header: "Entrada",
      accessorKey: "entrada",
      filterFn: "includesString",
    },
    {
      header: "Salida",
      accessorKey: "salida",
      filterFn: "includesString",
    },
    {
      header: "Retardos",
      accessorKey: "retardos",
      filterFn: "includesNumber",
    },
    {
      header: "Horas",
      accessorKey: "horas",
      filterFn: "includesNumber",
    },
    {
      header: "Faltas",
      accessorKey: "faltas",
      filterFn: "includesString",
    },
    {
      header: "Licencias",
      accessorKey: "licencias",
      filterFn: "includesString",
    },
  ]

  const data = [
    { fecha: "2025-02-01", entrada: "08:05 AM", salida: "05:00 PM", retardos: 1, horas: 7.5, faltas: "Ninguna", licencias: "Ninguna" },
    { fecha: "2025-02-02", entrada: "08:00 AM", salida: "05:00 PM", retardos: 0, horas: 8, faltas: "Ninguna", licencias: "Ninguna" },
    { fecha: "2025-02-03", entrada: "08:30 AM", salida: "05:00 PM", retardos: 1, horas: 7, faltas: "Justificada", licencias: "Médica" },
    { fecha: "2025-02-04", entrada: "-", salida: "-", retardos: 0, horas: 0, faltas: "Injustificada", licencias: "-" },
    { fecha: "2025-02-05", entrada: "08:10 AM", salida: "05:00 PM", retardos: 1, horas: 7.5, faltas: "Ninguna", licencias: "Ninguna" },
    { fecha: "2025-02-06", entrada: "08:00 AM", salida: "05:00 PM", retardos: 0, horas: 8, faltas: "Ninguna", licencias: "Ninguna" },
  ];

  const filteredData = data.filter((row) => {
    const isWithinDateRange =
      (!startDate || row.fecha >= startDate) && (!endDate || row.fecha <= endDate);
    const matchesFilterType = !filterType || row.faltas === filterType || row.licencias === filterType;

    return isWithinDateRange && matchesFilterType;
  });

  return (
    <div className="table-container">
      <Card title={"Historial de asistencias"}>
        <p>Aqui se puede consultar todo el registro de asistencias, faltas y retardos, con los datos relevantes de cada uno</p>
        <Table columns={columns} data={data} />
      </Card>
    </div>
  );
};

export default AttendanceTable;
