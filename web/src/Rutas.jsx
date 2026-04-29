import React, { Suspense, useEffect, useState } from "react";
import { Route, Routes, Navigate } from "react-router-dom";
import { useAuthContext } from "@asgardeo/auth-react";
import { SIAPSEZ } from "@utils/SIAPSEZ";
import { loadHook as loadState } from "@utils/lattice-design";
import AccessService from "@services/access.service";
import UserService from "./services/user.service";
import GeneracionFolios from "@modulesComponents/Administracion/GeneracionFolios";
import Guard from "./Guard";
import Layout from "./components/Layout";
import Loader from "./components/utilities/Loader/Loader";
import InicioCierrePeriodo from "@modulesComponents/Nomina/InicioCierrePeriodo/InicioCierrePeriodo";

import IncapacidadesInterinos from "@modulesComponents/administracion-plazas/incapacidades-interinos/IncapacidadesInterinos";
import DocumentosPorTramite from "@modulesComponents/administracion-sistema/documentosPorTramite/DocumentosPorTramite";
import AltaIncidencias from "@modulesComponents/ControlAsistencia/AltaIncidencias/AltaIncidencias";
import AltaDeTurnos from "@modulesComponents/ControlAsistencia/AltaDeTurnos";
import AltaDeInterinos from "@modulesComponents/administracion-plazas/alta-interinos/AltaDeInterinos";
import Reportes from "@modulesComponents/administracion-plazas/reportes/Reportes";
// import AltaIncidenciasDireccion from "@modulesComponents/ControlAsistencia/AltaIncidenciasDireccion";
import GeneraciónFolios from "@modulesComponents/Administracion/GeneracionFolios";
import GestionDatosPersonales from "@modulesComponents/GestionPlazas/GestionDatosPersonales";
import HistoricosPorPlaza from "@modulesComponents/administracion-plazas/reporte-de-inventario-de-plazas/HistoricosPorPlaza";
import NombresTabuladores from "@modulesComponents/administracion-nomina/tabuladores/VerTabuladores";
import Tabuladores from "@modulesComponents/administracion-nomina/tabuladores/Tabuladores";
import TabuladoresForm from "@modulesComponents/administracion-nomina/tabuladores/Form";
import AltaInasistenciasDireccion from "@modulesComponents/ControlAsistencia/AltaInasistenciasDireccion";
import JustificantesList from "@modulesComponents/ControlAsistencia/Justificantes/List";
import ReporteBurofilePagoBuro from "@modulesComponents/administracion-nomina/reportes/Pagoburo-burofile";
const GeneraciónFoliosF = React.lazy(() =>
  import("./components/Modules/Administracion/GeneracionFolios")
);

