import TableContainer from "@common/TableContainer";
import { useEffect, useState } from "react";
import { Button } from "react-bootstrap";
import { TbFileTypePdf } from "react-icons/tb";
import { TbFileTypeXml } from "react-icons/tb";
import Swal from "sweetalert2";
import { loadHook as loadState } from "@utils/lattice-design";
import RecibosNominaService from "@services/nominas/recibos.service";

export default function NominaEmpleados() {
  const [usuarioSIAPSEZ] = loadState("useUsuario");
  const [recibos, setRecibos] = useState([]);
  function handlePreview(title) {
    Swal.fire({
      title: title,
      html: `
                  <div style="margin-top: 1rem">
                      <iframe src="/formatos/dummy.pdf" style="width: 100%; height: 65vh;"></iframe>
                  </div>
              `,
      width: "65vw",
      showCancelButton: true,
      cancelButtonText: "Cerrar",
      confirmButtonText: "Descargar",
      allowOutsideClick: false,
    }).then((result) => {
      // Si el usuario quiere descargar el PDF
      if (result.isConfirmed) {
        const a = document.createElement("a");
        a.href = "/formatos/dummy.pdf";
        a.download = `${title}.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
      }
    });
  }
  const fetchData = async () => {
    const recibos = await RecibosNominaService.getRecibos();
    let recibosFiltered = recibos.filter((r) => r.idRegistroEmpleado == 6617);
    setRecibos(recibosFiltered);
  };
  const descargarPdf = async (id) => {
    try {
      const response = await RecibosNominaService.getReciboPdfById(id);
      console.log(response);
      descargarBlob(response, `recibo_${id}.pdf`);
    } catch (error) {
      console.error("Error al descargar PDF:", error);
    }
  };

  const descargarXml = async (id) => {
    try {
      const response = await RecibosNominaService.getReciboXmlById(id);
      descargarBlob(response, `recibo_${id}.xml`);
    } catch (error) {
      console.error("Error al descargar XML:", error);
    }
  };

  const descargarBlob = (blobData, fileName) => {
    const blob = new Blob([blobData]);
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = fileName;
    a.click();
    window.URL.revokeObjectURL(url);
  };

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <TableContainer
      id="nomina-empleados"
      title="Historial"
      tableHeads={tableHeads}
    >
      {recibos.map((r) => (
        <tr key={r.id}>
          <td>{r.idPlazaNomina}</td>
          <td>{new Date(r.periodoInicial).toISOString().slice(0, 10)}</td>
          <td>{new Date(r.periodoFinal).toISOString().slice(0, 10)}</td>
          <td>{new Date(r.fechaPago).toISOString().slice(0, 10)}</td>
          <td className="d-flex gap-2">
            <Button onClick={() => descargarPdf(r.id)} title="Descargar PDF">
              <TbFileTypePdf fontSize={"1.6rem"} />
            </Button>
            <Button onClick={() => descargarXml(r.id)} title="Descargar XML">
              <TbFileTypeXml fontSize={"1.6rem"} />
            </Button>
          </td>
        </tr>
      ))}
    </TableContainer>
  );
}

const tableHeads = ["Plaza", "Desde", "Hasta", "F. Pago", "Documentos"];

const opcionesFiltro = [
  { title: "Fecha de Pago", value: "fecha" },
  { title: "Período", value: "periodo" },
  { title: "Importe", value: "importe" },
];

const nominaEmpleadosData = [
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DIRECTOR",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "BONO TRIMESTRAL",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$2,500",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DIRECTO",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "PRIMA VACACIONAL",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$3,200",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "AGUINALDO",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$16,400",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DIRECTOR",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
  {
    tipo: "NÓMINA",
    fecha: "09/02/2025",
    periodo: "09/02/2025 - 16/02/2025",
    importe: "$8,425",
    puesto: "DOCENTE",
    archivo: "SFI950101DU2_NOMSEPZAC...PDF",
  },
];
