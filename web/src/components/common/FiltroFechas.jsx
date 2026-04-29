import { Form } from "react-bootstrap";

const FiltroFechas = ({ desde, hasta, setDesde, setHasta, onBuscar }) => {
  return (
    <div className="ActionsToolbar d-flex gap-3 w-100 justify-content-between mb-2">
      <div className="d-flex align-items-center gap-2 w-75">
        <Form.Control
          type="date"
          value={desde}
          onChange={(e) => setDesde(e.target.value)}
          placeholder="Desde"
        />
        <Form.Control
          type="date"
          value={hasta}
          onChange={(e) => setHasta(e.target.value)}
          placeholder="Hasta"
        />
        <button className="btn btn-primary" onClick={onBuscar}>
          Buscar
        </button>
      </div>
    </div>
  );
};

export default FiltroFechas;
