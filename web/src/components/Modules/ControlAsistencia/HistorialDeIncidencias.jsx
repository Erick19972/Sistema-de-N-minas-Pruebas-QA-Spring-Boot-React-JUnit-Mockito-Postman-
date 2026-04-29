import React, { useState, useEffect } from "react";
import { Button, Form, Row, Col, Table, Spinner, Badge } from "react-bootstrap";
import { AsistenciaService } from "@services/asistencia.service";
import { formatFecha } from "@utils/main";
import { addDays, format } from "date-fns";
import ImagenesService from "@services/imagenesSistema.service";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import Swal from "sweetalert2";

const blobToBase64 = (blob) =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onloadend = () => resolve(reader.result);
    reader.onerror = reject;
    reader.readAsDataURL(blob);
  });

const getTipoAsistenciaInfo = (idTipoAsistencia, tipoAsistencias) => {
  if (!Array.isArray(tipoAsistencias)) return "Cargando...";
  const tipo = tipoAsistencias.find((t) => t.id === idTipoAsistencia);
  return tipo ? tipo.nombre : "No especificado";
};

function NombreCompleto(empleado) {
  if (!empleado?.persona) {
    return "N/A";
  }
  const { nombre, primerApellido, segundoApellido } = empleado.persona;
  const fullName = `${nombre || ""} ${primerApellido || ""} ${
    segundoApellido || ""
  }`.trim();

  return fullName || "N/A";
}
const tableHeads = [
  "Núm. Empleado",
  "RFC",
  "Nombre del Empleado",
  "Tipo de Asistencia",
  "Tipo de Registro",
  "Fecha de Incidencia",
  "Motivo",
  "Descripción",
];

