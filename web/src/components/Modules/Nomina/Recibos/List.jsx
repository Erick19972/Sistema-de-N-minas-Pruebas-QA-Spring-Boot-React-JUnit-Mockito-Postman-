import TableContainer from "@common/TableContainer";
import { useNavigate } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import RecibosNominaService from "@services/nominas/recibos.service";
import { FaFilePdf, FaFileCode } from "react-icons/fa6";
import FiltroFechas from "@common/FiltroFechas";

const ListaRecibosNomina = () => {
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [recibos, setRecibos] = useState([]);
  const [desde, setDesde] = useState("");
  const [hasta, setHasta] = useState("");

  const fetchData = async (desde = "", hasta = "") => {
    try {
      setIsLoading(true);
      let response;
      if (desde && hasta) {
        response = await RecibosNominaService.getRecibosByFechas(desde, hasta);
      } else {
        response = await RecibosNominaService.getRecibos();
      }
      setRecibos(response);
    } catch (error) {
      console.error("Error al obtener los recibos:", error);
    } finally {
      setIsLoading(false);
    }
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
  
  const handleBuscar = () => {
    fetchData(desde, hasta);
  };
  
  useEffect(() => {
    fetchData();
  }, []);
 
  return (
    <TableContainer
      title="Recibos de Nómina"
      tableHeads={[
        "Empleado",
        "Plaza",
        "Desde",
        "Hasta",
        "F. Pago",
        "Documentos",
      ]}
      customFiltro={
        <FiltroFechas
          desde={desde}
          hasta={hasta}
          setDesde={setDesde}
          setHasta={setHasta}
          onBuscar={handleBuscar}
        />
      }
      actionButtonTitle="Subir Recibo de Nómina"
      actionButtonClick={() => navigate("cargar-recibo")}
    >
      {recibos.map((r) => (
        <tr key={r.id}>
          <td>{r.idRegistroEmpleado}</td>
          <td>{r.idPlazaNomina}</td>
          <td>{new Date(r.periodoInicial).toISOString().slice(0, 10)}</td>
          <td>{new Date(r.periodoFinal).toISOString().slice(0, 10)}</td>
          <td>{new Date(r.fechaPago).toISOString().slice(0, 10)}</td>
          <td className="d-flex gap-2">
            <button
              className="p-2"
              onClick={() => descargarPdf(r.id)}
              title="Descargar PDF"
            >
              <FaFilePdf size={20} />
            </button>
            <button
              className="p-2"
              onClick={() => descargarXml(r.id)}
              title="Descargar XML"
            >
              <FaFileCode size={20} />
            </button>
          </td>
        </tr>
      ))}
    </TableContainer>
  );
};

export default ListaRecibosNomina;
