import { useEffect, useState, useMemo } from "react";
import PlazaService from "@services/plaza.service";
import TableContainer from "@common/TableContainer";
import {
  loadHook,
  loadHook as loadState,
  SharedState,
} from "@utils/lattice-design";
import { Button, Card, Modal } from "react-bootstrap";
import { LinearProgress } from "@mui/material";
import DividirPlazaModal from "./DividirPlazaModal";
import { axiosInstance } from "@utils/axios.config";

const usePlaza = SharedState(null);

const empleadosPlazaURL = (idPlaza) =>
  `/recursos_humanos/api/nomina/capital-humano/plazas/${idPlaza}/empleados`;

export default function ReporteDeInventarioDePlazasCopia({
  tableTitle = "Plazas Presupuestales",
  withSelectButton = false,
  onClickSelectButton,
}) {
  const [plazasData, setPlazasData] = useState([]);
  const [vacData, setVacData] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const tableHeads = [
    "Clave Plaza",
    "Centro de Trabajo",
    "Clave Presupuestal",
    "Código de Pago",
    "Unidad",
    "SubUnidad",
    "Clave Federal",
    "Puesto",
    "Categoría",
    "Horas",
    "Acciones",
  ];

  const [showDividirModal, setShowDividirModal] = useState(false);
  const [plazaSeleccionada, setPlazaSeleccionada] = useState(null);
  const opcionesFiltro = [
    { title: "C.T.", value: "centroTrabajo" },
    { title: "Clave Presupuestal", value: "plaza" },
    { title: "Puesto", value: "puesto" },
  ];
  const [activeFilters, setActiveFilters] = useState({});

  const [plaza, setPlaza] = usePlaza();
  const [show, setShow] = useState(false);
  const handleClose = () => setShow(false);
  const handleShow = (newPlaza) => {
    setPlaza(newPlaza);
    setShow(true);
  };
  const [plazasActuales, setPlazasActuales] = useState(null);
  const [mostrarTabla, setMostrarTabla] = useState(true);

  // Fetch que normaliza el campo plaza.plaza y hace match
  const fetchData = async (
    currentPage = page,
    currentRowsPerPage = rowsPerPage
  ) => {
    setIsLoading(true);
    try {
      const response = await PlazaService.getNominPlazasDivisible(
        currentPage,
        currentRowsPerPage,
        activeFilters
      );
      const plazas = response.content || [];
      const enrichedData = await Promise.all(
        plazas.map(async (plaza) => {
          let puestosPorClave = [];
          if (plaza.cvefed) {
            try {
              puestosPorClave = await PlazaService.getPuestosPorClaveFederal(
                plaza.cvefed
              );
            } catch (error) {
              console.warn(
                `No se pudieron obtener puestos para ${plaza.cvefed}`
              );
            }
          }
          return { ...plaza, puestosRelacionados: puestosPorClave };
        })
      );
      setPlazasData(enrichedData);
      setTotal(response.totalElements || 0);
    } catch (error) {
      console.error("Error al obtener las plazas de Capital Humano:", error);
      setPlazasData([]);
      setTotal(0);
    } finally {
      setIsLoading(false);
    }
  };

  const handleOpenDividir = (plaza) => {
    setPlazaSeleccionada(plaza);
    setShowDividirModal(true);
  };

  const handleCloseDividir = () => {
    setShowDividirModal(false);
    setPlazaSeleccionada(null);
  };

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(event.target.value);
    setPage(0);
  };

  useEffect(() => {
    fetchData();
    // console.log("vacdata", vacData);
  }, []);

  useEffect(() => {
    fetchData();
  }, [page, rowsPerPage, activeFilters]);

  const onSearch = (filtro, query) => {
    setPage(0);
    setActiveFilters({ [filtro]: query });
  };

  // Función asíncrona que se encarga de asignar una plaza a un empleado
  //const handleAsignarEmpleadoPlaza = async (plazaSeleccionada) => {

  // Muestra en consola el ID de la plaza seleccionada que se va a asignar
  //console.log("➡️ Asignando plaza_id:", plazaSeleccionada.plaza_id);

  // Se crea un objeto "payload" con los datos necesarios para enviar al backend
  //  const payload = {
  //empleadoId: 230,              // ID del empleado a asignar (debes sustituir por el real dinámico)
  // plazaId: plazaSeleccionada.plaza_id, // ID de la plaza tomada desde el objeto que se pasó al dar clic
  // centroTrabajoId: 13,         // ID del centro de trabajo (también puede necesitar ser dinámico)
  // fechaInicio: "",             // Campo vacío por ahora (puede ser usado para registrar desde cuándo aplica)
  //  fechaFin: ""                 // Campo vacío también, útil para definir hasta cuándo estará asignado
  //  };

  // try {
  // Llama al servicio que envía el payload al backend para realizar la asignación
  //    const response = await PlazaService.asignarEmpleadoAPlaza(payload);

  // Si la petición es exitosa, imprime la respuesta en consola
  //      console.log("✅ Asignación realizada:", response);

  // Muestra un mensaje al usuario indicando que la asignación fue exitosa
  //      alert("Asignación realizada con éxito.");
  //  } catch (error) {
  // Si ocurre un error, lo imprime en consola
  //     console.error("❌ Error en la asignación:", error);

  // Y también se muestra un mensaje de error al usuario
  //      alert("Error al asignar plaza.");
  //  }
  //};

  // Función que asigna una plaza a un empleado utilizando un centroTrabajoId dinámico
  const handleAsignarEmpleadoPlaza = async (
    plazaSeleccionada,
    centroTrabajoId
  ) => {
    // Muestra en consola el ID de la plaza que se va a asignar
    console.log("➡️ Asignando plaza_id:", plazaSeleccionada.plaza_id);

    // Muestra en consola el ID del centro de trabajo obtenido desde el backend
    console.log("🏢 CentroTrabajoId recibido:", centroTrabajoId);

    // Obtiene el objeto persona guardado en localStorage bajo la clave "personaData"
    const rawData = localStorage.getItem("personaData");

    // Inicializa una variable para guardar el objeto parseado
    let personaData = null;

    try {
      // Intenta convertir el string JSON del localStorage en un objeto JavaScript
      personaData = JSON.parse(rawData);
    } catch (error) {
      // Si ocurre un error al parsear, se muestra en consola
      console.error("❌ Error al parsear personaData:", error);

      // Se alerta al usuario que no se pudieron obtener los datos del empleado
      alert("No se pudieron obtener los datos del empleado.");

      // Se detiene la ejecución de la función
      return;
    }

    // Extrae el ID del empleado desde el objeto ya parseado
    const empleadoId = personaData?.idEmpleado;

    // Verifica si el ID del empleado es válido, si no, muestra una alerta
    if (!empleadoId) {
      alert("No se encontró el ID del empleado.");
      return;
    }

    // Se construye el objeto "payload" con los datos requeridos para asignar la plaza
    const payload = {
      empleadoId: empleadoId, // ID del empleado obtenido de localStorage
      plazaId: plazaSeleccionada.plaza_id, // ID de la plaza seleccionada desde la tabla
      centroTrabajoId: centroTrabajoId, // ID del centro de trabajo obtenido vía API
      fechaInicio: "", // Fecha de inicio (puede ser llenada luego)
      fechaFin: "", // Fecha de fin (opcional, vacía por ahora)
    };

    try {
      // Llama al servicio para asignar la plaza usando el payload
      const response = await PlazaService.asignarEmpleadoAPlaza(payload);

      // Muestra en consola la respuesta del backend si fue exitosa
      console.log("✅ Asignación realizada:", response);

      // Notifica al usuario que la plaza fue asignada con éxito
      alert("Asignación realizada con éxito.");
    } catch (error) {
      // Si ocurre un error durante la asignación, se muestra en consola
      console.error("❌ Error en la asignación:", error);

      // Muestra una alerta al usuario indicando que la operación falló
      alert("Error al asignar plaza.");
    }
  };

  const handleVerPlazasActuales = async () => {
    console.log("🚀 Ejecutando handleVerPlazasActuales");

    const rawData = localStorage.getItem("personaData");
    console.log("📦 Datos crudos del localStorage:", rawData);

    let personaData = null;
    try {
      personaData = JSON.parse(rawData);
    } catch (error) {
      console.error("❌ Error al parsear personaData:", error);
      alert("Error al leer los datos del empleado.");
      return;
    }

    const idEmpleado = personaData?.idEmpleado;
    console.log("🆔 ID del Empleado obtenido:", idEmpleado);

    if (!idEmpleado) {
      alert("No se encontró el idEmpleado");
      return;
    }

    const url = `/recursos_humanos/empleados/${idEmpleado}/plazas`;
    console.log("🌐 Llamando a:", url);

    try {
      const response = await axiosInstance.get(url);
      const data = response.data;

      setPlazasActuales(data);

      // ✅ Solo ocultar tabla si el arreglo tiene elementos
      if (data?.plazas_actuales?.length > 0) {
        setMostrarTabla(false);
      } else {
        // 🧾 Si no hay plazas actuales, asegúrate de mostrar la tabla
        setMostrarTabla(true);
      }
    } catch (error) {
      console.error(
        "❌ Error al obtener plazas actuales:",
        error.response || error
      );
      alert("Error al consultar plazas del empleado");
    }
  };

  const consultarCentroTrabajo = async (claveCct) => {
    try {
      const centroTrabajo = await PlazaService.getCentroTrabajoPorClaveCCT(
        claveCct
      );
      console.log("✅ Centro de Trabajo consultado:", centroTrabajo);
      return centroTrabajo;
    } catch (error) {
      console.error("❌ Error al consultar centro de trabajo:", error);
      alert("Error al obtener los datos del Centro de Trabajo.");
      return null;
    }
  };

  const cleanDecimals = (value) => {
    if (value == null) return "—";
    const str = value.toString();
    return str.endsWith(".0") ? str.replace(".0", "") : str;
  };

  return (
    <>
      <PlazaModal show={show} handleClose={handleClose} />
      <DividirPlazaModal
        show={showDividirModal}
        handleClose={handleCloseDividir}
        plaza={plazaSeleccionada}
      />

      {plazasActuales?.plazas_actuales?.length > 0 && !mostrarTabla ? (
        <>
          {plazasActuales.plazas_actuales.map((plaza, idx) => (
            <div
              key={idx}
              style={{
                backgroundColor: "#fff",
                border: "1px solid #ccc",
                borderRadius: "8px",
                padding: "1rem",
                marginBottom: "1rem",
                boxShadow: "0 2px 6px rgba(0, 0, 0, 0.05)",
              }}
            >
              <h5 style={{ color: "#7c0a02", marginBottom: "1rem" }}>
                Plaza: {plaza.plazaConcat || "—"}
              </h5>
              <div className="row">
                <div className="col-md-6">
                  <strong>ID:</strong> {cleanDecimals(plaza.id)}
                </div>
                <div className="col-md-6">
                  <strong>Unidad:</strong> {cleanDecimals(plaza.unidad)}
                </div>
                <div className="col-md-6">
                  <strong>Puesto ID:</strong> {cleanDecimals(plaza.puestoId)}
                </div>
                <div className="col-md-6">
                  <strong>Horas:</strong> {cleanDecimals(plaza.horas)}
                </div>
                <div className="col-md-6">
                  <strong>Desde:</strong> {plaza.desde ?? "—"}
                </div>
                <div className="col-md-6">
                  <strong>Hasta:</strong> {plaza.hasta ?? "—"}
                </div>
                <div className="col-md-6">
                  <strong>Clave Presupuestal:</strong>{" "}
                  {plaza.clavePresupuestal || "—"}
                </div>
                <div className="col-md-6">
                  <strong>Clave CCT:</strong> {plaza.claveCct || "—"}
                </div>
                <div className="col-md-6">
                  <strong>Código de Pago:</strong>{" "}
                  {cleanDecimals(plaza.codigoPago)}
                </div>
                <div className="col-md-6">
                  <strong>Con Plaza:</strong> {plaza.conPlaza || "—"}
                </div>
                <div className="col-md-6">
                  <strong>SubUnidad:</strong> {cleanDecimals(plaza.subUnidad)}
                </div>
                <div className="col-md-6">
                  <strong>Categoría del Puesto:</strong>{" "}
                  {plaza.categoriaPuesto || "—"}
                </div>
              </div>
            </div>
          ))}

          <div className="d-flex justify-content-center mb-4">
            <Button variant="secondary" onClick={() => setMostrarTabla(true)}>
              Volver a la tabla de plazas disponibles
            </Button>
          </div>
        </>
      ) : (
        mostrarTabla && (
          <TableContainer
            id="InventarioPlazas"
            title={tableTitle}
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
            actionsTh={withSelectButton}
          >
            {isLoading ? (
              <tr>
                <td colSpan={tableHeads.length + (withSelectButton ? 1 : 0)}>
                  <LinearProgress />
                </td>
              </tr>
            ) : (
              plazasData.map((data) => (
                <tr key={data.plaza_id}>
                  <td
                    onClick={() => {
                      handleShow(data);
                    }}
                    className="link"
                  >
                    {data.claveCct || "—"}
                  </td>
                  <td>{data.plaza || "—"}</td>
                  <td>{data.codigoPago || "—"}</td>
                  <td>{data.unidad || "—"}</td>
                  <td>{data.subUnidad || "—"}</td>
                  <td>{data.cvefed || "—"}</td>
                  <td>{data.puestoName || "—"}</td>
                  <td>{data.categoriaName || "—"}</td>
                  <td>{data.horas || "—"}</td>
                  <td className="d-flex gap-2">
                    <Button
                      className="btn btn-custom-primary"
                      onClick={() => handleOpenDividir(data)}
                    >
                      Dividir
                    </Button>
                    {withSelectButton && (
                      <Button
                        className="btn btn-secondary"
                        onClick={() => onClickSelectButton()}
                      >
                        Continuar
                      </Button>
                    )}
                  </td>
                </tr>
              ))
            )}
          </TableContainer>
        )
      )}
    </>
  );
}

