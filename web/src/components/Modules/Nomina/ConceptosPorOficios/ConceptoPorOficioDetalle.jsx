import { Card } from "react-bootstrap";
import CodeEditor from "../../../ui/CodeEditor";

const ConceptoPorOficioDetalle = ({ concepto }) => {
  if (!concepto) return null;

  const {
    codigoEstatal,
    codigoFederal,
    descripcion,
    desde,
    empleadoId,
    hasta,
    id,
    monto,
    nombre,
    numOficio,
    numeroEmpleado,
    oficio,
    percepcionId,
    primerApellido,
    rfc,
    segundoApellido,
    tipoCalculo,
    reglaDetalle,
  } = concepto;

  const esPensionFormula =
    (percepcionId === 300 || codigoEstatal === "60") && tipoCalculo === 2;

  return (
    <Card>
      <Card.Body>
        <h5 className="mb-3">Información General</h5>
        <div className="row mb-2">
          <div className="col-md-6">
            <strong className="me-2"># Empleado:</strong>
            {Math.trunc(numeroEmpleado)}
          </div>
          <div className="col-md-6">
            <strong className="me-2">RFC:</strong>
            {rfc}
          </div>
        </div>

        <div className="row mb-2">
          <div className="col-md-12">
            <strong className="me-2">Nombre completo:</strong>
            {nombre} {primerApellido} {segundoApellido}
          </div>
        </div>

        <hr />
        <h5 className="mb-3">Concepto</h5>
        <div className="row mb-2">
          <div className="col-md-6">
            <strong className="me-2">Código Federal:</strong>
            {codigoFederal}
          </div>
          <div className="col-md-6">
            <strong className="me-2">Codigo Estatal:</strong>
            {codigoEstatal}
          </div>
        </div>
        <div className="mb-3">
          <strong>Descripción:</strong>
          <div className="border rounded p-2 bg-light mt-1">
            {descripcion || "No disponible"}
          </div>
        </div>
        {!esPensionFormula && (
        <div className="text-md-center">
          <strong className="text-dark fs-6 d-block">Monto:</strong>
          <span
            className={`
              fs-4 
              fs-md-3 
              fw-bold 
              ${monto < 0 ? "text-danger" : "text-success"} 
            `}
          >
            {`$${Number(monto).toLocaleString("es-MX", {
              minimumFractionDigits: 2,
              maximumFractionDigits: 2,
            })}`}
          </span>
        </div>
        )}
        <hr />
        <h5 className="mb-3">Oficio</h5>
        <div className="row mb-2">
          <div className="col-md-6">
            <strong className="me-2">Número de Oficio:</strong>
            {numOficio || "—"}
          </div>
          <div className="col-md-6">
            <strong className="me-2">Oficio:</strong>
            {oficio || "—"}
          </div>
        </div>

        <hr />

        <h5 className="mb-3">Periodo</h5>
        <div className="row mb-2">
          <div className="col-md-6">
            <strong className="me-2">Desde:</strong>
            {desde || "—"}
          </div>
          <div className="col-md-6">
            <strong className="me-2">Hasta:</strong>
            {hasta || "—"}
          </div>
        </div>
        <hr />
        {esPensionFormula && (
          <>
            <h5 className="mb-3">Detalle de la Fórmula (Pensión)</h5>
            {reglaDetalle ? (
              <>
                <div className="row mb-2">
                  <div className="col-md-4">
                    <strong className="me-2">Tipo Regla:</strong>
                    {reglaDetalle.tipoRegla}
                  </div>
                  <div className="col-md-8">
                    <strong className="me-2">ID Regla:</strong>
                    {reglaDetalle.id}
                  </div>
                </div>
                <div className="mb-3">
                  <strong>Descripción:</strong>
                  <div className="border rounded p-2 bg-light mt-1">
                    {reglaDetalle.descripcion || "Sin descripción"}
                  </div>
                </div>
                <div className="mb-3">
                  <strong>Contenido de la Fórmula:</strong>
                  <CodeEditor
                    value={reglaDetalle.contenidoRegla || "Sin fórmula"}
                    height="200px" 
                    readOnly={true} 
                  />
                </div>
              </>
            ) : (
              <p className="text-muted">
                No se encontraron detalles de la regla asociada.
              </p>
            )}
            <hr />
          </>
        )}
      </Card.Body>
    </Card>
  );
};

export default ConceptoPorOficioDetalle;
