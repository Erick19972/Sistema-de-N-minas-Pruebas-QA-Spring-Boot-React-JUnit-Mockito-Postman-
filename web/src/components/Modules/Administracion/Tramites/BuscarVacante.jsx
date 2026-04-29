import { Badge, Form } from "react-bootstrap";
import Card from "../../../utilities/card/Card";
import { Link } from "react-router-dom";

export default function BuscarVacante() {
  return (
    <Card title="Buscar vacante">
      <div className="my-3">
        <Form.Control
          className="w-25 mb-4"
          type="text"
          placeholder="Ingresa RFC o Vacante"
        />

        <div className="table-responsive">
          <table className="table table-hover">
            <thead>
              <tr>
                <th>Vacante (ID)</th>
                <th>Estatus</th>
                <th>R.F.C.</th>
                <th>Puesto</th>
                <th>Categoría</th>
                {/* <th>Clave Federal</th>
                <th>Numero de empleado</th>
                <th>Fecha de baja</th>
                <th>Tipo de Baja</th> */}
                <th>C.C.T.</th>
                {/* <th>Acciones</th> */}
                {/* <th>Plaza Presupuestal</th>
                <th>Tipo de Nómina</th> */}
              </tr>
            </thead>
            <tbody>
                <DataExample status={"primary"} rfc={"MYVAC01100110"}>Ocupada</DataExample>
                <DataExample status={"danger"} rfc={""}>Cerrada</DataExample>
                <DataExample status={"warning"} rfc={"MYVAC01100110"}>En Proceso</DataExample>
                <DataExample status={"warning"} rfc={"MYVAC01100110"}>En Proceso</DataExample>
                <DataExample status={"warning"} rfc={"MYVAC01100110"}>En Proceso</DataExample>
                <DataExample status={"warning"} rfc={""}>Pendiente o En Revision</DataExample>
                <DataExample status={"success"} rfc={""}>Abierta</DataExample>
            </tbody>
          </table>
        </div>
      </div>
    </Card>
  );
}

function DataExample({status, children, rfc}) {
  return (
    <tr>
      <td>
        <Link className="text-decoration-underline" to={"/gestion-plazas/vacante/MYVAC01100110"}>
          MYVACID01
        </Link>
      </td>
      <td>
        <Badge bg={status}>{children}</Badge>
      </td>
      <td>{rfc}</td>
      <td>Docente</td>
      <td>Escuela Primaria</td>
      {/* <td>Clave Federal</td>
                <td>Numero de empleado</td>
                <td>Fecha de baja</td>
                <td>Tipo de Baja</td> */}
      <td>C123ABC-10ABC</td>
      {/* <td>Plaza Presupuestal</td>
                <td>Tipo de Nómina</td> */}
    </tr>
  );
}
