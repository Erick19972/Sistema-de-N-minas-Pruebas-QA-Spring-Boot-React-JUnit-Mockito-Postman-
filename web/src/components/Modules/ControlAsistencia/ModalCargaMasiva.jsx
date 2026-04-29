import React, { useState } from "react";
import { Modal, Button, Form, Alert, Spinner, ListGroup } from "react-bootstrap";
import Swal from "sweetalert2";
import * as XLSX from "xlsx";

const excelDateToJSDate = (serial) => {
  if (typeof serial !== 'number') {
    if (typeof serial === 'string' && serial.match(/^\d{4}-\d{2}-\d{2}$/)) {
      return serial;
    }
    return null; 
  }
  const utc_days = Math.floor(serial - 25569);
  const utc_value = utc_days * 86400;
  const date_info = new Date(utc_value * 1000);

  const fractional_day = serial - Math.floor(serial) + 0.0000001;

  let total_seconds = Math.floor(86400 * fractional_day);

  const seconds = total_seconds % 60;
  total_seconds -= seconds;

  const hours = Math.floor(total_seconds / (60 * 60));
  const minutes = Math.floor(total_seconds / 60) % 60;
  
  const date = new Date(date_info.getFullYear(), date_info.getMonth(), date_info.getDate(), hours, minutes, seconds);
  
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');

  return `${year}-${month}-${day}`;
};


const ModalCargaMasivaEventos = ({ show, onClose, onSaveSuccess }) => {
  const [fileData, setFileData] = useState([]);
  const [fileName, setFileName] = useState("");
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState("");

  const handleFileChange = (e) => {
    const file = e.target.files[0];
    if (!file) return;

    setFileData([]);
    setError("");
    setFileName(file.name);
    setIsLoading(true);

    const reader = new FileReader();
    reader.onload = (event) => {
      try {
        const data = event.target.result;
        const workbook = XLSX.read(data, { type: "binary" });
        const sheetName = workbook.SheetNames[0];
        const worksheet = workbook.Sheets[sheetName];
        const json = XLSX.utils.sheet_to_json(worksheet);

        if (json.length === 0) {
          setError("El archivo está vacío o no tiene el formato correcto.");
          setIsLoading(false);
          return;
        }

        const parsedData = json.map((row, index) => {
          const fecha = excelDateToJSDate(row.Fecha || row.fecha);
          if (!fecha) {
            throw new Error(`La fecha en la fila ${index + 2} no es válida. Use el formato YYYY-MM-DD.`);
          }
          return {
            nombre: row.Titulo || row.titulo,
            fecha: fecha,
            periodo: row.Periodo || row.periodo,
          };
        }).filter(item => item.nombre && item.fecha && item.periodo);
        
        if(parsedData.length === 0){
             setError("No se encontraron registros válidos. Revisa que las columnas 'Titulo', 'Fecha' y 'Periodo' existan y tengan datos.");
        }

        setFileData(parsedData);
      } catch (err) {
        setError(err.message || "Error al procesar el archivo. Asegúrate de que sea un archivo Excel válido.");
        setFileData([]);
      } finally {
        setIsLoading(false);
      }
    };
    reader.onerror = () => {
        setError("No se pudo leer el archivo.");
        setIsLoading(false);
    };

    reader.readAsBinaryString(file);
  };

  const handleSubmit = async () => {
    setIsLoading(true);
    try {
      // await CalendarioService.createDiasFestivosMasivo(fileData);
      
      console.log("Payload listo para enviar al servicio:", fileData);

      await new Promise(resolve => setTimeout(resolve, 1000)); 

      Swal.fire({
        title: "Carga Exitosa",
        text: `Se han procesado ${fileData.length} eventos para ser guardados.`,
        icon: "success",
      });
      onSaveSuccess();
      handleClose();

    } catch (err) {
      setIsLoading(false);
      Swal.fire("Error", "Ocurrió un error al intentar guardar los eventos.", "error");
    }
  };

  const handleClose = () => {
    setFileData([]);
    setFileName("");
    setError("");
    setIsLoading(false);
    onClose();
  };

  return (
    <Modal show={show} onHide={handleClose} size="lg" centered>
      <Modal.Header closeButton>
        <Modal.Title>Carga Masiva de Eventos del Calendario</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <Alert variant="info">
          <p className="mb-1 fw-bold">Instrucciones:</p>
          <ul className="mb-0 small">
            <li>El archivo debe ser de tipo Excel (.xlsx).</li>
            <li>
              Debe contener las columnas: <strong>Titulo</strong>, <strong>Fecha</strong>, <strong>Fecha Fin</strong> (en caso de tener una), <strong>Color</strong> (Hexadecimal) y <strong>Periodo</strong>.
            </li>
            <li>La columna <strong>Fecha</strong> y <strong>Fecha Fin</strong> deben tener el formato de texto YYYY-MM-DD (ej: 2025-09-16).</li>
          </ul>
        </Alert>
        
        <Form.Group controlId="formFile" className="mb-3">
          <Form.Label>Seleccionar archivo de Excel</Form.Label>
          <Form.Control type="file" accept=".xlsx" onChange={handleFileChange} />
        </Form.Group>

        {isLoading && (
            <div className="text-center my-3">
                <Spinner animation="border" role="status">
                    <span className="visually-hidden">Procesando...</span>
                </Spinner>
                <p className="mt-2">Procesando archivo...</p>
            </div>
        )}

        {error && <Alert variant="danger">{error}</Alert>}

        {fileData.length > 0 && !isLoading && (
            <>
                <p className="fw-bold">Resumen de eventos a cargar ({fileData.length} encontrados):</p>
                <ListGroup style={{maxHeight: '200px', overflowY: 'auto'}}>
                    {fileData.map((item, index) => (
                        <ListGroup.Item key={index} className="d-flex justify-content-between">
                           <span>{item.nombre}</span>
                           <small className="text-muted">{item.fecha}</small>
                        </ListGroup.Item>
                    ))}
                </ListGroup>
            </>
        )}

      </Modal.Body>
      <Modal.Footer>
        <Button variant="outline-secondary" onClick={handleClose}>
          Cancelar
        </Button>
        <Button onClick={handleSubmit} disabled={fileData.length === 0 || isLoading}>
          {isLoading ? "Guardando..." : "Guardar Eventos"}
        </Button>
      </Modal.Footer>
    </Modal>
  );
};

export default ModalCargaMasivaEventos;
