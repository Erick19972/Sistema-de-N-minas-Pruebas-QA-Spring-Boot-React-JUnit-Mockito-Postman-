import { Badge, Button, Form } from "react-bootstrap";
import Card from "../../../utilities/card/Card";
import { Link } from "react-router-dom";
// import vacantesJSONData from "../../../../data-mockup/vacantes.json";
import { useEffect, useState } from "react";
import { useWizardControl } from "./Wizard";
import { axiosInstance } from "@utils/axios.config";

export default function TablaDeVacantes({ tipoVacante }) {
  // Llamada con Axios a endpoint "getVacantesAbiertas"
  // para obtener datos de vacantes disponibles
  // const [vacData, setVacData] = useState(vacantesJSONData);
  const [vacData, setVacData] = useState([]);
  const [vacCampos, setVacCampos] = useState([]);

  useEffect(() => {
    // Fetch data from the endpoint
    axiosInstance
      .get(`/recursos_humanos/vacantes`)
      .then((response) => {
        // console.log("vacdata", vacantesJSONData);
        // console.log(response.data);
        setVacData(response.data); // Set the array from the response
      })
      .catch((error) => {
        console.error("Error fetching vacantes:", error);
      });
  }, []); // Runs once on mount

  // useEffect(() => {
  //   // console.log(Object.keys(vacData[0]));
  //   setVacCampos(Object.keys(vacData[0]));
  // }, []);

  return tipoVacante != "default" ? (
    <div className="mt-5 m-auto">
      <Card title="Disponibles">
        <div className="my-3">
          {/* Input de buscar */}
          {/* <Form.Control
            className="w-25 mb-4"
            type="text"
            placeholder="Ingresa RFC o Vacante"
          /> */}

          <div className="table-responsive">
            <table className="table table-hover">
              <thead>
                <tr>
                  {/* {vacCampos.map((campo) => {
                    return <th key={campo}>{campo}</th>;
                  })} 
                                    <th>Tipo de Personal</th>  */}
                  <th>Centro de Trabajo</th>
                  <th>Puesto</th>
                  <th>Categoría</th>
                  <th>Clave Federal</th>

                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {vacData.map((vacDetalle) => {
                  // return <DataExample key={vacDetalle.rfc} data={vacDetalle} />
                  return (
                    <DataExample
                      key={vacDetalle.id}
                      data={vacDetalle}
                      tipoVacante={tipoVacante}
                    />
                  );
                })}
                {/* <DataExample />
                <DataExample /> */}
              </tbody>
            </table>
          </div>
        </div>
      </Card>
    </div>
  ) : (
    ""
  );
  // return (

  // );
}

function DataExample({ data, tipoVacante }) {
  const vacDetalle = Object.values(data);

  const [wizardControl] = useWizardControl();

  useEffect(() => {
    // console.log(data);
  }, []);

  if (data.estatus == "Abierta") {
    return (
      <tr>
        {/* {vacDetalle.map((vacDataPoint) => {
          return <td key={vacDataPoint}>{vacDataPoint}</td>;
        })} 

                <td>{data.tipoPersonal}</td>  */}
        <td>{data.cct}</td>
        <td>{data.puesto}</td>
        <td>{data.categoria}</td>
        <td>{data.claveFederal}</td>

        {/* <td>{data.categoria}</td>
        <td>{data.clave_federal}</td> */}

        {/* <td>2Maestro</td>
        <td>TCA</td>
        <td>E0185</td> */}
        <td>
          <Link
            onClick={() => {
              wizardControl.handleNext();
              // console.log("click on link");
            }}
            // to="wizard"
            className="text-decoration-underline"
            state={{
              tpVacante: tipoVacante,
              puesto: data.puesto,
              cct: data.cct,
              claveFederal: data.claveFederal,
            }}
          >
            <Button className="py-2">Continuar</Button>
          </Link>
        </td>
      </tr>
    );
  }
}