function PlazaModal({ show, handleClose }) {
  const [loadingData, setLoadingData] = useState(null);
  const [plaza, setPlaza] = usePlaza();
  const [empleadosPlaza, setEmpleadosPlaza] = useState(null);

  useEffect(() => {
    setLoadingData(true);
    if (plaza) {
      axiosInstance
        .get(empleadosPlazaURL(plaza.plaza_id))
        .then((empleadosPlazaResp) => {
          setEmpleadosPlaza(empleadosPlazaResp.data.empleadoActual);
          console.log(empleadosPlazaResp.data.empleadoActual);
          setLoadingData(false);
        });
    }
  }, [plaza]);

  return (
    <Modal show={show} onHide={handleClose} size="lg">
      <Modal.Header closeButton>
        <Modal.Title>Información de Plaza</Modal.Title>
      </Modal.Header>
      {loadingData && <LinearProgress />}
      <Modal.Body
        className="d-flex flex-column gap-5 mx-5 my-3"
        style={{ maxHeight: "70vh", overflowY: "auto" }}
      >
        {!loadingData && (
          <>
            <DatosPlaza plaza={plaza} />
            <DatosEmpleados empleadosPlaza={empleadosPlaza} />
          </>
        )}
      </Modal.Body>
      <Modal.Footer>
        <Button onClick={handleClose}>Cerrar</Button>
      </Modal.Footer>
    </Modal>
  );
}

