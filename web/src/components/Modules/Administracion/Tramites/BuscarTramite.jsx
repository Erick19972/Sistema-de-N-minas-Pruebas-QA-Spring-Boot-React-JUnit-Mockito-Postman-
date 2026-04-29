import { Badge, Button } from "react-bootstrap";
import { Link } from "react-router-dom";
import { useEffect, useState } from "react";
import { loadHook as loadState } from "@utils/lattice-design";
import TableContainer from "@common/TableContainer";
import EmpleadoService from "@services/empleado.service";
import { axiosInstance } from "@utils/axios.config";

const tramitesURL = `/recursos_humanos/api/tramites`;

const opcionesFiltro = [
  { title: "Nombre", value: "nombre" },
  { title: "RFC", value: "rfc" },
  { title: "Estatus", value: "estatus" },
  { title: "Folio", value: "folio" },
  { title: "Tipo de trámite", value: "tipoTramite" },
];

export default function BuscarTramite() {
  const [allTramites, setAllTramites] = useState(null);
  const [loading, setLoading] = loadState("useLoader");
  const [tramites, setTramites] = useState(null);
  const [page, setPage] = useState(null);
  const [total, setTotal] = useState(null);

  useEffect(() => {
    setLoading(true);
    axiosInstance
      .get(tramitesURL)
      .then((tramitesResp) => {
        console.log("Tramites", tramitesResp);
        setAllTramites(tramitesResp.data);
        setTramites(tramitesResp.data.slice(0, 10));
        setPage(1);
        setTotal(tramitesResp.data.length);
        setLoading(false);
      })
      .catch((err) => {
        console.error(err);
        setLoading(false);
      });
  }, []);

  const handleChange = (event, value) => {
    setLoading(true);
    const startIdx = value * 10 - 10;
    setTramites(allTramites.slice(startIdx, startIdx + 10));
    setPage(value);
    setLoading(false);
  };

  const onSearch = (filtro, query) => {
    const page = 0;
    const rowsPerPage = 0;
    const dynamicURL =
      query != ""
        ? `${tramitesURL}?page=${page}&size=${rowsPerPage}&${filtro}=${query}`
        : tramitesURL;
    setLoading(true);
    axiosInstance.get(dynamicURL).then((tramitesResp) => {
      setTramites(tramitesResp.data.slice(0, 10));
      setTotal(tramitesResp.data.length);
      setPage(0);
      setLoading(false);
    });
  };

  return (
    <div>
      <TableContainer
        id={"TramitesTableUI"}
        title={"Tramites"}
        tableHeads={tableHeads}
        opcionesFiltro={opcionesFiltro}
        actionsTh={false}
        paginationConfig={{
          type: "md",
          page,
          total,
          handleChange,
        }}
        onSearch={onSearch}
        secondaryActions={null}
      >
        {tramites &&
          tramites.map((tramite) => {
            return (
              <TramiteRow
                key={`${tramite.folio}-${tramite.rfc}`}
                data={tramite}
              />
            );
          })}
      </TableContainer>
    </div>
  );
}

function TramiteRow({ data }) {
  let badgeConfig = { bg: "", title: "" };
  const [empleado, setEmpleado] = useState();
  switch (data.estatus) {
    case "EN_PROCESO":
      badgeConfig.bg = "warning";
      badgeConfig.title = "En Proceso";
      break;
    case "FINALIZADO":
      badgeConfig.bg = "success";
      badgeConfig.title = "Finalizado";
      break;
    case "CANCELADO":
      badgeConfig.bg = "danger";
      badgeConfig.title = "Cancelado";
      break;
    case "FIRMA_ELECTRONICA":
      badgeConfig.bg = "success";
      badgeConfig.title = "Firma electrónica";
      break;
    default:
      break;
  }

  useEffect(() => {
    const fetchEmpData = async () => {
      let emp = await EmpleadoService.getEmpleado(data.idEmpleado);
      setEmpleado(emp);
    };
    fetchEmpData();
  }, [data]);
  return (
    <tr>
      <td>
        {data.tipoTramiteId === 1 ? (
          <Link
            className="text-decoration-underline"
            to={"/gestion-plazas/tramites/alta/wizard"}
            state={{
              tramite: data,
              empleado: empleado,
              stateRFC: data.rfc,
              finalizado:
                data.estatus === "FINALIZADO"
                  ? true
                  : false,
            }}
          >
            {data.folio}
          </Link>
        ) : (
          <Link
            className="text-decoration-underline"
            to={"/gestion-plazas/tramites/wizard"}
            state={{
              tramite: data,
              empleado: empleado,
              finalizado:
                data.estatus === "FINALIZADO"
                  ? true
                  : false,
              nombreTramite: data.tramite,
            }}
          >
            {data.folio}
          </Link>
        )}
      </td>
      <td>{data.tramite}</td>
      <td>{data.rfc ? data.rfc : "--"}</td>
      <td>{`${data.nombre}`}</td>
      <td>{data.fechaInicio}</td>
      <td>{data.fechaFin}</td>
      <td>
        <div className="d-flex justify-content-end">
          <Badge
            bg={badgeConfig.bg}
            style={{
              color:
                // badgeConfig.bg == "warning"
                //   ? "black"
                "white",
            }}
          >
            {badgeConfig.title}
          </Badge>
        </div>
      </td>
    </tr>
  );
}

const tableHeads = [
  "Folio Trámite",
  "Trámite",
  "RFC",
  "Nombre Completo",
  "Fecha de Inicio",
  "Fecha de Finalización",
  "Estado de Trámite",
];
