import { useEffect, useState } from "react";
import "../PortalEmpleado/PortalEmpleado.css";
import { loadHook, SharedState } from "@utils/lattice-design";
import DatosPersonales from "./DatosPersonales";
import HistorialCurricular from "./HistorialCurricular";
import HistorialDeFaltas from "./IncidenciasEmpleado";
import TablaAdeudo from "./Adeudo";
import { useLocation, useNavigate } from "react-router-dom";
import { usePermission } from "@hooks/usePermission";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import Documentos from "./Documentos";
import pagosConceptosService from "@services/pagosConceptos.service";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { axiosInstance } from "@utils/axios.config";
import Swal from "sweetalert2";

const useActiveTab = SharedState("Datos Personales");
export const useEmpleado = SharedState(null);

const filiacionURL = `/recursos_humanos/filiacion/obtenerPorRFC`;

const empleadoPlazasURL = `/recursos_humanos/empleados`;

export default function InformacionDelEmpleado() {
  const { state } = useLocation();
  const navigate = useNavigate();
  const [usuario] = loadHook("useUsuario");
  const { can } = usePermission();
  usePermissionScreens(PANTALLAS.DATOS_PERSONALES);
  const rfc = state?.rfc ?? usuario.rfc;
  const [activeTab, setActiveTab] = useActiveTab();
  const [empleado, setEmpleado] = useEmpleado();
  const [loading, setLoading] = loadHook("useLoader");
  const [dataPlazas, setDataPlazas] = useState(null);
  const [adeudos, setAdeudos] = useState([]);

  useEffect(() => {
    // console.log("usuario at emplado", usuario);

    setLoading(true);
    window.scrollTo(0, 0);
    const dynamicURL = `${filiacionURL}/${
      rfc == "TEST2025" ? "FOLE840503B14" : rfc
    }`;
    const bodyAdeudos = {
      filtros: [
        { campo: "rfc", operador: "=", valor: rfc },
        { campo: "conceptos.status", operador: "=", valor: "PAGO_DEMASIA" },
      ],
    };
    // console.log(dynamicURL);
    console.log(`${empleadoPlazasURL}/${rfc}`);

    Promise.all([
      axiosInstance.get(dynamicURL),
      axiosInstance.get(`${empleadoPlazasURL}?rfc=${rfc}`),
      pagosConceptosService.buscarConceptos(bodyAdeudos, 0, 1000),
    ]).then(([empleadoResp, empleadoInfoResp, adeudosResp]) => {
        if (!empleadoResp.data || !empleadoInfoResp.data.content?.[0]) {
            throw new Error("No se encontró información para el RFC proporcionado.");
        }
      console.log("DATOS EMPLEADO INFO RESP");
      console.log(empleadoInfoResp);
      console.log(empleadoResp.data);
      console.log(empleadoInfoResp.data.content[0]?.numeroEmpleado);

      const idEmpleado = empleadoResp.data.idEmpleado;
      let numEmpleado = (
        empleadoInfoResp.data.content[0]?.numeroEmpleado == null
          ? "0"
          : empleadoInfoResp.data.content[0]?.numeroEmpleado + ""
      ).split(".")[0];
      const infoPlazasEmpleadoURL = `${empleadoPlazasURL}/${idEmpleado}/plazas`;
      // const infoPlazasEmpleadoURL = `${empleadoPlazasURL}/${idEmpleado}`;
      // console.log("idEmpleado", idEmpleado)
      setEmpleado({
        ...empleadoResp.data,
        numEmpleado,
        tipoEmpleado: state?.tipoEmpleado ?? "N/A",
        estudios: state?.estudios ?? "N/A",
      });
      // setEmpleado(empleadoResp.data);
      if (adeudosResp && adeudosResp.content) {
        const adeudosProcesados = adeudosResp.content.flatMap((pago) =>
          pago.conceptos.map((concepto) => ({
            ...concepto,
            cheque: pago.cheque || "N/A",
          }))
        );
        setAdeudos(adeudosProcesados);
      }

      axiosInstance.get(infoPlazasEmpleadoURL).then((plazasEmpleadoResp) => {
        setDataPlazas(plazasEmpleadoResp.data);
        setLoading(false);
      });
    })
    .catch((error) => {
        console.error("Error al obtener la información del empleado:", error);
        setLoading(false); 
        Swal.fire({
          icon: "error",
          title: "Empleado no encontrado",
          text: `No se encontró información para el RFC: ${rfc}. Por favor, verifica que sea correcto.`,
          confirmButtonColor: "#6e1b10", 
        }).then(() => {
          navigate(-1); 
        });
      });

    return setActiveTab("Datos Personales");
  }, [])

  return (
    <>
      {loading != true && (
        <div id="DatosPersonales" className="d-flex flex-column">
          {/* Informacion del empleado */}
          <EmpleadoCard />

          <div id="Options" className="d-flex" style={{ gap: "0.2rem" }}>
            <TabButton title={"Datos Personales"} />
            {can("Ver Adeudos") && (
              <TabButton title={"Adeudos"} notificationCount={adeudos.length} />
            )}
            {/* <TabButton title={"Historial Curricular"} /> */}
            <TabButton title={"Historial de Faltas"} />
            <TabButton title={"Documentos"} />
          </div>

          <div
            // Contenedor principal del contenido debajo de las pestañas
            // Establece clases de diseño: márgenes, padding y estilos de layout flex en columna
            className="mb-4 py-5 px-5 d-flex flex-column bg-white"
            // Aplica estilos inline personalizados
            style={{
              border: "1px solid black", // Borde negro del contenedor
              borderRadius: "0 1rem 1rem 1rem", // Bordes redondeados en las esquinas inferiores y derecha superior
              boxShadow: "-3px 4px 10px rgba(0,0,0,0.2)", // Sombra sutil para efecto de elevación
            }}
          >
            {/* Título opcional que muestra el nombre de la pestaña activa. Está comentado. */}
            {/* <h1 className="mb-5 text-center">{activeTab}</h1> */}

            {/* Si la pestaña activa es "Datos Personales", muestra el componente correspondiente */}
            {activeTab == "Datos Personales" && (
              <DatosPersonales
                empleado={empleado} // Pasa la información del empleado como prop
                dataPlazas={dataPlazas} // Pasa las plazas asociadas como prop
              />
            )}

            {activeTab == "Adeudos" && <TablaAdeudo data={adeudos} />}

            {/* Si la pestaña activa es "Historial Curricular", muestra su componente */}
            {activeTab == "Historial Curricular" && <HistorialCurricular />}

            {/* Si la pestaña activa es "Historial de Faltas", muestra ese componente */}
            {activeTab == "Historial de Faltas" && <HistorialDeFaltas />}

            {/* Si la pestaña activa es "Documentos", renderiza su componente, pasando el empleado */}
            {activeTab == "Documentos" && <Documentos empleado={empleado} />}
          </div>
        </div>
      )}
    </>
  );
}