const Inicio = React.lazy(() => import("./components/Inicio"));
const Login = React.lazy(() => import("./components/Modules/Login/Login"));
const NotFound = React.lazy(() => import("./components/NotFound"));
const Perfil = React.lazy(() => import("@modulesComponents/Perfil/index"));
const UI_Showroom = React.lazy(() => import("@modulesComponents/ShowRoom/UI"));
const FupToggler = React.lazy(() => import("./components/FupToggler"));
const AltaDocumentos = React.lazy(() =>
  import("@modulesComponents/Administracion/Nomina/AltaDocumentos")
);
const LicenciasPermisosRegistro = React.lazy(() =>
  import("@modulesComponents/administracion-empleado/LicenciasPermisosRegistro")
);
const HistorialCurricular = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/HistorialCurricular")
);
const InformacionDelEmpleado = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/InformacionDelEmpleado")
);
const EmpleadosUI = React.lazy(() =>
  import("@modulesComponents/Catalogos/EmpleadosV2")
);
const FirmaElectronica = React.lazy(() =>
  import("@modulesComponents/FirmaElectronica/FirmaElectronica")
);
const GestionDePlazas = React.lazy(() =>
  import("@modulesComponents/Administracion/Plazas/ListaEmpleados")
);
const MenuItems = React.lazy(() => import("./components/common/MenuItems"));
const LogsSistema = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/LogsSistema/LogsSistema")
);
const ActualizacionSistema = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/ActualizacionSistema/ActualizacionSistema"
  )
);
const ListaRoles = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/roles/Lista")
);
const FormularioAsignarRoles = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/roles/Form")
);
const ListaAccesos = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/accesos/Lista")
);
const FormularioAccesos = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/accesos/Form")
);
const FormularioMenuItems = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/menuitems/Form")
);
const FormularioCrearUsuario = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/usuarios/Form")
);
const ListaUsuarios = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/usuarios/List")
);
const TemaUI = React.lazy(() =>
  import("@modulesComponents/Administracion/TemaUI")
);
const Firmantes = React.lazy(() =>
  import("@modulesComponents/Administracion/Firmantes")
);
const CarteleraInstitucional = React.lazy(() =>
  import("@modulesComponents/Administracion/CarteleraInstitucional")
);
const PermissionsList = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/permisos/List")
);
const FormularioPermisos = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/permisos/Form")
);
const FormularioAsignarPermisos = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/permisos/Sync")
);
const ListaParametros = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/parametrosSistema/List")
);
const ListaTiposUsoImagenes = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/tipoUsoImagenes/List")
);
const FormularioTipoUsoImagenes = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/tipoUsoImagenes/Form")
);
const ListaRecibosNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/Recibos/List")
);
const FormularioRecibosNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/Recibos/Form")
);
const BuscarTramite = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/BuscarTramite")
);
const NuevoTramite = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/NuevoTramite")
);
const NuevaVacante = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/NuevaVacante")
);
const Wizard = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/Wizard")
);
const WizardTramites = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/WizardTramites")
);
const BuscarVacante = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/BuscarVacante")
);
const BajaVacante = React.lazy(() =>
  import("@modulesComponents/Administracion/Tramites/BajaVacante")
);
const ReporteDeInventarioDePlazasOriginal = React.lazy(() =>
  import(
    "./components/Modules/administracion-plazas/reporte-de-inventario-de-plazas/ReporteDeInventarioDePlazasOriginal"
  )
);
const ReporteDeInventarioDePlazasDividirPLazas = React.lazy(() =>
  import(
    "./components/Modules/administracion-plazas/reporte-de-inventario-de-plazas/ReporteDeInventarioDePlazasDividirPLazas"
  )
);
const FormularioAltaPlaza = React.lazy(() =>
  import(
    "./components/Modules/administracion-plazas/reporte-de-inventario-de-plazas/Form"
  )
);
const ControlDePlazasPresupuestales_BMORE = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/control-de-plazas-presupuestales/ControlDePlazasPresupuestales_BMORE"
  )
);
const VacanteLayout = React.lazy(() =>
  import("@modulesComponents/Administracion/Vacante/VacanteLayout")
);
const Historial = React.lazy(() =>
  import(
    "@modulesComponents/Administracion/Personal/HistorialMovimientos/historial"
  )
);
const OrganigramaReportes = React.lazy(() =>
  import(
    "@modulesComponents/Administracion/Personal/OrganigramaReportes/OrganigramaReportes"
  )
);
const PortalEmpleado = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado")
);
const Formatos = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/Formatos")
);
const LicenciasPermisos = React.lazy(() =>
  import("@modulesComponents/administracion-empleado/LicenciasPermisos")
);
const HistorialLaboral = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/HistorialLaboral")
);
const NominaEmpleados = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/NominaEmpleados")
);
const IncidenciasEmpleado = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/IncidenciasEmpleado")
);
const TarjetaChecadora = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/TarjetaChecadora")
);
const CalculoNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/Calculo")
);
const PreNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/PreNomina")
);
const Registros = React.lazy(() =>
  import("@modulesComponents/Nomina/Registros")
);
const TiposPercepcion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/tipos-percepcion/TiposPercepcion"
  )
);
const TiposDeduccion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/tipos-deduccion/TiposDeduccion"
  )
);
const ClaveInternaPercepcion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/clave-interna-percepcion/ClaveInternaPercepcion"
  )
);
const ClaveInternaDeduccion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/clave-interna-deduccion/ClaveInternaDeduccion"
  )
);
const ListaConceptos = React.lazy(() =>
  import("@modulesComponents/Nomina/Conceptos/List")
);
const FormularioConceptos = React.lazy(() =>
  import("@modulesComponents/Nomina/Conceptos/Form")
);
const ListaConceptosPorOficios = React.lazy(() =>
  import("@modulesComponents/Nomina/ConceptosPorOficios/List")
);
const AltaDeIncidencias = React.lazy(() =>
  import("@modulesComponents/Nomina/ConceptosPorOficios/AltaDeIncidencia")
);
const FormularioConceptosPorOficios = React.lazy(() =>
  import("@modulesComponents/Nomina/ConceptosPorOficios/Form")
);
const ConceptoPercepciones = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/concepto-percepcion/ConceptoPercepcion"
  )
);
const ConceptoDeducciones = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/concepto-deduccion/ConceptoDeduccion"
  )
);

const VerTabulaciones = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/percepciones-deducciones/VerTabuladores"
  )
);

const PercepcionesDeduccionesCopia = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/percepciones-deducciones/PercepcionesDeduccionesCopia"
  )
);