const Asistencias = () => {
  const today = format(new Date(), "yyyy-MM-dd");
  const tomorrow = format(addDays(new Date(), 1), "yyyy-MM-dd");

  const [asistencias, setAsistencias] = useState([]);
  const [tipoAsistencias, setTipoAsistencias] = useState([]);
  const [loading, setLoading] = useState(false);
  const [aplicando, setAplicando] = useState(false);
  const [total, setTotal] = useState(0);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);
  const [filtros, setFiltros] = useState({
    rfc: "",
    numeroEmpleado: "",
    tipoAsistencia: "",
    tipoRegistro: "",
    centroTrabajo: "",
    desde: today,
    hasta: tomorrow,
    periodoAplicacion: format(new Date(), "yyyyMM"),
  });

  const fetchAsistencias = async (filtersToApply) => {
    setLoading(true);
    setBusquedaRealizada(true);
    try {
      const primeraPagina = await AsistenciaService.getAsistencias(
        0,
        100,
        filtersToApply
      );

      const todosLosRegistros = primeraPagina.content || [];
      const totalPages = primeraPagina.totalPages;
      if (totalPages > 1) {
        const promesasDePaginas = [];
        for (let page = 1; page < totalPages; page++) {
          promesasDePaginas.push(
            AsistenciaService.getAsistencias(page, 100, filtersToApply)
          );
        }
        const paginasRestantes = await Promise.all(promesasDePaginas);
        paginasRestantes.forEach((pagina) => {
          todosLosRegistros.push(...(pagina.content || []));
        });
      }
      setAsistencias(todosLosRegistros);
      setTotal(todosLosRegistros.length);
    } catch (error) {
      console.error("Error al obtener asistencias:", error);
      setAsistencias([]);
    } finally {
      setLoading(false);
    }
  };

  const handleExportPdf = async () => {
    if (asistencias.length === 0) return;

    const doc = new jsPDF("landscape", "mm", "a4");
    const pageWidth = doc.internal.pageSize.width;
    const pageHeight = doc.internal.pageSize.height;
    const margin = 15;
    let currentY = 10;

    try {
      const logoBlob = await ImagenesService.getImagenBlobById(63);
      if (logoBlob) {
        const logoBase64 = await blobToBase64(logoBlob);
        doc.addImage(logoBase64, "PNG", margin, currentY, 80, 20);
      }
    } catch (error) {
      console.warn("No se pudo cargar el logo:", error);
    }
    currentY += 25;

    doc.setFont("helvetica", "normal");
    doc.setFontSize(10);
    doc.setTextColor(0, 0, 0);
    const lineHeight = 5;
    doc.text("I.S.C. Juan Diego Gónzalez Carlos", margin, currentY);
    currentY += lineHeight;
    doc.text("Departamento de Nómina", margin, currentY);
    currentY += lineHeight;
    doc.text("P r e s e n t e.", margin, currentY);

    currentY += 10;

    doc.setFont("helvetica", "bold");
    doc.setFontSize(14);
    doc.setTextColor(75, 15, 15);
    const title = `Reporte de Asistencias del ${formatFecha(
      filtros.desde
    )} al ${formatFecha(filtros.hasta)}`;
    const textWidth =
      (doc.getStringUnitWidth(title) * doc.internal.getFontSize()) /
      doc.internal.scaleFactor;
    const centerX = (pageWidth - textWidth) / 2;
    doc.text(title, centerX, currentY);

    currentY += 15;

    const head = [
      [
        "Núm. Empleado",
        "RFC",
        "Nombre del Empleado",
        "Tipo de Asistencia",
        "Tipo de Registro",
        "Fecha de Incidencia",
        "Motivo",
        "Descripción",
      ],
    ];

    const body = asistencias.map((item) => [
      item.empleado.numeroEmpleado ?? "N/A",
      item.empleado?.persona.rfc ?? "N/A",
      NombreCompleto(item.empleado),
      getTipoAsistenciaInfo(item.tipoAsistenciaId, tipoAsistencias),
      item.tipoRegistro ?? "(No especificado)",
      item.fechaInicio ? formatFecha(item.fechaInicio) : "N/A",
      item.motivo ?? "(No especificado)",
      item.descripcion ?? "(No especificado)",
    ]);

    autoTable(doc, {
      head,
      body,
      startY: currentY,
      theme: "grid",
      styles: {
        fontSize: 8,
        cellPadding: 2,
        halign: "center",
        valign: "middle",
      },
      headStyles: {
        fillColor: [75, 15, 15],
        textColor: [255, 255, 255],
        fontStyle: "bold",
      },
      columnStyles: {
        2: { halign: "left", cellWidth: 50 },
        7: { halign: "left", cellWidth: 60 },
      },
      didDrawPage: (data) => {
        const footerY = pageHeight - 15;
        doc.setFontSize(8);
        doc.setTextColor(100);
        doc.text(`Página ${data.pageNumber}`, pageWidth - margin, footerY, {
          align: "right",
        });
      },
    });

    doc.save(`reporte-asistencias-${today}.pdf`);
  };

  const handleAplicarMovimiento = async () => {
    if (!asistencias.length || !filtros.periodoAplicacion) {
      Swal.fire({
        icon: "warning",
        title: "Faltan Datos",
        text: "No hay asistencias para aplicar o falta el periodo de aplicación.",
      });
      return;
    }

    const asistenciasParaAplicar = asistencias.filter(
      (item) => item.tipoAsistenciaId === 10
    );

    if (asistenciasParaAplicar.length === 0) {
      setAplicando(false); 
      Swal.fire({
        icon: "info",
        title: "Nada que Aplicar",
        text: "De los registros filtrados, ninguno tiene el tipo 'ID 10' necesario para este movimiento.",
      });
      return; 
    }

    setAplicando(true);
    const payload = asistenciasParaAplicar.map((item) => ({
      idNumeroEmpleado: item.empleado.idNumeroEmpleado,
      fechaInicio: item.fechaInicio,
      fechaFin: item.fechaFin,
      horaInicio: item.horaInicio,
      horaFin: item.horaFin,
      tipoAsistenciaId: item.tipoAsistenciaId,
      periodoAplicacion: parseInt(filtros.periodoAplicacion),
    }));

    try {
      await AsistenciaService.aplicarInasistenciasMasivas(payload);
      Swal.fire({
        icon: "success",
        title: "¡Movimiento Aplicado!",
        text: "El movimiento de descuento se ha aplicado correctamente.",
        timer: 2000,
        showConfirmButton: false,
      });
    } catch (error) {
      console.error("Error al aplicar el movimiento:", error);
      Swal.fire({
        icon: "error",
        title: "Ocurrió un Error",
        text:
          error.response?.data?.message || "No se pudo completar la operación.",
      });
    } finally {
      setAplicando(false);
    }
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFiltros((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleBuscar = () => {
    fetchAsistencias(filtros);
  };

  const handleLimpiar = () => {
    setFiltros({
      rfc: "",
      numeroEmpleado: "",
      tipoAsistencia: "",
      tipoRegistro: "",
      centroTrabajo: "",
      desde: today,
      hasta: tomorrow,
      periodoAplicacion: format(new Date(), "yyyyMM"),
    });
    setAsistencias([]);
    setBusquedaRealizada(false);
  };

  // useEffect(() => {
  //   if (busquedaRealizada) {
  //     fetchAsistencias(page, filtros);
  //   }
  // }, [page]);

  useEffect(() => {
    AsistenciaService.getCatalogoTipoAsistencias().then(setTipoAsistencias);
  }, []);

  return (
    <div className="container mt-4">
      <h3 className="mb-4">Consulta de Asistencias e Incidencias</h3>
      <Form className="mb-3">
        <Row>
          <Col md={4} className="mb-3">
            <Form.Label>RFC</Form.Label>
            <Form.Control
              type="text"
              name="rfc"
              value={filtros.rfc}
              onChange={handleChange}
              placeholder="Ingrese RFC"
            />
          </Col>
          <Col md={4} className="mb-3">
            <Form.Label>Número de Empleado</Form.Label>
            <Form.Control
              type="text"
              name="numeroEmpleado"
              value={filtros.numeroEmpleado}
              onChange={handleChange}
              placeholder="Ingrese número"
            />
          </Col>
          <Col md={4} className="mb-3">
            <Form.Label>Centro de Trabajo</Form.Label>
            <Form.Control
              type="text"
              name="centroTrabajo"
              value={filtros.centroTrabajo}
              onChange={handleChange}
              placeholder="Ingrese centro (opcional)"
            />
          </Col>
        </Row>
        <Row>
          <Col md={4} className="mb-3">
            <Form.Label>Tipo de Asistencia</Form.Label>
            <Form.Select
              name="tipoAsistencia"
              value={filtros.tipoAsistencia}
              onChange={handleChange}
            >
              <option value="">Todos</option>
              {tipoAsistencias.map((tipo) => (
                <option key={tipo.id} value={tipo.id}>
                  {tipo.nombre}
                </option>
              ))}
            </Form.Select>
          </Col>
          <Col md={4} className="mb-3">
            <Form.Label>Tipo de Registro</Form.Label>
            <Form.Select
              name="tipoRegistro"
              value={filtros.tipoRegistro}
              onChange={handleChange}
            >
              <option value="">Todos</option>
              <option value="Automático">Automático</option>
              <option value="Manual">Manual</option>
            </Form.Select>
          </Col>
          <Col md={2} className="mb-3">
            <Form.Label>Desde</Form.Label>
            <Form.Control
              type="date"
              name="desde"
              value={filtros.desde}
              onChange={handleChange}
            />
          </Col>
          <Col md={2} className="mb-3">
            <Form.Label>Hasta</Form.Label>
            <Form.Control
              type="date"
              name="hasta"
              value={filtros.hasta}
              onChange={handleChange}
            />
          </Col>
        </Row>
        <Row>
          <Col md={4} className="mb-3">
            <Form.Label>Periodo de Aplicación</Form.Label>
            <Form.Control
              type="number"
              name="periodoAplicacion"
              placeholder="Ej. 202505"
              value={filtros.periodoAplicacion}
              onChange={handleChange}
            />
          </Col>
        </Row>
        <div className="d-flex justify-content-end gap-2">
          <Button variant="secondary" onClick={handleLimpiar}>
            Limpiar
          </Button>
          <Button variant="primary" onClick={handleBuscar}>
            Buscar
          </Button>
        </div>
      </Form>
      <div className="d-flex justify-content-end gap-3 mb-3">
        <Button
          variant="success"
          onClick={handleExportPdf}
          disabled={!busquedaRealizada || asistencias.length === 0}
        >
          Generar Reporte PDF
        </Button>
        <Button
          variant="secondary"
          onClick={handleAplicarMovimiento}
          disabled={!busquedaRealizada || asistencias.length === 0 || aplicando}
        >
          {aplicando ? (
            <>
              <Spinner
                as="span"
                animation="border"
                size="sm"
                role="status"
                aria-hidden="true"
              />{" "}
              Aplicando...
            </>
          ) : (
            "Aplicar Movimiento de Descuento"
          )}
        </Button>
      </div>

      {loading ? (
        <div className="text-center mt-5">
          <Spinner animation="border" />
          <p className="mt-2">Cargando asistencias...</p>
        </div>
      ) : asistencias.length > 0 ? (
        <Table striped bordered hover responsive>
          <thead>
            <tr>
              {tableHeads.map((head, index) => (
                <th key={index}>{head}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {asistencias.map((asistencia, index) => (
              <tr key={index}>
                <td>{asistencia.empleado?.numeroEmpleado ?? "N/A"}</td>
                <td>{asistencia.empleado?.persona.rfc ?? "N/A"}</td>
                <td>{NombreCompleto(asistencia.empleado)}</td>
                <td>
                  <Badge>
                    {getTipoAsistenciaInfo(
                      asistencia.tipoAsistenciaId,
                      tipoAsistencias
                    )}
                  </Badge>
                </td>
                <td>{asistencia.tipoRegistro ?? "(No especificado)"}</td>
                <td>
                  {asistencia.fechaInicio
                    ? formatFecha(asistencia.fechaInicio)
                    : "N/A"}
                </td>
                <td>{asistencia.motivo ?? "(No especificado)"}</td>
                <td>{asistencia.descripcion ?? "(No especificado)"}</td>
              </tr>
            ))}
          </tbody>
        </Table>
      ) : (
        <p className="text-center mt-4">
          {!busquedaRealizada
            ? "Realice una búsqueda para ver los resultados."
            : "No se encontraron registros."}
        </p>
      )}
    </div>
  );
};

export default Asistencias;
