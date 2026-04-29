import { Card, Button } from "react-bootstrap";
import TableContainer from "@common/TableContainer";

const ReportePagoDetalle = ({
  selectedPagoDetails,
  percepciones = [],
  deducciones = [],
  totalNeto = 0,
  totalDeducciones=0,
  totalPercepciones=0,
  onExportarPDF,
}) => {
  if (!selectedPagoDetails) return null;

  const formatCurrency = (amount) => {
    const number = parseFloat(amount);
    return isNaN(number)
      ? "$0.00"
      : number.toLocaleString("es-MX", { style: "currency", currency: "MXN" });
  };

  return (
    <Card>
      <Card.Body>
        <div className="d-flex justify-content-between align-items-center mb-3">
            <h5 className="m-0">Información del Empleado</h5>
            <Button onClick={onExportarPDF} variant="primary">
                Exportar a PDF
            </Button>
        </div>
        <div className="detalle-info-grid mb-4">
          <p>
            <strong>RFC:</strong> {selectedPagoDetails.rfc}
          </p>
          <p>
            <strong>Nombre:</strong> {selectedPagoDetails.nombre}
          </p>
          <p>
            <strong>Número de Empleado:</strong> {selectedPagoDetails.numEmp}
          </p>
          <p>
            <strong>Plaza:</strong> {selectedPagoDetails.plaza}
          </p>
          <p>
            <strong>Nivel de Sueldo:</strong> {selectedPagoDetails.nivelSueldo}
          </p>
          <p>
            <strong>CT:</strong> {selectedPagoDetails.ct}
          </p>
          <p>
            <strong>UD:</strong> {selectedPagoDetails.ud}
          </p>
          <p>
            <strong>Estatus:</strong> {selectedPagoDetails.estatus}
          </p>
          <p>
            <strong>Qna Ini:</strong> {selectedPagoDetails.qnaIni}
          </p>
          <p>
            <strong>Qna Fin:</strong> {selectedPagoDetails.qnaFin}
          </p>
          <p>
            <strong>Qna Proc:</strong> {selectedPagoDetails.qnaProc}
          </p>
          <p>
            <strong>No. Cuenta:</strong> {selectedPagoDetails.noCuenta}
          </p>
          <p>
            <strong>No. Cheque:</strong> {selectedPagoDetails.noCheque}
          </p>
          <p className="fw-bold ">
            LÍQUIDO A RECIBIR: {formatCurrency(totalNeto)}
          </p>
        </div>
        <div className="d-flex gap-4">
          <div className="w-100">
            <TableContainer
              title="Percepciones"
              tableHeads={["CLAVE ESTATAL", "DENOMINACIÓN", "IMPORTE"]}
            >
              {percepciones.map((p, index) => (
                <tr key={index}>
                  <td className="text-center">{p.claveEstatal}</td>
                  <td className="text-center">{p.descripcion}</td>
                  <td className="text-center">{formatCurrency(p.monto)}</td>
                </tr>
              ))}
            </TableContainer>
            <div className="text-end fw-bold mt-2">
              <p>
                Total Percepciones: {formatCurrency(totalPercepciones)}
              </p>
            </div>
          </div>

          <div className="w-100">
            <TableContainer
              title="Deducciones"
              tableHeads={["CLAVE ESTATAL", "DENOMINACION", "IMPORTE"]}
            >
              {deducciones.map((d, index) => (
                <tr key={index}>
                  <td className="text-center">{d.claveEstatal}</td>
                  <td className="text-center">{d.descripcion}</td>
                  <td className="text-center">{formatCurrency(d.monto)}</td>
                </tr>
              ))}
            </TableContainer>
            <div className="text-end fw-bold mt-2">
              <p>
                Total Deducciones: {formatCurrency(totalDeducciones)}
              </p>
            </div>
          </div>
        </div>
      </Card.Body>
    </Card>
  );
};

export default ReportePagoDetalle;
