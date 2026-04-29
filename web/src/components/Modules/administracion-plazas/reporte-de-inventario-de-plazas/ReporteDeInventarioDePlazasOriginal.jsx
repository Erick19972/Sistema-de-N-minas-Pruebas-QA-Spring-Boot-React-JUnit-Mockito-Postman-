import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import PlazaService from "@services/plaza.service";
import TableContainer from "@common/TableContainer";
import {
  loadHook,
  loadHook as loadState,
  SharedState,
} from "@utils/lattice-design";
import { Button, Card, Modal } from "react-bootstrap";
import { LinearProgress } from "@mui/material";
import BuscadorPlazas from "./BuscadorPlaza";
import { axiosInstance } from "@utils/axios.config";

const usePlaza = SharedState(null);

const empleadosPlazaURL = (idPlaza) =>
  `/recursos_humanos/api/plazas/${idPlaza}/empleados`;

const plazasURL = `/recursos_humanos/api/plazas`;

export default function ReporteDeInventarioDePlazas({
  tableTitle = "Inventario de Plazas",
  withSelectButton = false,
  onClickSelectButton,
}) {
  const [vacData, setVacData] = useState([]);
  const navigate = useNavigate();
  const [page, setPage] = useState(0);
  const [rowsPerPage, setRowsPerPage] = useState(10);
  const [total, setTotal] = useState();
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [searchCriteria, setSearchCriteria] = useState({
    centroTrabajo: "",
    claveFederal: "",
    puesto: "",
    categoria: "",
    estatus: "",
  });
  const [tempSearchCriteria, setTempSearchCriteria] = useState(searchCriteria);

  const tableHeads = [
    "Plaza",
    "Centro de Trabajo",
    "Clave Federal",
    "Puesto",
    "Categoría",
    "Tipo Plaza",
    "Estado",
    "Acciones",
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

  const fetchData = async () => {
    setIsLoading(true);
    const plazas = await PlazaService.getVacantesPlazas(page, rowsPerPage);
    setVacData(plazas.content);
    setTotal(plazas.totalElements);
    setIsLoading(false);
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
    const fetchPlazas = async () => {
      setIsLoading(true);

      // Mapeo de claves para la URL
      const keyMap = {
        centroTrabajo: "centro-trabajo",
        claveFederal: "clave-fed",
        puesto: "puesto",
        categoria: "categoria", // Asegúrate de que el backend acepte 'categoria'
        estatus: "estatusId",
      };

      // Construye los parámetros de la URL dinámicamente
      let queryParams = `page=${page}&size=${rowsPerPage}`;
      for (const key in searchCriteria) {
        const value = searchCriteria[key];
        if (value) {
          // Agrega el parámetro solo si tiene un valor
          const urlKey = keyMap[key];
          queryParams += `&${urlKey}=${value}`;
        }
      }

      const dynamicURL = `${plazasURL}?${queryParams}`;

      try {
        const plazasResp = await axiosInstance.get(dynamicURL);
        setVacData(plazasResp.data.content || []);
        setTotal(plazasResp.data.totalElements || 0);
      } catch (error) {
        console.error("Error al obtener las plazas:", error);
        setVacData([]); // En caso de error, limpia los datos
        setTotal(0);
      } finally {
        setIsLoading(false);
      }
    };

    fetchPlazas();
  }, [page, rowsPerPage, searchCriteria]);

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
      fechaInicio: new Date().toISOString().split("T")[0], // hoy
      fechaFin: null, // si no necesitas fecha de fin
    };

    // 📤 Mostrar en consola el contenido que se está enviando
    console.log("📤 Payload enviado:", payload);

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
    const rawData = localStorage.getItem("personaData");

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

  const handleSearchSubmit = () => {
    setPage(0);
    setSearchCriteria(tempSearchCriteria);
  };

  const handleEditarPlaza = (plazaData) => {
    console.log("Editando plaza:", plazaData);
    navigate(`editar-plaza/${plazaData.plaza_id}`, { state: { plazaData } });
  };

  const handleHistoricos = (plaza) => {
    navigate("historicos", { state: { plazaId: plaza.plaza_id } });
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
          <>
            <BuscadorPlazas
              searchCriteria={tempSearchCriteria}
              onSearchChange={setTempSearchCriteria}
              onSearchSubmit={handleSearchSubmit}
              statusOptions={statusArr}
            />
            <TableContainer
              id="InventarioPlazas"
              title={tableTitle}
              tableHeads={tableHeads}
              // customFiltro={
              //   <div className="d-flex justify-content-between align-items-center w-100 mb-3">
              //     <Button
              //       variant="primary"
              //       onClick={() => navigate("nueva-plaza")}
              //     >
              //       Crear Plaza
              //     </Button>
              //   </div>
              // }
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
              {vacData.map((data) => (
                <tr key={data.plaza}>
                  <td>{data.plaza}</td>
                  <td
                    // onClick={() => {
                    //   handleShow(data);
                    // }}
                    // className="link"
                  >
                    {data.claveCct}
                  </td>
                  <td>{data.cvefed}</td>
                  <td>{data.puestoName}</td>
                  <td>{data.categoriaName}</td>
                  <td>
                    {data.nombreTipoPlaza == "Paae"
                      ? data.nombreTipoPlaza.toUpperCase()
                      : data.nombreTipoPlaza}
                  </td>
                  <td>{data.estatus}</td>
                  <td className="text-center d-flex gap-2">
                    <Button onClick={() => handleHistoricos(data)}>
                      Detalle
                    </Button>
                    <Button
                      className="btn"
                      onClick={() => handleEditarPlaza(data)}
                    >
                      Editar
                    </Button>
                  </td>
                  {withSelectButton ? (
                    <Button
                      className="py-2"
                      onClick={async () => {
                        const centro = await consultarCentroTrabajo(
                          data.claveCct
                        );
                        if (centro?.id) {
                          await handleAsignarEmpleadoPlaza(data, centro.id);
                          await handleVerPlazasActuales();
                        } else {
                          alert(
                            "No se pudo obtener el ID del centro de trabajo."
                          );
                        }
                      }}
                      //onClick={() => onClickSelectButton()}
                    >
                      Continuar
                    </Button>
                  ) : (
                    ""
                  )}
                </tr>
              ))}
            </TableContainer>
          </>
        )
      )}
    </>
  );
}

