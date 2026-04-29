import { Link, useLocation } from "react-router-dom";
import MenuItems from "../../../common/MenuItems";
export default function Catalogos() {
  const { pathname } = useLocation();
  return <MenuItems path={pathname} />;
}

const bmore_components = [
  "/dashboard",
  "/organigrama",
  "/control-asistencia",
  "/plazas-estatales",
  "/configuracion-suplencias",
  "/aprobacion-de-plazas",
  "/revision-de-fup",
  "/generacion-fup",
  "/permisos-movimientos",
  "/empleados",
  "/portal-control-asistencias",
  "/portal-control-asistencias/sincronizar",
  "/portal-control-asistencias/logs",
  "/gestion-de-usuarios",
  "/formulario-orden-presentacion",
  "/bajas-personal",
  "/formato-unico-de-personal-estatal",
  "/filiacion",
  "/inventarioDePlazas",
  "/ControlDePlazasPresupuestales",
  "/ProyeccionDeEscenariosDeNomina",
];
