import FileInput from "@common/FileInput";
import TableContainer from "@common/TableContainer";
import ConceptosOficioService from "@services/nominas/conceptosOficio.service";
import { loadHook as loadState } from "@utils/lattice-design";
import { useState } from "react";
import { Modal, Button, Form } from "react-bootstrap";
import Swal from "sweetalert2";
import * as XLSX from "xlsx";

// --- Componente auxiliar para las tablas de resumen ---
const ResumenOmitidosTable = ({ title, data, headers }) => {
  // No renderizar la tabla si no hay datos en el mapa
  if (!data || Object.keys(data).length === 0) return null;

  return (
    <div className="col-md-6 mb-4">
      <TableContainer title={title} tableHeads={headers}>
        {Object.entries(data).map(([key, value]) => (
          <tr key={key}>
            <td>{key}</td>
            <td>{value}</td>
          </tr>
        ))}
      </TableContainer>
    </div>
  );
};

const ModalCargaMasiva = ({ show, onClose }) => {
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [fileData, setFileData] = useState([]);
  const [resultadoCarga, setResultadoCarga] = useState(null);

  const handleFileUpload = (file) => {
    setIsLoading(true);
    const reader = new FileReader();

    reader.onload = (evt) => {
      const data = evt.target.result;
      const workbook = XLSX.read(data, { type: "binary" });
      const sheetName = workbook.SheetNames[0];
      const sheet = workbook.Sheets[sheetName];
      const jsonData = XLSX.utils.sheet_to_json(sheet, { defval: "" });

      const parsedData = jsonData.map((row) => ({
        desde: Number(row["PDESDE,N,6,0"]) || null,
        hasta: Number(row["PHASTA,N,6,0"]) || null,
        monto: parseFloat(row["PIMPOR,N,10,2"]) || 0,
        oficio: row["DATO,C,20"] || "",
        empleadoId: String(row["PUMEMP,N,6,0"] || ""),
        percepcion_id: String(row["PERDED,C,2"] || ""),
        tipo_calculo: 1,
        num_oficio: "",
      }));

      setFileData(parsedData);
      setIsLoading(false);
    };

    reader.readAsBinaryString(file);
  };

  const handleClose = () => {
    setFileData([]);
    setResultadoCarga(null);
    onClose();
  };

  const handleSubmit = async () => {
    setIsLoading(true);
    try {
      const response = await ConceptosOficioService.createConceptoPorOficioMasivo(fileData);
      setIsLoading(false);
      
      Swal.fire({
        title: "Carga Masiva Ejecutada",
        text: `Se insertaron ${response.data.totalInsertados} registros y se omitieron ${response.data.totalOmitidos}.`,
        icon: "success",
        showConfirmButton: false,
        timer: 2500,
      });

      setResultadoCarga(response.data);

    } catch (err) {
      setIsLoading(false);
      Swal.fire({
        title: "Hubo un error en la Carga Masiva",
        text: err.response?.data?.mensaje || "Error desconocido",
        icon: "error",
        showConfirmButton: true,
      });
    }
  };

  return (
    <Modal show={show} onHide={handleClose} dialogClassName="modal-xl-custom" centered>
      <Modal.Header closeButton className="px-4">
        <h4 className="m-0">Carga Masiva de Conceptos por Oficio</h4>
      </Modal.Header>
      <Modal.Body className="p-4">
        {resultadoCarga ? (
          <>
            {/* --- Resumen General de Conteos --- */}
            <div className="mb-4">
              <h5 className="mb-3">Resumen de la Carga</h5>
              <p className="mb-1"><span className="fw-bold">Registros Válidos Insertados:</span> {resultadoCarga.totalInsertados || 0}</p>
              <p className="mb-1"><span className="fw-bold">Total de Registros Omitidos:</span> {resultadoCarga.totalOmitidos || 0}</p>
              <hr/>
              <p className="mb-1"><span className="fw-bold">Registros Duplicados (ya existían):</span> {resultadoCarga.registrosDuplicados?.length || 0}</p>
              <p className="mb-1"><span className="fw-bold">Registros Excluidos por Código:</span> {resultadoCarga.registrosExcluidosPorCodigo?.length || 0}</p>
              <p className="mb-1"><span className="fw-bold">Registros con Empleado y Percepción no encontrados:</span> {resultadoCarga.omitidosPorAmbos?.length || 0}</p>
            </div>

            {/* --- Tablas de Resumen de Errores --- */}
            <div className="row">
              <ResumenOmitidosTable
                title="Omitidos por Empleado No Encontrado"
                data={resultadoCarga.conteoOmitidosPorEmpleado}
                headers={["# Empleado", "Cantidad de Registros"]}
              />
              <ResumenOmitidosTable
                title="Omitidos por Percepción No Encontrada"
                data={resultadoCarga.conteoOmitidosPorPercepcion}
                headers={["Clave Estatal", "Cantidad de Registros"]}
              />
            </div>
          </>
        ) : (
          <>
            {/* --- Formulario de Carga de Archivo --- */}
            <Form.Group className="mb-4">
              <Form.Label>Selecciona archivo (.xlsx o .csv)</Form.Label>
              <FileInput
                accept=".xlsx, .csv"
                onSave={handleFileUpload}
                onCancel={() => setFileData([])}
                saveText="Procesar archivo"
                viewDocument={false}
              />
            </Form.Group>

            {fileData.length > 0 && (
              <div className="d-flex flex-column gap-2">
                <div>
                  <span className="fw-bold">Filas a procesar: </span>
                  <span>{fileData.length}</span>
                </div>
              </div>
            )}
          </>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button onClick={handleClose}>
          {resultadoCarga ? "Cerrar" : "Cancelar"}
        </Button>
        {!resultadoCarga && (
          <Button onClick={handleSubmit} disabled={fileData.length === 0}>
            Subir y Validar Datos
          </Button>
        )}
      </Modal.Footer>
    </Modal>
  );
};

export default ModalCargaMasiva;