function EmpleadoCard({ emp_plz }) {
  const [theme] = loadHook("useTheme");
  const empleadoObject = [
    { label: "Nombre", key: "nombre" },
    { label: "Primer Apellido", key: "primerApellido" },
    { label: "Segundo Apellido", key: "segundoApellido" },

    { label: "Email", key: "email" },
    { label: "Teléfono", key: "telefono" },
    { label: "Área", key: "area" },

    { label: "Cédula", key: "cedula" },
    { label: "Desde", key: "desde" },
    { label: "Hasta", key: "hasta" },

    { label: "Nivel Máximo de Estudios", key: "nivelMaximoDeEstudiosId" },
    { label: "Año Egreso", key: "anioEgreso" },
    { label: "Escuela Egreso", key: "escuelaEgreso" },

    { label: "ID", key: "idNumeroEmpleado" },
    { label: "CURP", key: "curp" },
    { label: "RFC", key: "rfc" },

    { label: "Filiación", key: "filiacionId" },
    { label: "Folio Credencial", key: "folioCredencial" },
    { label: "NSS", key: "nss" },

    { label: "Acta Nacimiento", key: "actnac" },
    { label: "Género", key: "genero" },
    { label: "Estado Civil", key: "estadoCivil" },
  ];

  return (
    <Card className={`shadow shadow-sm p-3 bg-${theme}`}>
      <Card.Body>
        <Card.Title className="text-decoration-underline">{`${emp_plz.nombre} ${emp_plz.primerApellido} ${emp_plz.segundoApellido}`}</Card.Title>
        <Card.Subtitle className="mb-4 text-muted">{emp_plz.rfc}</Card.Subtitle>
        <div
          className="d-grid gap-3"
          style={{
            gridTemplateColumns: "repeat(3, 1fr)",
          }}
        >
          {/* {Object.entries(emp_plz).map((emp_plzArr) => { */}
          {empleadoObject.map((empleadoObj, idx) => {
            return (
              <div key={idx} className="d-flex flex-column">
                <b>{empleadoObj.label}</b>
                <span>{emp_plz[empleadoObj.key]}</span>
              </div>
            );
          })}
        </div>
      </Card.Body>
    </Card>
  );
}

