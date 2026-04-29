import { useEffect, useState } from "react";
import PlazaService from "@services/plaza.service";
import TableContainer from "@common/TableContainer";
import {
  loadHook,
  loadHook as loadState,
  SharedState,
} from "@utils/lattice-design";
import { Button, Card, Modal } from "react-bootstrap";
import { LinearProgress } from "@mui/material";
import Swal from "sweetalert2";
import TramiteService from "@services/tramite.service";
import { axiosInstance } from "@utils/axios.config";

const usePlaza = SharedState(null);

const empleadosPlazaURL = (idPlaza) =>
  `/recursos_humanos/api/plazas/${idPlaza}/empleados`;

export default function ReporteDeInventarioDePlazas({
  tableTitle = "Inventario de Plazas",
  withSelectButton = false,
  onClickSelectButton,
  onPlazaAsignada,
}) {
  const [vacData, setVacData] = useState([]);
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState();
  const [isLoading, setIsLoading] = loadState("useLoader");
  // const tableHeads = [
  //   "Clave Presupuestal",
  //   "Clave Federal",
  //   "Código de Pago",
  //   "Horas",
  //   "Motivo",
  //   "Nivel de Sueldo",
  //   "Unidad",
  //   "Subunidad",
  //   "Estatus",

  // ];

  const tableHeads = [
    "Plaza",
    "Centro de Trabajo",
    "Clave Federal",
    "Puesto",
    "Categoría",
    "Tipo Plaza",
    "Estado",
  ];

  const opcionesFiltro = [
    { title: "Estado", value: "estatusId" },
    { title: "Puesto", value: "puesto" },
    { title: "Clave Federal", value: "clave-fed" },
    { title: "C.T.", value: "centro-trabajo" },
  ];

  const statusArr = [
    { title: "Vacante", value: 4 },
    { title: "Autorizada", value: 1 },
    { title: "Ocupada", value: 2 },
    { title: "Cancelada", value: 3 },
  ];

  const [plaza, setPlaza] = usePlaza();
  const [show, setShow] = useState(false);
  const handleClose = () => setShow(false);
  const handleShow = (newPlaza) => {
    setPlaza(newPlaza);
    setShow(true);
  };
  const [plazasActuales, setPlazasActuales] = useState(null);
  const [mostrarTabla, setMostrarTabla] = useState(true);

  //const [estatusId, setEstatusId] = useState(4); // Valor por defecto

  //const fetchData = async () => {
  //setIsLoading(true);
  //const plazas = await PlazaService.getVacantesPlazas(page, rowsPerPage);
  //setVacData(plazas.content);
  //setTotal(plazas.totalElements);
  //setIsLoading(false);
  //};

  //const fetchData = async () => {
  //setIsLoading(true);
  //try {
  //   const plazas = await PlazaService.getPlazasPorEstatus(page, estatusId); // ← ambos son dinámicos
  //   setVacData(plazas.content);
  //   setTotal(plazas.totalElements);
  //   } catch (error) {
  //    console.error("❌ Error al cargar plazas por estatus:", error);
  //    alert("Error al cargar plazas.");
  //   }
  //   setIsLoading(false);
  // };

  const fetchData = async () => {
    setIsLoading(true);
    try {
      const plazas = await PlazaService.getPlazaVacante(page, rowsPerPage);
      // const plazas = await PlazaService.getPlazasCapitalHumanoVacante(page, rowsPerPage);
      // 🔍 Mostrar en consola toda la respuesta obtenida del backend
      console.log("📦 Respuesta completa de getPlazasCapitalHumano:", plazas);

      setVacData(plazas.content);
      setTotal(plazas.totalElements);
    } catch (error) {
      console.error("❌ Error al cargar plazas capital humano:", error);
      Swal.fire({
        icon: "error",
        title: "Error",
        text: "No se pudieron cargar las plazas.",
      });
    }

    setIsLoading(false);
  };

  const handleChangePage = (event, newPage) => {
    setPage(newPage);
  };

  const handleChangeRowsPerPage = (event) => {
    setRowsPerPage(event.target.value);
    setPage(0);
  };

  //useEffect(() => {
  // fetchData();
  // console.log("vacdata", vacData);
  //}, []);

  //useEffect(() => {
  //fetchData();
  //}, [page]);

  //useEffect(() => {
  //fetchData();
  //}, [page, estatusId]); // ← se ejecuta cuando cambie page o estatusId

  useEffect(() => {
    fetchData();
  }, [page, rowsPerPage]);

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
  // const handleAsignarEmpleadoPlaza = async (
  // plazaSeleccionada,
  //  centroTrabajoId
  // ) => {
  // Muestra en consola el ID de la plaza que se va a asignar
  //  console.log("➡️ Asignando plaza_id:", plazaSeleccionada.plaza_id);

  // Muestra en consola el ID del centro de trabajo obtenido desde el backend
  // console.log("🏢 CentroTrabajoId recibido:", centroTrabajoId);

  // Obtiene el objeto persona guardado en localStorage bajo la clave "personaData"
  // const rawData = localStorage.getItem("personaData");

  // Inicializa una variable para guardar el objeto parseado
  //  let personaData = null;

  // try {
  // Intenta convertir el string JSON del localStorage en un objeto JavaScript
  //  personaData = JSON.parse(rawData);
  // } catch (error) {
  // Si ocurre un error al parsear, se muestra en consola
  // console.error("❌ Error al parsear personaData:", error);

  // Se alerta al usuario que no se pudieron obtener los datos del empleado
  //   alert("No se pudieron obtener los datos del empleado.");

  // Se detiene la ejecución de la función
  //  return;
  // }

  // Extrae el ID del empleado desde el objeto ya parseado
  // const empleadoId = personaData?.idEmpleado;

  // Verifica si el ID del empleado es válido, si no, muestra una alerta
  //if (!empleadoId) {
  //  alert("No se encontró el ID del empleado.");
  //  return;
  //  }

  // Se construye el objeto "payload" con los datos requeridos para asignar la plaza
  //const payload = {
  // empleadoId: empleadoId, // ID del empleado obtenido de localStorage
  // plazaId: plazaSeleccionada.plaza_id, // ID de la plaza seleccionada desde la tabla
  // centroTrabajoId: centroTrabajoId, // ID del centro de trabajo obtenido vía API
  //  fechaInicio: new Date().toISOString().split("T")[0], // hoy
  //  fechaFin: null, // si no necesitas fecha de fin
  // };

  // 📤 Mostrar en consola el contenido que se está enviando
  // console.log("📤 Payload enviado:", payload);

  // try {
  // Llama al servicio para asignar la plaza usando el payload
  // const response = await PlazaService.asignarEmpleadoAPlaza(payload);

  // Muestra en consola la respuesta del backend si fue exitosa
  // console.log("✅ Asignación realizada:", response);

  // Notifica al usuario que la plaza fue asignada con éxito
  // alert("Asignación realizada con éxito.");
  // } catch (error) {
  // Si ocurre un error durante la asignación, se muestra en consola
  //  console.error("❌ Error en la asignación:", error);

  // Muestra una alerta al usuario indicando que la operación falló
  //  alert("Error al asignar plaza.");
  // }
  //};

  // Función que asigna una plaza a un empleado (Capital Humano - Nuevo Endpoint)
  const handleAsignarEmpleadoPlaza = async (plazaSeleccionada) => {
    console.log(
      "➡️ Asignando capitalHumanoPlazaId:",
      plazaSeleccionada.plaza_id
    );
    const confirmacion = await Swal.fire({
      title: "¿Confirmar Asignación?",
      html: `¿Estás seguro de que deseas asignar la plaza con CCT <b>${plazaSeleccionada.claveCct}</b>?`,
      icon: "question",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, asignar",
      cancelButtonText: "Cancelar",
    });

    if (!confirmacion.isConfirmed) {
      return;
    }
    if (!plazaSeleccionada || !plazaSeleccionada.plaza_id) {
      console.error(
        "❌ El objeto de la plaza seleccionada no contiene 'plaza_id'.",
        plazaSeleccionada
      );
      Swal.fire({
        icon: "error",
        title: "Error de Datos",
        text: "No se pudo obtener el identificador único de la plaza. La asignación ha sido cancelada.",
      });
      return;
    }
    const rawData = localStorage.getItem("personaData");
    let personaData = null;
    try {
      personaData = JSON.parse(rawData);
      console.log("Data PERDON DATA STORAGE en JSON----->", personaData);
    } catch (error) {
      console.error("❌ Error al parsear personaData:", error);
      Swal.fire({
        icon: "error",
        title: "Datos Incompletos",
        text: "No se pudieron obtener los datos del empleado desde el almacenamiento local.",
      });
      return;
    }

    const empleadoId = personaData?.idEmpleado;
    if (!empleadoId) {
      Swal.fire({
        icon: "warning",
        title: "Falta ID",
        text: "No se encontró el ID del empleado.",
      });
      return;
    }
    const payload = {
      folio: personaData.folioTramite,
      idRegistroEmpleado: empleadoId,
      idTramiteEmpleado: personaData.tramiteId,
      rfc: personaData.filiacion.rfc,
      plazaNominasId: plazaSeleccionada.plaza_id,
      plazaCapitalHumanoId: null,
    };

    console.log("📤 Payload enviado al nuevo endpoint:", payload);
    try {
      const response = await TramiteService.asignarPlazaVacante(payload);
      console.log("✅ Asignación registrada:", response);
      Swal.fire({
        icon: "success",
        title: "¡Asignación Exitosa!",
        text: "La plaza ha sido asignada correctamente.",
      });
      if (onPlazaAsignada) {
        onPlazaAsignada(plazaSeleccionada);
      }
    } catch (error) {
      console.error("❌ Error al asignar plaza (Capital Humano):", error);
      Swal.fire({
        icon: "error",
        title: "Error en la Asignación",
        text: "No se pudo asignar la plaza.",
      });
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
      Swal.fire({
        icon: "error",
        title: "Error de Lectura",
        text: "No se pudieron leer los datos del empleado.",
      });
      return;
    }

    const idEmpleado = personaData?.idEmpleado;
    console.log("🆔 ID del Empleado obtenido:", idEmpleado);

    if (!idEmpleado) {
      Swal.fire({
        icon: "warning",
        title: "Falta ID",
        text: "No se encontró el idEmpleado en los datos locales.",
      });
      return;
    }

    const url = `/recursos_humanos/empleados/${idEmpleado}/plazas`;
    console.log("🌐 Llamando a:", url);

    try {
      const response = await axiosInstance.get(url);
      const data = response.data;

      console.log("✅ 📦 Datos obtenidos desde el endpoint:");
      // console.log(JSON.stringify(data, null, 2));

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
      Swal.fire({
        icon: "error",
        title: "Error de Consulta",
        text: "No se pudieron consultar las plazas actuales del empleado.",
      });
    }
  };

  //const consultarCentroTrabajo = async (claveCct) => {
  //try {
  //const centroTrabajo = await PlazaService.getCentroTrabajoPorClaveCCT(
  //claveCct
  //);
  //console.log("✅ Centro de Trabajo consultado:", centroTrabajo);
  //return centroTrabajo;
  //} catch (error) {
  //console.error("❌ Error al consultar centro de trabajo:", error);
  //alert("Error al obtener los datos del Centro de Trabajo.");
  //return null;
  //}
  //};

  const asignarEmpleadoACapitalHumanoPlaza = async (
    empleadoId,
    capitalHumanoPlazaId
  ) => {
    const payload = {
      empleadoId,
      capitalHumanoPlazaId,
      fechaInicio: new Date().toISOString(), // Fecha actual en formato ISO
      fechaFin: null, // Puedes cambiar esto si necesitas una fecha de fin
    };

    try {
      const response = await PlazaService.asignarEmpleadoACapitalHumanoPlaza(
        payload
      );
      console.log("✅ Movimiento registrado:", response);
      Swal.fire({
        icon: "success",
        title: "Asignación Exitosa",
        text: `Se ha generado el ID de movimiento: ${
          response?.id || "desconocido"
        }`,
      });
      return response;
    } catch (error) {
      console.error("❌ Error al asignar capital humano plaza:", error);
      Swal.fire({
        icon: "error",
        title: "Error al Guardar",
        text: "No se pudo guardar la asignación de capital humano.",
      });
      return null;
    }
  };

  const cleanDecimals = (value) => {
    if (value == null) return "—";
    const str = value.toString();
    return str.endsWith(".0") ? str.replace(".0", "") : str;
  };

  const onSearch = (key, val) => {
    console.log(key, val);
    const page = 0;
    const rowsPerPage = 0;
    // const dynamicURL = `${plazasURL}?page=${page}&size=${rowsPerPage}&${key}=${val}`
    //const dynamicURL = `${plazasURL}?page=${page}&${key}=${val}`;
    const dynamicURL = `/recursos_humanos/api/nomina/capital-humano/plazas?page=${page}&${key}=${val}`;

    // console.log(dynamicURL);
    // return
    setVacData([]);
    setIsLoading(true);

    axiosInstance.get(dynamicURL).then((plazasResp) => {
      console.log(dynamicURL);
      console.log(plazasResp);
      // return

      setVacData(plazasResp.data.content);
      setTotal(plazasResp.data.totalElements);
      setPage(0);
      setIsLoading(false);
    });
  };

  return (
    <>
      <PlazaModal show={show} handleClose={handleClose} />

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
                //
                <div className="col-md-6">
                  <strong>Con Plaza:</strong> {plaza.conPlaza || "—"}
                </div>
                <div className="col-md-6">
                  <strong>SubUnidad:</strong> {cleanDecimals(plaza.subUnidad)}
                </div>
                //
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
            statusArr={statusArr}
          >
            {vacData.map((data) => (
              <tr key={data.plaza}>
                <td>{data.plaza}</td>
                <td
                  onClick={() => {
                    handleShow(data);
                  }}
                  className="link"
                >
                  {data.claveCct}
                </td>
                <td>{data.cvefed}</td>
                <td>{data.puestoName}</td>
                <td>{data.categoriaName}</td>
                <td>
                  {data.nombreTipoPlaza === "Paae"
                    ? data.nombreTipoPlaza.toUpperCase()
                    : data.nombreTipoPlaza}
                </td>
                <td>{data.estatus}</td>

                {/* //  
                <td className="link" onClick={() => handleShow(data)}>
                  {data.clavePresupuestal || "—"}
                </td>
                <td>{data.cvefed || "—"}</td>
                <td>{data.cod || "—"}</td>
                <td>{data.horas || "—"}</td>
                <td>{cleanDecimals(data.motivo)}</td>
                <td>{data.nivel_Sueldo || "—"}</td>
                <td>{cleanDecimals(data.unidad)}</td>
                <td>{cleanDecimals(data.subUnidad)}</td>
                <td>{data.estatus || "—"}</td>
                // 
                */}
                {withSelectButton && (
                  <td>
                    <Button
                      className="py-2"
                      onClick={async () => {
                        console.log(
                          "🟡 Botón 'Continuar' presionado para plaza:",
                          data
                        );

                        // Ya no se necesita consultar centro de trabajo desde API
                        await handleAsignarEmpleadoPlaza(data);

                        // Actualiza la vista de plazas actuales después de asignar
                        await handleVerPlazasActuales();
                      }}
                    >
                      Asignar Plaza
                    </Button>
                  </td>
                )}
              </tr>
            ))}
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
    { label: "Código de Pago", key: "codigoPago", sinDecimal: true },
    { label: "Unidad", key: "unidad", sinDecimal: true },
    { label: "Sub-Unidad", key: "subUnidad", sinDecimal: true },
  ];

  const cleanDecimals = (value) => {
    if (value == null) return "—";
    const str = value.toString();
    return str.endsWith(".0") ? str.replace(".0", "") : str;
  };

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
                <b>
                  {plazaObj.sinDecimal
                    ? cleanDecimals(plaza[plazaObj.key])
                    : plaza[plazaObj.key]}
                </b>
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
