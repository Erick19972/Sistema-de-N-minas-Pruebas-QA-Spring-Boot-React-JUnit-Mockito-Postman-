import { useMemo, useState } from "react";
import {
  Container,
  Row,
  Col,
  Form,
  Button,
  Nav,
  Table,
  Spinner,
  Alert,
} from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import { axiosInstance } from "@utils/axios.config";
import jsPDF from "jspdf";
import autoTable from "jspdf-autotable";
import ImagenesService from "@services/imagenesSistema.service";

const GUINDA = "#4b0f0f";
const GUINDA_LIGHT = "#5b1717";

const TABS = [
  { key: "incapacidades", label: "Reporte de Incapacidades" },
  // { key: "historial_incapacidades", label: "Historial de Incapacidades" },
  // { key: "historial_interinato", label: "Historial de Interinato" },
  // { key: "tabulador", label: "Tabulador" },
];

const formatNombre = (empleado) => {
  if (!empleado || !empleado.persona) return "No disponible";
  const { nombre, primerApellido, segundoApellido } = empleado.persona;
  return `${nombre || ""} ${primerApellido || ""} ${
    segundoApellido || ""
  }`.trim();
};

const blobToBase64 = (blob) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onloadend = () => resolve(reader.result);
    reader.onerror = reject;
    reader.readAsDataURL(blob);
  });
};

