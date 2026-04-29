import { Button, ButtonGroup, Form } from "react-bootstrap";
import { useEffect, useState } from "react";
import { loadHook } from "@utils/lattice-design";
import { Link } from "react-router-dom";
import TableContainer from "@common/TableContainer";
import { axiosInstance } from "@utils/axios.config";

import { AgGridReact } from "ag-grid-react";
import {
  AllCommunityModule,
  ModuleRegistry,
} from "ag-grid-community";
import { useRef } from "react";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";

ModuleRegistry.registerModules([AllCommunityModule]);

const empleadosURL = `/recursos_humanos/empleados`;

export default function EmpleadosUI() {
  const [loading, setLoading] = loadHook("useLoader");
  const [empleados, setEmpleados] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(100);

  useEffect(() => {
    const dynamicURL = `${empleadosURL}?page=${page}&size=${rowsPerPage}`;
    setLoading(true);

    axiosInstance.get(dynamicURL).then((empleadosResp) => {
      setEmpleados(empleadosResp.data.content);
      setTotal(empleadosResp.data.totalElements);
      setLoading(false);
      axiosInstance.get(empleadosURL).then((resp) => {
        console.log(resp);
      });
    });
  }, []);

  useEffect(() => {
    setLoading(true);
    const dynamicURL = `${empleadosURL}?page=${page}&size=${rowsPerPage}`;

    axiosInstance.get(dynamicURL).then((empleadosResp) => {
      setEmpleados(empleadosResp.data.content);
      setLoading(false);
    });
  }, [page]);

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setLoading(true);
    setRowsPerPage(event.target.value);
    const dynamicURL = `${empleadosURL}?page=${page}&size=${event.target.value}`;

    if (page != 0) {
      setPage(0);
    } else {
      axiosInstance
        .get(dynamicURL)
        .then((empleadosResp) => {
          console.log(empleadosResp.data);
          setEmpleados(empleadosResp.data.content);
          setLoading(false);
        });
    }
  };

  const onSearch = (filtro, query) => {
    const dynamicURL = `${empleadosURL}?page=${page}&size=${rowsPerPage}&${filtro}=${query}`;
    console.log(dynamicURL);

    setLoading(true);

    axiosInstance.get(dynamicURL).then((empleadosResp) => {
      setEmpleados(empleadosResp.data.content);
      setTotal(empleadosResp.data.totalElements);
      setLoading(false);
    });
  };

  return (
    <TableContainer
      id={"EmpleadosTableUI"}
      title={"Empleados"}
      tableHeads={tableHeads}
      opcionesFiltro={opcionesFiltro}
      onSearch={onSearch}
      paginationConfig={{
        type: "lg",
        page,
        total,
        handleChangePage,
        rowsPerPage,
        handleChangeRowsPerPage,
      }}
    >
      {empleados.map((empleado) => {
        return (
          <TRData_Empleado
            key={empleado.idNumeroEmpleado}
            data={empleado}
          />
        );
      })}
    </TableContainer>
  );
}

// Empleado subcomponent: Renders a single employee as a table row
function TRData_Empleado({ data }) {
  const datosPersonalesURL =
    "/gestion-plazas/empleados/datos-personales";
  Object.keys(data).map((d) => {
    data[d] = data[d] != null ? data[d] : "null";
  });

  console.log("datosPersonalesURL", datosPersonalesURL);

  return (
    <tr>
      {/* <td>{data.idNumeroEmpleado}</td> */}
      <td>{data.numeroEmpleado}</td>
      <td>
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
      </td>
      <td>{`${data.persona.nombre} ${data.persona.primerApellido} ${data.persona.segundoApellido}`}</td>
      {/* <td>{data.nss}</td> */}
      <td>{data.curp}</td>
      {/* <td>{data.cedula}</td> */}
      {/* <td>{data.anioEgreso}</td> */}
      {/* <td>{data.nivelMaximoDeEstudiosId}</td> */}
      {/* <td>{data.escuelaEgreso}</td> */}
      {/* <td>{data.area}</td> */}
      {/* <td>{data.email}</td> */}
      {/* <td>{data.telefono}</td> */}
      {/* <td>{data.generoId}</td> */}
      {/* <td>{data.estadoCivilId}</td> */}
      {/* <td className="center">
        <Button>Editar</Button>
      </td> */}
    </tr>
  );
}

const opcionesFiltro = [
  { title: "Nombre", value: "nombre" },
  { title: "RFC", value: "rfc" },
  // { title: "NSS", value: "nss" },
  { title: "CURP", value: "curp" },
  { title: "Num. Empleado", value: "numeroEmpleado" },
  // { title: "Cédula", value: "cedula" },
];

const tableHeads = [
  // "ID",
  "Numero Empleado",
  "RFC",
  "Nombre Completo",
  // "NSS",
  "CURP",
  // "Cédula",
  // "Egreso",
  // "Estudios",
  // "Esc. Egreso",
  // "Área",
  // "Email",
  // "Teléfono",
  // "Género",
  // "Estado Civil",
];
