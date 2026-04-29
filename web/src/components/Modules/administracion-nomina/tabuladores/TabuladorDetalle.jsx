import Card from "@utilitiesComponents/card/Card";

const TabuladorDetalle = ({ tab }) => {
  if (!tab) return null;

  const { id, ammount, cveFed, puesto, categoria, percepcion, tabulador } = tab;

  const formatCurrency = (value) => {
    return new Intl.NumberFormat("es-MX", {
      style: "currency",
      currency: "MXN",
    }).format(value || 0);
  };

  return (
    <Card title="Detalle del Tabulador">
      <div className="row mb-3">
        <div className="col-md-4">
          <strong>Clave Federal:</strong> {cveFed?.cvefed || "N/A"}
        </div>
        <div className="col-md-4">
          <strong>Puesto:</strong> {puesto?.name || "N/A"}
        </div>
        <div className="col-md-4">
          <strong>Categoría:</strong> {categoria?.name || "N/A"}
        </div>
      </div>

      <div className="mb-3">
        <strong>Percepción:</strong>
        <div className="border rounded p-2 bg-light">
          {`${percepcion?.codigoFederal} - ` || ""}
          {`${percepcion?.codigoEstatal} - ` || ""}
          {percepcion?.descripcion || "N/A"}
        </div>
      </div>

      <div className="row">
        <div className="col-md-6 mb-3">
          <h6 className="text-muted">Monto</h6>
          <p className="fs-5 text-success fw-bold">{formatCurrency(ammount)}</p>
        </div>
        <div className="col-md-6 mb-3">
          <h6 className="text-muted">Tipo de Tabulador</h6>
          <p className="fs-5">{tabulador.nombre.toUpperCase()}</p>
        </div>
      </div>
    </Card>
  );
};

export default TabuladorDetalle;