export default function Reportes() {
  const [active, setActive] = useState("incapacidades");
  const [numEmpTitular, setNumEmpTitular] = useState("");
  const [numEmpInterino, setNumEmpInterino] = useState("");
  const [fechaInicio, setFechaInicio] = useState("");
  const [fechaFin, setFechaFin] = useState("");
  const [resultados, setResultados] = useState([]);
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState(null);
  const [busquedaRealizada, setBusquedaRealizada] = useState(false);

  const styles = `
    .btn-guinda{ background:${GUINDA}; border-color:${GUINDA}; }
    .btn-guinda:hover{ background:${GUINDA_LIGHT}; border-color:${GUINDA_LIGHT}; }
    .siapsez-select,.siapsez-input{ border-color:${GUINDA}; }
    .nav-siapsez .nav-link{ color:${GUINDA}; border-radius:10rem; }
    .nav-siapsez .nav-link.active{ background:${GUINDA}; color:#fff; }

    /* Estilo tabla en pantalla */
    .table-report {
      border: 1px solid #ddd;
      border-radius: 0.75rem;
      overflow: hidden;
    }
    .table-report thead {
      background-color: ${GUINDA};
      color: white;
      text-align: center;
      font-size: 0.9rem;
    }
    .table-report tbody tr:nth-child(even) {
      background-color: #f9f9f9;
    }
    .table-report td,
    .table-report th {
      vertical-align: middle;
      padding: 0.75rem;
    }
  `;

  const tituloActual = TABS.find((t) => t.key === active)?.label || "Reportes";
  const rangoValido =
    !fechaInicio || !fechaFin
      ? true
      : new Date(fechaInicio) <= new Date(fechaFin);

  const onBuscar = async () => {
    if (!rangoValido) return;
    setCargando(true);
    setError(null);
    setResultados([]);
    setBusquedaRealizada(true);

    const params = {};
    let endpoint = "/recursos_humanos/incapacidades";

    if (active === "historial_interinato") {
      if (!numEmpInterino) {
        setError("Por favor, introduce un número de empleado interino.");
        setCargando(false);
        return;
      }
      params.empleadoInterinoId = numEmpInterino;
    } else {
      if (numEmpTitular) params.empleadoTitularId = numEmpTitular;
      if (numEmpInterino) params.empleadoInterinoId = numEmpInterino;
      if (fechaInicio) params.desde = fechaInicio;
      if (fechaFin) params.hasta = fechaFin;
    }

    try {
      const resIncapacidades = await axiosInstance.get(endpoint, { params });
      setResultados(resIncapacidades.data || []);
    } catch (err) {
      console.error("Error al buscar incapacidades:", err);
      const errorMsg =
        err.response?.data?.message || "No se pudieron obtener los reportes.";
      setError(errorMsg);
    } finally {
      setCargando(false);
    }
  };

  const onSelectTab = (k) => {
    setActive(k);
    setNumEmpInterino("");
    setNumEmpTitular("");
    setFechaInicio("");
    setFechaFin("");
    setResultados([]);
    setError(null);
    setBusquedaRealizada(false);
  };

  const handleExportPdf = async () => {
    const doc = new jsPDF("landscape", "mm", "a3");
    const pageWidth = doc.internal.pageSize.width;
    const pageHeight = doc.internal.pageSize.height;
    const margin = 15;
    let currentY = 10;

    try {
      const logoBlob = await ImagenesService.getImagenBlobById(63);
      if (logoBlob) {
        const logoBase64 = await blobToBase64(logoBlob);
        const logoWidth = 130;
        const logoHeight = 30;
        doc.addImage(
          logoBase64,
          "PNG",
          margin,
          currentY,
          logoWidth,
          logoHeight
        );
      }
    } catch (error) {
      console.error("Error cargando el logo a través del servicio:", error);
    }

    currentY += 45;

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
    const title = "RELACION DE INCAPACIDADES DEL NIVEL PRIMARIA Y HOMOLOGADO";
    const textWidth =
      (doc.getStringUnitWidth(title) * doc.internal.getFontSize()) /
      doc.internal.scaleFactor;
    const centerX = (pageWidth - textWidth) / 2;
    doc.text(title, centerX, currentY);

    currentY += 15;

    const head = [
      [
        "No",
        "No. IMSS",
        "Estatus",
        "Serie 2",
        "Nombre del interino",
        "RFC",
        "Estudios",
        "Motivo",
        "Días",
        "Desde",
        "Hasta",
        "Puesto",
        "CCT",
        "REG",
        "No. IMSS",
        "Nombre del titular",
        "Sueldo diario",
        "Total",
      ],
    ];

    const body = resultados.map((r, index) => [
      index + 1,
      r.empleadoTitular && r.empleadoTitular.nss
        ? r.empleadoTitular.nss
        : "N/A",
      r.estatus || "N/A",
      r.numeroSerieIncapacidad || "N/A",
      formatNombre(r.empleadoInterino),
      r.empleadoInterino &&
      r.empleadoInterino.persona &&
      r.empleadoInterino.persona.rfc
        ? r.empleadoInterino.persona.rfc
        : "N/A",
      r.empleadoTitular?.estudios || "N/A",
      r.motivo || "N/A",
      r.diasIncapacidad || "N/A",
      r.desde ? new Date(r.desde).toLocaleDateString() : "N/A",
      r.hasta ? new Date(r.hasta).toLocaleDateString() : "N/A",
      r.puesto || "N/A",
      r.claveCCT || "N/A",
      r.reg || "N/A",
      r.empleadoTitular && r.empleadoTitular.nss
        ? r.empleadoTitular.nss
        : "N/A",
      formatNombre(r.empleadoTitular),
      "$" + (r.sueldoDiario ?? 0).toFixed(2),
      "$" + ((r.sueldoDiario ?? 0) * (r.diasIncapacidad ?? 0)).toFixed(2),
    ]);

    autoTable(doc, {
      head,
      body,
      startY: currentY,
      margin: { top: currentY, bottom: 25, left: 15, right: 15 },
      theme: "grid",
      styles: {
        fontSize: 8,
        cellPadding: 3,
        lineColor: [200, 200, 200],
        lineWidth: 0.2,
        halign: "center",
        valign: "middle",
      },
      headStyles: {
        fillColor: [75, 15, 15],
        textColor: [255, 255, 255],
        fontStyle: "bold",
        fontSize: 9,
        halign: "center",
        valign: "middle",
      },
      bodyStyles: {
        textColor: [40, 40, 40],
        fontSize: 8,
        halign: "center",
        valign: "middle",
      },
      alternateRowStyles: { fillColor: [245, 245, 245] },
      columnStyles: {
        0: { halign: "center", cellWidth: 10 },
        1: { halign: "center", cellWidth: 20 },
        4: { halign: "left", cellWidth: 40 },
        15: { halign: "left", cellWidth: 40 },
      },
      didDrawPage: function (data) {
        doc.setFontSize(8);
        doc.setTextColor(100);
        const footerY = pageHeight - 15;
        doc.line(margin, footerY - 3, pageWidth - margin, footerY - 3);
        const address =
          "Lateral López Portillo No. 305, Col. Dependencias Federales, C.P. 98618, Guadalupe, Zacatecas, México";
        const contact = `www.seduzac.gob.mx | Tel: 492 923 9600 Ext. 5622`;
        doc.text(address, pageWidth / 2, footerY, { align: "center" });
        doc.text(contact, pageWidth / 2, footerY + 4, { align: "center" });
        doc.setFontSize(9);
        doc.text(
          `Página ${data.pageNumber}`,
          pageWidth - margin,
          pageHeight - 10,
          { align: "right" }
        );
      },
    });
    doc.save(`reporte-${active}-${new Date().toISOString().slice(0, 10)}.pdf`);
  };

  const renderResultados = () => {
    if (cargando)
      return (
        <div className="text-center py-5">
          <Spinner animation="border" style={{ color: GUINDA }} />
          <p className="mt-2">Buscando...</p>
        </div>
      );
    if (error)
      return (
        <Alert variant="danger" className="text-center">
          {error}
        </Alert>
      );
    if (!busquedaRealizada) return null;
    if (resultados.length === 0)
      return (
        <Alert variant="secondary" className="text-center">
          No se encontraron resultados.
        </Alert>
      );

    return (
      <Card title="Resultados de la Búsqueda" className="mt-4">
        <div className="d-flex justify-content-end mb-3">
          <Button
            className="btn-guinda"
            onClick={handleExportPdf}
            disabled={resultados.length === 0}
          >
            Exportar a PDF
          </Button>
        </div>
        <Table striped bordered hover responsive className="table-report">
          <thead>
            <tr>
              <th>No</th>
              <th>No. IMSS</th>
              <th>Estatus</th>
              <th>Serie 2</th>
              {/* <th>Número Empleado Titular</th> */}
              <th>Nombre del interino</th>
              <th>RFC</th>
              <th>Estudios</th>
              <th>Motivo</th>
              <th>Dias</th>
              <th>Desde</th>
              <th>Hasta</th>
              <th>Puesto</th>
              <th>CCT</th>
              <th>REG</th>
              <th>No. IMSS</th>
              {/* <th>Número Empleado Interino</th> */}
              <th>Nombre del titular</th>
              <th>Sueldo Diario</th>
              <th>Total</th>
            </tr>
          </thead>
          <tbody>
            {resultados.map((r) => (
              <tr key={r.id}>
                <td>{r.id}</td>
                <td>{r.empleadoInterino?.nss ?? "N/A"}</td>
                <td>{r.estatus ?? "N/A"}</td>
                <td>{r.numeroSerieIncapacidad}</td>
                {/* <td>{r.empleadoTitular?.numeroEmpleado ?? "N/A"}</td> */}
                <td>{formatNombre(r.empleadoInterino)}</td>
                <td>{r.empleadoInterino?.persona?.rfc ?? "N/A"}</td>
                <td>{r.empleadoInterino?.estudios ?? "N/A"}</td>
                <td>{r.motivo ?? "N/A"}</td>
                <td>{r.diasIncapacidad}</td>
                <td>{new Date(r.desde).toLocaleDateString()}</td>
                <td>{new Date(r.hasta).toLocaleDateString()}</td>
                <td>{r.puesto ?? "N/A"}</td>
                <td>{r.claveCCT ?? "N/A"}</td>
                <td>{"N/A"}</td>
                <td>{r.empleadoTitular?.nss ?? "N/A"}</td>
                <td>{formatNombre(r.empleadoTitular)}</td>
                {/* <td>{r.empleadoTitular?.persona?.rfc ?? "N/A"}</td> */}
                {/* <td>{r.empleadoInterino?.numeroEmpleado ?? "N/A"}</td> */}
                <td>{`$${(r.sueldoDiario ?? 0).toFixed(2)}`}</td>
                <td>
                  {`$${(
                    (r.sueldoDiario ?? 0) * (r.diasIncapacidad ?? 0)
                  ).toFixed(2)}`}
                </td>
              </tr>
            ))}
          </tbody>
        </Table>
      </Card>
    );
  };

  return (
    <Container fluid className="py-4">
      <style>{styles}</style>
      <Row className="justify-content-center">
        <Col xs={12} lg={10} xl={9} xxl={8}>
          <Card title={tituloActual} className="mb-4">
            <Nav
              variant="pills"
              className="nav-siapsez mb-3 gap-2 flex-wrap"
              activeKey={active}
              onSelect={(k) => k && onSelectTab(k)}
            >
              {TABS.map((t) => (
                <Nav.Item key={t.key}>
                  <Nav.Link eventKey={t.key}>{t.label}</Nav.Link>
                </Nav.Item>
              ))}
            </Nav>
            <Row className="g-3 align-items-end">
              <Col md={3}>
                <Form.Label>Núm. Emp. Titular</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  placeholder="Ej. 123"
                  value={numEmpTitular}
                  onChange={(e) => setNumEmpTitular(e.target.value)}
                />
              </Col>
              <Col md={3}>
                <Form.Label>Núm. Emp. Interino</Form.Label>
                <Form.Control
                  className="siapsez-input"
                  placeholder="Ej. 789"
                  value={numEmpInterino}
                  onChange={(e) => setNumEmpInterino(e.target.value)}
                />
              </Col>
              <Col md={2}>
                <Form.Label>Fecha Inicio</Form.Label>
                <Form.Control
                  type="date"
                  className="siapsez-input"
                  value={fechaInicio}
                  onChange={(e) => setFechaInicio(e.target.value)}
                />
              </Col>
              <Col md={2}>
                <Form.Label>Fecha Fin</Form.Label>
                <Form.Control
                  type="date"
                  className="siapsez-input"
                  value={fechaFin}
                  onChange={(e) => setFechaFin(e.target.value)}
                />
              </Col>
              <Col md={2} className="d-grid">
                <Button
                  className="btn-guinda"
                  onClick={onBuscar}
                  disabled={!rangoValido || cargando}
                  title={rangoValido ? "Buscar" : "Rango de años inválido"}
                >
                  {cargando ? "Buscando..." : "Buscar"}
                </Button>
              </Col>
            </Row>
            {!rangoValido && (
              <div className="text-danger small mt-2">
                El <strong>Año Inicio</strong> no puede ser mayor que el{" "}
                <strong>Año Fin</strong>.
              </div>
            )}
          </Card>
          {renderResultados()}
        </Col>
      </Row>
    </Container>
  );
}