// Definición del componente TabButton que recibe una prop 'title'
function TabButton({ title, notificationCount = 0 }) {
  // Obtiene el estado compartido 'activeTab' y la función para actualizarlo 'setActiveTab'
  const [activeTab, setActiveTab] = useActiveTab();

  // Retorna un elemento visual (div) que representa una pestaña
  return (
    <div
      // Al hacer clic en la pestaña, actualiza el estado activo con el título recibido
      onClick={() => {
        setActiveTab(title);
      }}
      // Aplica clases condicionalmente: si esta pestaña es la activa, agrega la clase 'active'
      className={`TabButton ${activeTab == title ? "active" : ""}`}
      // Estilos en línea para redondear la parte superior de la pestaña
      style={{
        borderRadius: "0.5rem 0.5rem 0 0", // Bordes redondeados solo arriba
      }}
    >
      {/* Muestra el título de la pestaña dentro de un párrafo con texto blanco */}
      <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
        <p className="text-white m-0">{title}</p>

        {notificationCount > 0 && (
          <span
            style={{
              color: "#FFFFFF",
              fontSize: "1.8rem",
              lineHeight: 1,
            }}
          >
            •
          </span>
        )}
      </div>
    </div>
  );
}

function EmpleadoCard() {
  const [empleado] = useEmpleado();

  return (
    <div className="main d-flex gap-4 my-4 justify-content-end">
      <div className="d-flex flex-column gap-1">
        {empleado && (
          <>
            <h3 className="m-0">{`${empleado.filiacion.nombre} ${empleado.filiacion.primerApellido} ${empleado.filiacion.segundoApellido}`}</h3>
            <p>{empleado.filiacion.email}</p>
            <p>{empleado.filiacion.rfc}</p>
            <p>{empleado.filiacion.cedula}</p>
            {/* <p>!_puesto</p>
                        <p>!_escuela</p> */}
          </>
        )}
      </div>
      <img
        src="/avatar.jpg"
        style={{
          width: "8rem",
          height: "8rem",
          borderRadius: "1rem",
          boxShadow: "3px 5px 10px rgba(0,0,0,0.3)",
        }}
      />
    </div>
  );
}