const PercepcionesDeducciones = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/percepciones-deducciones/PercepcionesDeducciones"
  )
);

const FormularioTabulacion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/percepciones-deducciones/FormularioTabulacion"
  )
);

const Pagos = React.lazy(() =>
  import("@modulesComponents/PortalEmpleado/Pagos")
);
const FormularioConstanciaNoAdeudo = React.lazy(() =>
  import("@modulesComponents/Pagos/ConstanciaNoAdeudos/Form")
);
const ConceptosEstatalesPage = React.lazy(() =>
  import("./components/Modules/PortalEmpleado/ConceptosEstatalesPage")
);
const BuscarCheques = React.lazy(() =>
  import("@modulesComponents/Pagos/Cheques/BuscarCheques")
);
const AsignarCheques = React.lazy(() =>
  import("@modulesComponents/Pagos/Cheques/AsigarCheques/List")
);
const AsignarCheque = React.lazy(() =>
  import("@modulesComponents/Pagos/Cheques/AsigarCheques/AsignarCheque")
);
const ReposicionDeCheques = React.lazy(() =>
  import("@modulesComponents/Pagos/ReposicionDeCheques")
);
const Reintegros = React.lazy(() =>
  import("@modulesComponents/Pagos/Reintegros")
);
const ListaTiposNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/TiposNomina/List")
);
const FormularioTipoNomina = React.lazy(() =>
  import("@modulesComponents/Nomina/TiposNomina/Form")
);
const ListaParametrosNomina = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/configuracion-nomina/parametros-de-nomina/List"
  )
);
const FormularioParametroNomina = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/configuracion-nomina/parametros-de-nomina/Form"
  )
);
const ListaIsr = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/configuracion-nomina/isr/List"
  )
);
const VisualizaFiliacion = React.lazy(() =>
  import("@utilitiesComponents/pdf-templates/HojaDeFiliacion")
);
const FormatoUnicoPersonal = React.lazy(() =>
  import("@utilitiesComponents/pdf-templates/FormatoUnicoPersonal")
);
const OrdenDePresentacion14 = React.lazy(() =>
  import(
    "@utilitiesComponents/pdf-templates/OrdenDePresentacion/OrdenDePresentacion14"
  )
);
const Catalogos = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/catalogos")
);
const CapitalHumano = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/catalogos/capital-humano/CapitalHumano"
  )
);
const EstructuraOrganizacional = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/catalogos/EstructuraOrganizacional"
  )
);

const GenerarReportePrenomina = React.lazy(() =>
  import(
    "@modulesComponents/administracion-nomina/reportes/Prenomina"
  ))
const RelacionAlumnoMaestro = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/catalogos/RelacionAlumnoMaestro"
  )
);
const AprobacionDePlazas = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/aprobacion-de-plazas/AprobacionDePlazas"
  )
);
const CentrosDeTrabajo = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/centros-de-trabajo/CentrosDeTrabajoV2"
  )
);
const CapitalHumanoComponent = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/catalogos/CapitalHumano")
);
const CentrosTrabajo = React.lazy(() =>
  import("@modulesComponents/administracion-plazas/centros-de-trabajo")
);
const TiposCentrosDeTrabajo = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/centros-de-trabajo/TiposCentrosDeTrabajo"
  )
);
const Dashboard = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/Dashboard")
);
const Organigrama = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/organigrama/Organigrama")
);
const ControlAsistencia = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/controlAsistencia/controlAsistencia"
  )
);
const PlazasDashboard = React.lazy(() =>
  import("@modulesComponents/administracion-plazas/PlazasDashboard")
);
const ConfiguracionDeSuplencias = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/configuracion-de-suplencias/ConfiguracionDeSuplencias"
  )
);
const RevisionFUP = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/revision-de-fups/RevisionDeFUPs"
  )
);
const GeneraFUP = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/formato-unico-de-personal-estatal/FUP"
  )
);
const PermisosMovimientos = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/permisos-y-movimientos/PermisosMovimientos"
  )
);
const Empleados = React.lazy(() =>
  import("@modulesComponents/administracion-sistema/catalogos/Empleados")
);
const RelojChecador = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/RelojChecador")
);
const ConfiguracionTurnos = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/ConfiguracionTurnos")
);
const ConfiguracionAsistencias = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/ConfiguracionAsistencias")
);
const CalendarioEscolar = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/CalendarioEscolar")
);
const SincronizarMovimientos = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/SincronizarMovimientos")
);
const LogsSincronizacion = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/LogsSincronizacion")
);
const HistorialDeIncidencias = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/HistorialDeIncidencias")
);
const ListaJustificantes = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/Justificantes/List")
);
const FormularioJustificantes = React.lazy(() =>
  import("@modulesComponents/ControlAsistencia/Justificantes/Form")
);
const GestionDeUsuarios = React.lazy(() =>
  import(
    "@modulesComponents/administracion-sistema/gestionDeUsuarios/GestionDeUsuarios"
  )
);
const FormOrdenPresentacion = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/formulario-orden-presentacion/FormOrdenPresentacion"
  )
);
const BajasPersonal = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/bajas-personal/BajasPersonal"
  )
);
const FormatoUnicoDePersonalEstatal = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/formato-unico-de-personal-estatal/FormatoUnicoDePersonalEstatal"
  )
);
const Filiacion = React.lazy(() =>
  import("./components/Modules/administracion-plazas/filiacion/Filiacion")
);
const ReporteDeInventarioDePlazas = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/reporte-de-inventario-de-plazas/ReporteDeInventarioDePlazas"
  )
);
const ProyeccionDeEscenariosDeNomina = React.lazy(() =>
  import(
    "@modulesComponents/administracion-plazas/proyeccion-de-escenarios-de-nomina/ProyeccionDeEscenariosDeNomina"
  )
);
const PlazasCatalogos = React.lazy(() =>
  import("./components/Modules/administracion-plazas/PlazasCatalogos")
);

