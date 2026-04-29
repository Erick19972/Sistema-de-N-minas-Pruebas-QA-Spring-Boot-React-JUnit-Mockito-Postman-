import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { axiosInstance } from "@utils/axios.config";
import { AgGridReact } from "ag-grid-react";
import {
  AllCommunityModule,
  ModuleRegistry,
} from "ag-grid-community";
import { loadHook } from "@utils/lattice-design";
import { useRef } from "react";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";
import LoaderFullWidth from "@common/LoaderFullWidth";
import Card from "@utilitiesComponents/card/Card";
import { Button, Form } from "react-bootstrap";

ModuleRegistry.registerModules([AllCommunityModule]);

const empleadosURL = `/recursos_humanos/empleados`;
const datosPersonalesURL =
  "/gestion-plazas/empleados/datos-personales";

export default function EmpleadosV2() {
  const [searchQuery, setSearchQuery] = useState("");
  // const [loading, setLoading] = loadHook("useLoader");
  const [empleados, setEmpleados] = useState(null);

  const columnDefs = getColumnDefs();

  useEffect(() => {
    // setLoading(true);
    axiosInstance.get(empleadosURL).then((resp) => {
      console.log(resp);
      setEmpleados(resp.data.content);
      // setLoading(false);
    });
  }, []);

  if (!empleados) {
    return <LoaderFullWidth msg="Cargando..." />;
  }

  return (
    <Card title="Empleados">
      <Acciones
        searchQuery={searchQuery}
        setSearchQuery={setSearchQuery}
      />
      <div style={{ height: "70vh", width: "100%" }}>
        {empleados && (
          <AgGridReact
            rowData={empleados}
            columnDefs={columnDefs}
            localeText={AG_GRID_LOCALE_ES}
            defaultColDef={{
              flex: 2,
              sortable: true,
              filter: true,
            }}
            quickFilterText={searchQuery}
          />
        )}
      </div>
    </Card>
  );
}

const getColumnDefs = () => [
  {
    headerName: "Num. Empleado",
    field: "numeroEmpleado",
    flex: 1,
  },
  {
    headerName: "RFC",
    valueGetter: ({ data }) => {
      return data.persona.rfc;
    },
    cellRenderer: ({ data }) => {
      return <RFCCell data={data} />;
    },
  },
  {
    headerName: "Nombre Completo",
    valueGetter: ({ data }) => {
      return `${data.persona.nombre} ${data.persona.primerApellido} ${data.persona.segundoApellido}`;
    },
  },
  {
    headerName: "CURP",
    field: "curp",
  },
];

function RFCCell({ data }) {
  return (
    <div>
      {data.persona.rfc ? (
        <Link
          className="link"
          to={datosPersonalesURL}
          state={{
            rfc: data.persona.rfc,
            tipoEmpleado: data.tipoEmpleado,
            estudios: data.estudios,
          }}
        >
          {data.persona.rfc}
        </Link>
      ) : (
        "null"
      )}
    </div>
  );
}

function Acciones({ searchQuery, setSearchQuery }) {
  return (
    <div className="d-flex gap-2 mb-3">
      <Form.Control
        style={{ width: "20rem" }}
        type="text"
        placeholder="Buscar"
        value={searchQuery}
        onChange={(e) => setSearchQuery(e.target.value)}
      />
      <Button>{"Buscar"}</Button>
    </div>
  );
}