function PlazaModal({ show, handleClose }) {
  const [loadingData, setLoadingData] = useState(null);
  const [plaza, setPlaza] = usePlaza();
  const [empleadosPlaza, setEmpleadosPlaza] = useState(null);
  const [horas, setHoras] = useState(null);

  useEffect(() => {
    setLoadingData(true);
    if (plaza) {
      console.log(plaza);

      axiosInstance
        .get(empleadosPlazaURL(plaza.plaza_id))
        .then((empleadosPlazaResp) => {
          const remove = ["filiacionId", "idNumeroEmpleado"];
          console.log(empleadosPlazaResp.data);

          setEmpleadosPlaza(empleadosPlazaResp.data.empleadoActual);
          setHoras(empleadosPlazaResp.data.plaza.hrs);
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
            <DatosPlaza plaza={{ ...plaza, horas }} />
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
    { label: "Numero Empleado", key: "numeroEmpleado" },
    { label: "Nombre", key: "nombre" },
    { label: "Primer Apellido", key: "primerApellido" },
    { label: "Segundo Apellido", key: "segundoApellido" },

    { label: "CURP", key: "curp" },
    { label: "RFC", key: "rfc" },

    { label: "Email", key: "email" },
    { label: "Teléfono", key: "telefono" },
    { label: "Área", key: "area" },

    { label: "Cédula", key: "cedula" },
    { label: "Desde", key: "desde" },
    { label: "Hasta", key: "hasta" },

    // { label: "Nivel Máximo de Estudios", key: "nivelMaximoDeEstudiosId" },
    { label: "Año Egreso", key: "anioEgreso" },
    { label: "Escuela Egreso", key: "escuelaEgreso" },

    // { label: "ID", key: "idNumeroEmpleado" },

    // { label: "Filiación", key: "filiacionId" },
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
            let data =
              empleadoObj.key == "numeroEmpleado"
                ? Number(emp_plz[empleadoObj.key])
                : emp_plz[empleadoObj.key];
            data = data == 0 ? "" : data;
            return (
              <div key={idx} className="d-flex flex-column">
                <b>{empleadoObj.label}</b>
                <span>{data}</span>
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
    // { label: "ID", key: "plaza_id" },
    { label: "Plaza", key: "plaza" },
    { label: "Clave Centro de Trabajo", key: "claveCct" },
    { label: "Código de Pago", key: "codigoPago", sinDecimal: true },
    { label: "Unidad", key: "unidad", sinDecimal: true },
    { label: "Sub-Unidad", key: "subUnidad", sinDecimal: true },
    { label: "Clave Federal", key: "cvefed" },
    { label: "Nombre del Puesto", key: "puestoName" },
    { label: "Categoría", key: "categoriaName" },
    { label: "Horas", key: "horas" },
  ];

  const cleanDecimals = (value) => {
    if (value == null) return "—";
    const str = value.toString();
    return str.endsWith(".0") ? str.replace(".0", "") : str;
  };

  return (
    <div>
      {/* <b>Plaza:</b> */}
      {/* <h2 className={`mb-3 text-${theme}`}>{plaza ? plaza.plaza : "Error"}</h2> */}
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