function DatosPlaza({ plaza }) {
  const [theme] = loadHook("useTheme");
  const plazaObject = [
    { label: "ID", key: "plaza_id" },
    { label: "Plaza", key: "plaza" },
    { label: "Nombre del Puesto", key: "puestoName" },
    { label: "Categoría", key: "categoriaName" },
    { label: "Clave Centro de Trabajo", key: "claveCct" },
    { label: "Clave Federal", key: "cvefed" },
    { label: "Código de Pago", key: "cod" },
    { label: "Unidad", key: "unidad" },
    { label: "Sub-Unidad", key: "subUnidad" },
  ];

  return (
    <div>
      <b>Plaza:</b>
      <h2 className={`mb-3 text-${theme}`}>{plaza ? plaza.plaza : "Error"}</h2>
      <div className="d-flex flex-column gap-2">
        {plaza &&
          plazaObject.map((plazaObj) => {
            return (
              <div className="d-flex gap-2" key={plaza[plazaObj.key]}>
                <span>{plazaObj.label}:</span>
                <b>{plaza[plazaObj.key]}</b>
              </div>
            );
          })}
      </div>
    </div>
  );
}

function DatosEmpleados({ empleadosPlaza }) {
  return (
    <div>
      <h2 className="mb-4">Empleados</h2>
      {empleadosPlaza?.length > 0 ? (
        empleadosPlaza.map((emp_plz) => {
          return (
            <EmpleadoCard key={emp_plz.idNumeroEmpleado} emp_plz={emp_plz} />
          );
        })
      ) : (
        <p>No se encontraron empleados asignados a esta plaza.</p>
      )}
    </div>
  );
}
