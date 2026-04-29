import { Button, Form } from "react-bootstrap";
import Card from "../../../utilities/card/Card";
import { useEffect, useState } from "react";
import axios from "axios";
import { loadHook } from "@utils/lattice-design";
import { axiosInstance } from "@utils/axios.config";

const empleadosURL = `/recursos_humanos/empleado/obtenerEmpleados`;

export default function ListaEmpleados() {
  const [empleados, setEmpleados] = useState([]);
  const [empleadosData, setEmpleadosData] = useState(null);
  const [loading, setLoading] = loadHook("useLoader");

  useEffect(() => {
    setLoading(true);
    axios.get("/public/data/empleados.json").then((empleadosResp) => {
      console.log(empleadosResp.data);
      setEmpleados(empleadosResp.data);
    });

    axiosInstance.get(empleadosURL).then((empleadosResp) => {
      console.log(empleadosResp.data.slice(0, 10));
      setEmpleadosData(empleadosResp.data.slice(0, 10));
      setLoading(false);
    });
  }, []);

  return (
    <Card title="Empleados">
      <div className="my-3">
        <div className="d-flex gap-3">
          <Form.Control
            className="w-25 mb-4"
            type="text"
            placeholder="Nombre Completo"
          />
          <Form.Control className="w-25 mb-4" type="text" placeholder="RFC" />
          <Form.Control className="w-25 mb-4" type="text" placeholder="CURP" />
          <Button>Filtrar</Button>
          <Button>Excel</Button>
          <Button>PDF</Button>
        </div>

        <div className="table-responsive">
          <table className="table table-hover table-striped">
            <thead>
              <tr>
                <th>ID</th>
                <th>Nombre Completo</th>
                <th>RFC</th>
                <th>CURP</th>
                <th>Puesto</th>
                <th>Observaciones</th>
              </tr>
            </thead>
            <tbody>
              {empleados.map((empleado) => {
                return <DataExample key={empleado.id} data={empleado} />;
              })}
            </tbody>
          </table>
        </div>
      </div>
    </Card>
  );
}

function DataExample({ data }) {
  return (
    <tr>
      <td>{data.id}</td>
      <td>{data.nombreCompleto}</td>
      <td>{data.rfc}</td>
      <td>{data.curp}</td>
      <td>{data.puesto}</td>
      <td>{data.observaciones}</td>
    </tr>
  );
}
