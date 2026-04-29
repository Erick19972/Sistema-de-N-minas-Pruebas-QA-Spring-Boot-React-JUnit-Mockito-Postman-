import { useEffect, useState } from "react";
import TableContainer from "@common/TableContainer";
import {
  loadHook,
  loadHook as loadState,
  SharedState,
} from "@utils/lattice-design";
import { Button, Card, Modal } from "react-bootstrap";
import { LinearProgress } from "@mui/material";
import { axiosInstance } from "@utils/axios.config";

const usePlazaId = SharedState(null);

export default function CapitalHumanoComponent({
  tableTitle = "Capital Humano",
  withSelectButton = false,
  onClickSelectButton,
}) {
  const [empleadosData, setEmpleadosData] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState(0);
  const [isLoading, setIsLoading] = loadState("useLoaderCapitalHumano");

  const tableHeads = [
    // "ID Plaza",
    "Clave Presupuestal",
    "Código de Pago",
    "Unidad",
    "SubUnidad",
    "Clave Federal",
    "Horas",
    "Nivel Sueldo",
    "Motivo",
    "Consecutivo",
    "Número",
  ];

  const opcionesFiltro = [
    { title: "ID Plaza", value: "plaza_id" },
    {
      title: "Clave Presupuestal",
      value: "clavePresupuestal",
    },
    { title: "CVE Federal", value: "cvefed" },
    { title: "COD", value: "cod" },
    { title: "Cons", value: "cons" },
    { title: "Horas", value: "horas" },
    { title: "Motivo", value: "motivo" },
    { title: "Nivel Sueldo", value: "nivel_sueldo" },
    { title: "Unidad", value: "unidad" },
    { title: "SubUnidad", value: "subUnidad" },
    { title: "Número", value: "numero" },
  ];

  const [selectedPlazaId, setSelectedPlazaId] = usePlazaId();
  const [show, setShow] = useState(false);

  const handleClose = () => {
    setShow(false);
    setSelectedPlazaId(null);
  };

  const handleShow = (plazaId) => {
    console.log("handleShow: Recibido plazaId =", plazaId);
    setSelectedPlazaId(plazaId);
    setShow(true);
  };

  const fetchData = async (
    currentPage = page,
    currentRowsPerPage = rowsPerPage,
    filters = {}
  ) => {
    setIsLoading(true);
    try {
      const response = await axiosInstance.get(
        `/recursos_humanos/api/nomina/capital-humano/plazas`,
        {
          params: {
            page: currentPage,
            size: currentRowsPerPage,
            ...filters,
          },
        }
      );

      const responseData = response.data;
      const plazas = responseData.content;

      if (Array.isArray(plazas)) {
        setEmpleadosData(plazas);
        setTotal(responseData.totalElements);
      } else {
        console.error(
          "La propiedad 'content' de la API no es un array:",
          plazas
        );
        setEmpleadosData([]);
        setTotal(0);
      }
    } catch (error) {
      console.error("Error al obtener las plazas:", error);
      setEmpleadosData([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  };

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
    fetchData(newPage, rowsPerPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(event.target.value);
    setPage(0);
    fetchData(0, event.target.value);
  };

  useEffect(() => {
    fetchData();
  }, []);

  const onSearch = (key, val) => {
    setPage(0);
    fetchData(0, rowsPerPage, { [key]: val });
  };

  return (
    <>
      <EmpleadoModal show={show} handleClose={handleClose} />

      <TableContainer
        id="CapitalHumanoTable"
        title={tableTitle}
        tableHeads={tableHeads}
        onSearch={onSearch}
        opcionesFiltro={opcionesFiltro}
        paginationConfig={{
          type: "lg",
          page,
          total,
          handleChangePage,
          rowsPerPage,
          handleChangeRowsPerPage,
        }}
        actionsTh={withSelectButton}
      >
        {isLoading ? (
          <tr>
            <td colSpan={tableHeads.length + (withSelectButton ? 1 : 0)}>
              <LinearProgress />
            </td>
          </tr>
        ) : empleadosData.length === 0 ? (
          <tr>
            <td
              colSpan={tableHeads.length + (withSelectButton ? 1 : 0)}
              className="text-center py-4"
            >
              No hay datos disponibles.
            </td>
          </tr>
        ) : (
          empleadosData.map((empleado) => (
            <tr key={empleado.plaza_id}>
              {/* <td>
                  {empleado.plaza_id || "N/A"}
                </td> */}
              <td
                onClick={() => {
                  handleShow(empleado.plaza_id);
                }}
                className="link"
              >
                {empleado.clavePresupuestal || "N/A"}
              </td>
              <td>{empleado.cod || "N/A"}</td>
              <td>{Number(empleado.unidad) || "N/A"}</td>
              <td>{Number(empleado.subUnidad) || "N/A"}</td>
              <td>{empleado.cvefed || "N/A"}</td>
              <td>{empleado.horas || "N/A"}</td>
              <td>{empleado.nivel_sueldo || "N/A"}</td>
              <td>{Number(empleado.motivo) || "N/A"}</td>
              <td>{Number(empleado.cons) || "N/A"}</td>
              <td>{Number(empleado.numero) || "N/A"}</td>

              {withSelectButton && (
                <td>
                  <Button
                    className="py-2"
                    onClick={() => onClickSelectButton(empleado)}
                  >
                    Seleccionar
                  </Button>
                </td>
              )}
            </tr>
          ))
        )}
      </TableContainer>
    </>
  );
}

function EmpleadoModal({ show, handleClose }) {
  const [loadingData, setLoadingData] = useState(false);
  const [plazaId, setPlazaId] = usePlazaId();
  const [plazaDetails, setPlazaDetails] = useState(null);
  const [mainEmployeeDetails, setMainEmployeeDetails] = useState(null);

  useEffect(() => {
    const fetchModalData = async () => {
      if (!plazaId) {
        setPlazaDetails(null);
        setMainEmployeeDetails(null);
        return;
      }

      setLoadingData(true);
      try {
        console.log(
          `EmpleadoModal: Iniciando petición de detalles de plaza para ID: ${plazaId}`
        );
        // CORRECCIÓN PRINCIPAL: Uso de BACKEND_URL
        const plazaResponse = await axiosInstance.get(
          `/recursos_humanos/api/nomina/capital-humano/plazas/${plazaId}`
        );
        setPlazaDetails(plazaResponse.data);
        console.log("Detalles de plaza obtenidos:", plazaResponse.data);

        console.log(
          `EmpleadoModal: Iniciando petición de empleados para plaza ID: ${plazaId}`
        );
        // CORRECCIÓN PRINCIPAL: Uso de BACKEND_URL
        const employeesResponse = await axiosInstance.get(
          `/recursos_humanos/api/nomina/capital-humano/plazas/${plazaId}/empleados`
        );
        const employees = employeesResponse.data.empleadoActual;

        if (Array.isArray(employees) && employees.length > 0) {
          setMainEmployeeDetails(employees[0]);
        } else {
          setMainEmployeeDetails(null);
          console.warn(
            `No se encontraron empleados para la plaza ID: ${plazaId}`
          );
        }
      } catch (error) {
        console.error("Error al obtener datos para el modal:", error);
        setPlazaDetails(null);
        setMainEmployeeDetails(null);
      } finally {
        setLoadingData(false);
      }
    };

    fetchModalData();
  }, [plazaId]);

  return (
    <Modal show={show} onHide={handleClose} size="lg">
      <Modal.Header closeButton>
        <Modal.Title>Información de Plaza y Empleado</Modal.Title>
      </Modal.Header>
      {loadingData && <LinearProgress />}
      <Modal.Body
        className="d-flex flex-column gap-5 mx-5 my-3"
        style={{ maxHeight: "70vh" }}
      >
        {!loadingData && (
          <>
            <DatosPlazaDetalle plaza={plazaDetails} />

            {mainEmployeeDetails ? (
              <DatosPrincipalesEmpleado empleado={mainEmployeeDetails} />
            ) : (
              <p className="text-center">
                No se encontró información de empleado para esta plaza.
              </p>
            )}
          </>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button onClick={handleClose}>Cerrar</Button>
      </Modal.Footer>
    </Modal>
  );
}

function DatosPlazaDetalle({ plaza }) {
  const [theme] = loadHook("useTheme");
  const plazaObject = [
    // { label: "ID", key: "id" },
    // { label: "Clave Presupuestal", key: "clavePresupuestal" },
    { label: "Código", key: "cod" },
    { label: "Unidad", key: "unidad" },
    { label: "SubUnidad", key: "subUnidad" },
    {
      label: "CVE Federal",
      key: "cvefed",
      nestedKey: "cvefed",
    },
    { label: "Horas", key: "horas" },
    { label: "Nivel Sueldo", key: "nivelSueldo" },
    { label: "Motivo", key: "motivo" },
    { label: "Cons", key: "cons" },
    { label: "Número", key: "numero" },
  ];

  return (
    <div>
      <p className="mb-2">
        <b>Clave Presupuestal:</b>
      </p>
      <h2 className={`mb-4 text-decoration-underline text-${theme}`}>
        {plaza
          ? `${plaza.clavePresupuestal || "N/A"}`
          : "No hay datos de plaza"}
      </h2>
      <div className="d-flex flex-column gap-2">
        {plazaObject.map((plazaProp, idx) => {
          return (
            <div className="d-flex gap-2" key={idx}>
              <span>{plazaProp.label}:</span>
              <b>
                {plazaProp.nestedKey &&
                plaza?.[plazaProp.key]?.[plazaProp.nestedKey]
                  ? plaza[plazaProp.key][plazaProp.nestedKey]
                  : (plaza && formatInfo(plaza[plazaProp.key])) || "—"}
              </b>
            </div>
          );
        })}
      </div>
    </div>
  );
}
function formatInfo(info) {
  return typeof info == "string" ? info.replace(".0", "") : info;
}

function DatosPrincipalesEmpleado({ empleado }) {
  const [theme] = loadHook("useTheme");
  const employeeInfoFields = [
    // { label: "Número Empleado", key: "numeroEmpleado" },
    // { label: "Nombre", key: "nombre" },
    // { label: "Primer Apellido", key: "primerApellido" },
    // { label: "Segundo Apellido", key: "segundoApellido" },
    { label: "RFC", key: "rfc" },
    { label: "CURP", key: "curp" },
    { label: "Email", key: "email" },
    { label: "Teléfono", key: "telefono" },
    { label: "NSS", key: "nss" },
    { label: "Estado Civil", key: "estadoCivil" },
    { label: "Género", key: "genero" },
    // { label: "Tipo Nómina", key: "tipoNomina" },
    // {
    //     label: "Nivel Máximo de Estudios ID",
    //     key: "nivelMaximoDeEstudiosId",
    // },
    { label: "Año Egreso", key: "anioEgreso" },
    { label: "Escuela Egreso", key: "escuelaEgreso" },
    { label: "Cédula", key: "cedula" },
    { label: "Desde", key: "desde" },
    { label: "Hasta", key: "hasta" },
    { label: "Área", key: "area" },
    { label: "Act/Inact", key: "actInact" },
    // { label: "Filiación ID", key: "filiacionId" },
    {
      label: "Folio Credencial",
      key: "folioCredencial",
    },
  ];

  return (
    <div>
      <p className="mb-1">
        {"Numero de Empleado: "}
        <b>{empleado && Number(empleado["numeroEmpleado"])}</b>
      </p>
      <h2 className={`mb-4 text-decoration-underline text-${theme}`}>
        {empleado
          ? `${empleado.nombre || ""} ${empleado.primerApellido || ""} ${
              empleado.segundoApellido || ""
            }`.trim() || "No hay datos de empleado"
          : "No hay datos de empleado"}
      </h2>
      <div className="d-flex flex-column gap-2">
        {employeeInfoFields.map((field, idx) => {
          return (
            <div className="d-flex gap-2" key={idx}>
              <span>{field.label}:</span>
              <b>{empleado?.[field.key] || "—"}</b>
            </div>
          );
        })}
      </div>
    </div>
  );
}