export default function Rutas() {
  const { state, getIDToken, getAccessToken } = useAuthContext();
  const [usuarioSIAPSEZ, setUsuarioSIAPSEZ] = loadState("useUsuario");
  const [rutasPermitidas, setRutasPermitidas] = useState([""]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (state.isAuthenticated == true) {
      getIDToken().then((token) => {
        try {
          UserService.authLogin({
            rfc: state.username,
            contrasena: state.username,
          }).then((response) => {
            SIAPSEZ.auth.login({ ...response.data, foto: "owl1.jpg" });
            setUsuarioSIAPSEZ({ ...response.data, foto: "owl1.jpg" });
          });
        } catch (error) {
          console.log("ERROR on asgardeo login...", error);
          console.log("Loging with default user TEST2025...");
          UserService.authLogin({
            rfc: "TEST2025",
            contrasena: "dev2025",
          }).then((response) => {
            SIAPSEZ.auth.login({ ...response.data, foto: "owl1.jpg" });
            setUsuarioSIAPSEZ({ ...response.data, foto: "owl1.jpg" });
          });
        }
      });
    } else {
      setUsuarioSIAPSEZ(SIAPSEZ.auth.getUsuario());
    }
  }, [state]);

  useEffect(() => {
    const fetchRutes = async () => {
      if (usuarioSIAPSEZ?.rolSistema.id) {
        const rutes = await AccessService.getAccessesFromRol(
          usuarioSIAPSEZ.rolSistema.id
        );
        setRutasPermitidas(generarRutasPermitidas(rutes));
      } else {
        setRutasPermitidas([""]);
      }
    };
    fetchRutes();
    setLoading(false);
  }, [usuarioSIAPSEZ]);

  const generarRutasPermitidas = (menuItems) => {
    const rutas = [];
    const recorrerItems = (items, pathAcumulado = "") => {
      for (const item of items) {
        if (!item.habilitado || !item.link) continue;
        const rutaCompleta = pathAcumulado
          ? `${pathAcumulado}/${item.link}`
          : item.link;
        rutas.push(rutaCompleta);
        if (item.subItems && item.subItems.length > 0) {
          recorrerItems(item.subItems, rutaCompleta);
        }
      }
    };
    recorrerItems(menuItems);
    return ["", "perfil", "documentos", ...rutas];
  };

  return (
    <Guard
      rutasPermitidas={rutasPermitidas}
      dev={[
        "firma-electronica",
        "catalogo-empleados",
        "gestion-plazas/tramites/alta/wizard",
        "gestion-plazas/tramites/baja",
        "gestion-plazas/tramites/wizard",
        "LicenciasPermisosRegistro",
        "HistorialCurricular",
        "ui",
        "alta-documentos",
        "gestion-plazas/tramites/nuevo-tramite",
        "gestion-plazas/reporte-inventario-plazas-copia",
        "/gestion-plazas/reporte-inventario-plazas/historicos",
        "administracion-de-sistema/logs-sistema",
        "administracion-de-sistema/actualizacion-sistema",
        "nomina/calculo/aplicacion",
        "nomina/nomina-ext-prueba",
        "nomina/configuracion-de-nomina/tabuladores/",
        "nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador",
        "nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/tabla",
        "nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/crear-tabulador",
        "nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/editar-tabulador",
        "pagos/reporte-conceptos-estatales",
        "nomina/tabulador-detalle-conceptos",
        "nomina/tabuladores/formulariotabulacion", // 👉 para crear (sin id)
        "nomina/tabuladores/formulariotabulacion/:id",
        "nomina/pre-nomina",

        "administracion-de-sistema/generacion-de-foliosF",
      ]}
    >
      <Routes future={{ v7_relativeSplatPath: true }}>
        {usuarioSIAPSEZ != null && state.isAuthenticated && !loading ? (
          <>
            <Route path="/" element={<Layout />}>
              <Route index element={<Inicio />} />
              <Route path="/perfil" element={<Perfil />} />
              <Route path="/ui" element={<UI_Showroom />} />
              <Route path="/fup" element={<FupToggler />} />
              <Route path="/alta-documentos" element={<AltaDocumentos />} />
              <Route
                path="/LicenciasPermisosRegistro"
                element={<LicenciasPermisosRegistro />}
              />
              <Route
                path="/HistorialCurricular"
                element={<HistorialCurricular />}
              />
              <Route
                path="/datos-personales-ui"
                element={<InformacionDelEmpleado />}
              />
              <Route path="/catalogo-empleados" element={<EmpleadosUI />} />
              <Route
                path="/firma-electronica-ui"
                element={<FirmaElectronica />}
              />
              <Route path="/gestion-plazas-ui" element={<GestionDePlazas />} />
              <Route
                path="/administracion-de-sistema"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/roles"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/logs-sistema"
                element={<LogsSistema />}
              />
              <Route
                path="/administracion-de-sistema/actualizacion-sistema"
                element={<ActualizacionSistema />}
              />
              <Route
                path="/administracion-de-sistema/roles/lista"
                element={<ListaRoles />}
              />
              <Route
                path="/administracion-de-sistema/roles/asignar"
                element={<FormularioAsignarRoles />}
              />
              <Route
                path="/administracion-de-sistema/accesos"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/accesos/lista"
                element={<ListaAccesos />}
              />
              <Route
                path="/administracion-de-sistema/accesos/nuevo-menuitem"
                element={<FormularioMenuItems />}
              />
              <Route
                path="/administracion-de-sistema/accesos/editar-menuitem/:id"
                element={<FormularioMenuItems />}
              />
              <Route
                path="/administracion-de-sistema/accesos/sync"
                element={<FormularioAccesos />}
              />
              <Route
                path="/administracion-de-sistema/usuarios"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/usuarios/nuevo-usuario"
                element={<FormularioCrearUsuario />}
              />
              <Route
                path="/administracion-de-sistema/usuarios/lista-usuarios"
                element={<ListaUsuarios />}
              />
              <Route
                path="/administracion-de-sistema/tema"
                element={<TemaUI />}
              />
              <Route
                path="/administracion-de-sistema/firmantes"
                element={<Firmantes />}
              />
              <Route
                path="/administracion-de-sistema/cartelera-institucional"
                element={<CarteleraInstitucional />}
              />
              <Route
                path="/administracion-de-sistema/permisos"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/permisos/lista"
                element={<PermissionsList />}
              />
              <Route
                path="/administracion-de-sistema/permisos/crear-permiso"
                element={<FormularioPermisos />}
              />
              <Route
                path="/administracion-de-sistema/permisos/asignar-permisos"
                element={<FormularioAsignarPermisos />}
              />
              <Route
                path="/administracion-de-sistema/parametros-sistema"
                element={<ListaParametros />}
              />
              <Route
                path="/administracion-de-sistema/tipos-uso-imagenes"
                element={<ListaTiposUsoImagenes />}
              />
              <Route
                path="/administracion-de-sistema/tipos-uso-imagenes/crear-tipo-uso-imagenes"
                element={<FormularioTipoUsoImagenes />}
              />
              <Route
                path="/administracion-de-sistema/carga-masiva"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-sistema/carga-masiva/recibos-nomina"
                element={<ListaRecibosNomina />}
              />
              <Route
                path="/administracion-de-sistema/carga-masiva/recibos-nomina/cargar-recibo"
                element={<FormularioRecibosNomina />}
              />
              <Route
                path="/administracion-de-sistema/documentos-por-tramite"
                element={<DocumentosPorTramite />}
              />

              <Route path="/gestion-plazas" element={<MenuItems />} />
              <Route path="/gestion-plazas/tramites" element={<MenuItems />} />
              <Route
                path="/gestion-plazas/tramites/buscar"
                element={<BuscarTramite />}
              />
              <Route
                path="/gestion-plazas/tramites/nuevo-tramite"
                element={<NuevoTramite />}
              />
              <Route
                path="/gestion-plazas/tramites/alta/nueva-vacante"
                element={<NuevaVacante />}
              />
              <Route
                path="/gestion-plazas/tramites/alta"
                element={<Wizard />}
              />
              <Route
                path="/gestion-plazas/tramites/alta/wizard"
                element={<Wizard />}
              />
              <Route
                path="/gestion-plazas/tramites/wizard"
                element={<WizardTramites />}
              />
              <Route
                path="/gestion-plazas/tramites/buscar-vacante"
                element={<BuscarVacante />}
              />
              <Route
                path="/gestion-plazas/tramites/baja"
                element={<BajaVacante />}
              />

              {/* Nuevos */}
              <Route
                path="/gestion-plazas/empleados"
                element={<EmpleadosUI />}
              />
              <Route
                path="/gestion-plazas/empleados/datos-personales"
                element={<GestionDatosPersonales />}
              />

              {/* Reporte de Inventario de Plazas (original) */}
              <Route
                path="/gestion-plazas/reporte-inventario-plazas"
                element={<ReporteDeInventarioDePlazasOriginal />}
              />
              <Route
                path="/gestion-plazas/reporte-inventario-plazas/historicos"
                element={<HistoricosPorPlaza />}
              />
              <Route
                path="/gestion-plazas/reporte-inventario-plazas/nueva-plaza"
                element={<FormularioAltaPlaza />}
              />
              <Route
                path="/gestion-plazas/reporte-inventario-plazas/editar-plaza/:id"
                element={<FormularioAltaPlaza />}
              />

              {/* Dividir plazas */}
              <Route
                path="/gestion-plazas/reporte-inventario-plazas-copia"
                element={<ReporteDeInventarioDePlazasDividirPLazas />}
              />
              <Route
                path="/gestion-plazas/control-plazas-presupuestales"
                element={<ReporteDeInventarioDePlazasDividirPLazas />}
              />

              {/* Layout de Vacante */}
              <Route
                path="/gestion-plazas/vacante/:id"
                element={<VacanteLayout />}
              />

              <Route
                path="/gestion-plazas/incapacidades/alta-de-incapacidades"
                element={<IncapacidadesInterinos />}
              />
              <Route
                path="/gestion-plazas/incapacidades/alta-de-interinos"
                element={<AltaDeInterinos />}
              />
              <Route
                path="/gestion-plazas/incapacidades/reportes"
                element={<Reportes />}
              />
              <Route
                path="/gestion-plazas/incapacidades"
                element={<MenuItems />}
              />
              <Route
                path="/administracion-de-personal/historial"
                element={<Historial />}
              />
              <Route
                path="/administracion-de-personal/organigrama-reportes"
                element={<OrganigramaReportes />}
              />

              <Route path="/portal-empleado" element={<PortalEmpleado />} />
              <Route path="/portal-empleado/formatos" element={<Formatos />} />
              <Route
                path="/portal-empleado/datos-personales"
                element={<InformacionDelEmpleado />}
              />
              <Route
                path="/portal-empleado/licencias-permisos"
                element={<LicenciasPermisos />}
              />
              <Route
                path="/portal-empleado/historial-laboral"
                element={<HistorialLaboral />}
              />
              <Route
                path="/portal-empleado/historial-curricular"
                element={<HistorialCurricular />}
              />
              <Route
                path="/portal-empleado/nomina"
                element={<NominaEmpleados />}
              />
              <Route
                path="/portal-empleado/incidencias"
                element={<IncidenciasEmpleado />}
              />
              <Route
                path="/portal-empleado/tarjeta-checadora"
                element={<TarjetaChecadora />}
              />
              <Route
                path="/portal-empleado/justificantes"
                element={<JustificantesList />}
              />
              <Route
                path="/portal-empleado/justificantes/crear-justificante"
                element={<FormularioJustificantes />}
              />

              <Route path="/nomina" element={<MenuItems />} />
              <Route path="/nomina/calculo" element={<CalculoNomina />} />
              <Route
                path="/nomina/calculo/aplicacion"
                element={<Registros />}
              />

              {/* <Route path="/nomina/tipos-de-nomina" element={<TiposNomina />} /> */}
              <Route
                path="/nomina/tipos-de-percepcion"
                element={<TiposPercepcion />}
              />
              <Route
                path="/nomina/tipos-de-deduccion"
                element={<TiposDeduccion />}
              />
              <Route path="/nomina/registros-calculo" element={<Registros />} />

              <Route path="/nomina/pre-nomina" element={<PreNomina />} />
              <Route
                path="/nomina/clave-interna-percepcion"
                element={<ClaveInternaPercepcion />}
              />
              <Route
                path="/nomina/clave-interna-deduccion"
                element={<ClaveInternaDeduccion />}
              />

              <Route
                path="/nomina/configuracion-de-nomina/conceptos"
                element={<ListaConceptos />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/conceptos/nuevo-concepto"
                element={<FormularioConceptos />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/conceptos/editar-concepto/:id"
                element={<FormularioConceptos />}
              />

              <Route
                path="/nomina/alta-de-incidencias"
                element={<ListaConceptosPorOficios />}
              />
              <Route
                path="/nomina/alta-de-incidencias/nueva-alta-incidencia"
                element={<AltaDeIncidencias />}
              />
              <Route
                path="/nomina/alta-de-incidencias/:id"
                element={<FormularioConceptosPorOficios />}
              />
              <Route
                path="/nomina/conceptos-pruebas"
                element={<FormularioConceptosPorOficios />}
              />
              <Route
                path="/nomina/alta-de-incidencias/:id/editar-concepto"
                element={<FormularioConceptosPorOficios />}
              />

              <Route
                path="/nomina/concepto-percepciones"
                element={<ConceptoPercepciones />}
              />
              <Route
                path="/nomina/concepto-deducciones"
                element={<ConceptoDeducciones />}
              />
              <Route
                path="/nomina/tabulador-detalle-conceptos"
                element={<PercepcionesDeducciones />}
              />
              <Route
                path="/nomina/concepto-percepciones-deducciones"
                element={<VerTabulaciones />}
              />

              <Route
                path="/nomina/configuracion-de-nomina/tabuladores"
                element={<NombresTabuladores />} //Tabuladores
              />
              <Route
                path="/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador"
                element={<Tabuladores />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/crear-tabulador"
                element={<TabuladoresForm />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/editar-tabulador"
                element={<TabuladoresForm />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/tabuladores/FormularioTabulacion/:id"
                element={<FormularioTabulacion />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/tabuladores/FormularioTabulacion"
                element={<FormularioTabulacion />}
              />

              <Route
                path="/nomina/inicio-cierre-periodo"
                element={<InicioCierrePeriodo />}
              />

              <Route path="/pagos" element={<MenuItems />} />
              <Route path="/pagos/reporte-pagos" element={<Pagos />} />
              <Route
                path="/pagos/constancia-no-adeudo"
                element={<FormularioConstanciaNoAdeudo />}
              />
              <Route
                path="/pagos/reporte-conceptos-estatales"
                element={<ConceptosEstatalesPage />}
              />
              <Route path="pagos/cheques" element={<MenuItems />} />
              <Route
                path="pagos/cheques/reasignacion-cancelacion"
                element={<BuscarCheques />}
              />
              <Route
                path="/pagos/cheques/asignar-cheques"
                element={<AsignarCheques />}
              />
              <Route
                path="/pagos/cheques/asignar-cheques/:id"
                element={<AsignarCheque />}
              />
              <Route path="/pagos/reintegros" element={<Reintegros />} />

              <Route
                path="/nomina/configuracion-de-nomina/tipos-nomina"
                element={<ListaTiposNomina />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/tipos-nomina/crear-tipo-nomina"
                element={<FormularioTipoNomina />}
              />
              <Route
                path="/nomina/configuracion-de-nomina"
                element={<MenuItems />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/parametros-de-nomina"
                element={<ListaParametrosNomina />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/parametros-de-nomina/nuevo-parametro-nomina"
                element={<FormularioParametroNomina />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/parametros-de-nomina/editar-parametro-nomina/:id"
                element={<FormularioParametroNomina />}
              />
              <Route
                path="/nomina/configuracion-de-nomina/isr"
                element={<ListaIsr />}
              />
              <Route
                path="/nomina/reportes"
                element={<MenuItems />}
              />
               <Route
                path="/nomina/reportes/prenomina"
                element={<GenerarReportePrenomina />}
              />
               <Route
                path="/nomina/reportes/reportes-generales"
                element={<ReporteBurofilePagoBuro />}
              />


              <Route path="/formatos" element={<MenuItems />} />
              <Route
                path="/formatos/filiacion"
                element={<VisualizaFiliacion />}
              />
              <Route path="/formatos/fup" element={<FormatoUnicoPersonal />} />
              <Route
                path="/formatos/orden-presentacion"
                element={<OrdenDePresentacion14 />}
              />

              <Route path="/catalogos" element={<Catalogos />} />
              <Route
                path="/catalogos/capital-humano"
                element={<CapitalHumano />}
              />
              <Route path="/catalogos/empleados" element={<EmpleadosUI />} />
              <Route
                path="/catalogos/estructura-organizacional"
                element={<EstructuraOrganizacional />}
              />
              <Route
                path="/catalogos/relacion-alumno-maestro"
                element={<RelacionAlumnoMaestro />}
              />
              <Route
                path="/catalogos/aprobacion-plazas"
                element={<AprobacionDePlazas />}
              />
              <Route
                path="/catalogos/centros-de-trabajo"
                element={<CentrosDeTrabajo />}
              />
              <Route
                path="/catalogos/control-plazas-presupuestales"
                element={<ControlDePlazasPresupuestales_BMORE />}
              />
              <Route
                path="/catalogos/reporte-inventario-de-plazas"
                element={<ReporteDeInventarioDePlazas />}
              />
              <Route
                path="/catalogos/capital-humano"
                element={<CapitalHumano />}
              />
              <Route
                path="/catalogos/capital-humano/plazas"
                element={<CapitalHumanoComponent />}
              />

              <Route path="/centros-trabajo" element={<CentrosTrabajo />} />
              <Route
                path="/centros-trabajo/centros-de-trabajo"
                element={<CentrosDeTrabajo />}
              />
              <Route
                path="/centros-trabajo/tipos-centros-de-trabajo"
                element={<TiposCentrosDeTrabajo />}
              />

              {/* BMORE */}
              <Route path="/dashboard" element={<Dashboard />} />
              <Route path="/organigrama" element={<Organigrama />} />
              <Route
                path="/control-asistencia"
                element={<ControlAsistencia />}
              />
              <Route path="/plazas-estatales" element={<PlazasDashboard />} />
              <Route
                path="/configuracion-suplencias"
                element={<ConfiguracionDeSuplencias />}
              />
              <Route
                path="/aprobacion-de-plazas"
                element={<AprobacionDePlazas />}
              />
              <Route path="/revision-de-fup" element={<RevisionFUP />} />
              <Route path="generacion-fup" element={<GeneraFUP />} />

              <Route
                path="/permisos-movimientos"
                element={<PermisosMovimientos />}
              />
              <Route path="/empleados" element={<Empleados />} />

              <Route
                path="/portal-control-asistencias"
                element={<MenuItems />}
              />
              <Route
                path="/portal-control-asistencias/reloj-checador"
                element={<RelojChecador />}
              />
              <Route
                path="/portal-control-asistencias/asignacion-de-turnos"
                element={<ConfiguracionTurnos />}
              />
              <Route
                path="/portal-control-asistencias/configuracion-de-asistencias"
                element={<ConfiguracionAsistencias />}
              />
              <Route
                path="/portal-control-asistencias/alta-de-turnos"
                element={<AltaDeTurnos />}
              />
              <Route
                path="/portal-control-asistencias/calendario-escolar"
                element={<CalendarioEscolar />}
              />
              <Route
                path="/portal-control-asistencias/sincronizar"
                element={<SincronizarMovimientos />}
              />
              <Route
                path="/portal-control-asistencias/logs"
                element={<LogsSincronizacion />}
              />
              <Route
                path="/portal-control-asistencias/historial-de-incidencias"
                element={<HistorialDeIncidencias />}
              />
              <Route
                path="/portal-control-asistencias/alta-de-incidencias"
                element={<AltaIncidencias />}
              />
              <Route
                path="/portal-control-asistencias/alta-inasistencias-direccion"
                element={<AltaInasistenciasDireccion />}
              />

              <Route
                path="/gestion-de-usuarios"
                element={<GestionDeUsuarios />}
              />

              <Route
                path="/administracion-de-sistema/generacion-de-foliosF"
                element={<GeneracionFolios/>}
              />

              <Route
                path="/formulario-orden-presentacion"
                element={<FormOrdenPresentacion />}
              />
              <Route path="/bajas-personal" element={<BajasPersonal />} />
              <Route
                path="/formato-unico-de-personal-estatal"
                element={<FormatoUnicoDePersonalEstatal />}
              />
              <Route path="/filiacion" element={<Filiacion />} />
              <Route
                path="/inventarioDePlazas"
                element={<ReporteDeInventarioDePlazas />}
              />
              <Route
                path="/ControlDePlazasPresupuestales_BMORE"
                element={<ControlDePlazasPresupuestales_BMORE />}
              />
              <Route
                path="/ProyeccionDeEscenariosDeNomina"
                element={<ProyeccionDeEscenariosDeNomina />}
              />
              <Route path="/plazas-catalogos" element={<PlazasCatalogos />} />
            </Route>
          </>
        ) : !loading ? (
          <>
            <Route index path="/" element={<Login />} />
          </>
        ) : (
          <></>
        )}
        {!loading && <Route path="*" element={<NotFound />} />}
      </Routes>
    </Guard>
  );
}
