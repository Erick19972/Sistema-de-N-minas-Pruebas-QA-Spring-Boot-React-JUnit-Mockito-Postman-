export default function SetBSBreadcrumbs(location) {
  const routeMap = {
    "/": { title: "Menú Principal" },
    "/perfil": { title: "Mi Perfil" },

    "/portal-empleado": { title: "Portal del Empleado" },
    "/portal-empleado/formatos": { title: "Justificantes" },
    "/portal-empleado/datos-personales": { title: "Información del Empleado" },
    "/portal-empleado/licencias-permisos": { title: "Licencias y Permisos Registrados" },
    "/portal-empleado/historial-laboral": { title: "Historial Laboral" },
    "/portal-empleado/historial-curricular": { title: "Historial Curricular" },
    "/portal-empleado/nomina": { title: "Nómina de Empleado" },
    "/portal-empleado/incidencias": { title: "Incidencias" },
    "/portal-empleado/tarjeta-checadora": { title: "Tarjeta Checadora" },

    "/portal-control-asistencias": { title: "Portal de Control de Asistencia" },
    "/portal-control-asistencias/reloj-checador": { title: "Reloj Checador" },
    "/portal-control-asistencias/configuracion-de-turnos": { title: "Configuración de Turnos" },
    "/portal-control-asistencias/alta-de-turnos": { title: "Alta de Turnos" },
    "/portal-control-asistencias/asignacion-de-turnos": { title: "Asignación de Turnos" },
    "/portal-control-asistencias/configuracion-de-asistencias": { title: "Configuración de Asistencias" },
    "/portal-control-asistencias/calendario-escolar": { title: "Calendario Escolar" },
    "/portal-control-asistencias/sincronizar": { title: "Sincronizar Movimientos" },
    "/portal-control-asistencias/logs": { title: "Logs de Sincronización" },
    "/portal-control-asistencias/historial-de-incidencias": { title: "Historial de Incidencias" },
    "/portal-control-asistencias/alta-de-incidencias": { title: "Alta de Incidencias" },
    "/portal-control-asistencias/alta-inasistencias-direccion": { title: "Alta de Inasistencias - Dirección" },

    "/gestion-plazas": { title: "Gestión de Plazas" },
    "/gestion-plazas/tramites": { title: "Trámites" },
    "/gestion-plazas/tramites/wizard": { title: "Trámite General" },
    "/gestion-plazas/tramites/alta": { title: "Alta" },
    "/gestion-plazas/tramites/baja": { title: "Baja" },
    "/gestion-plazas/tramites/buscar": { title: "Buscar Trámite" },
    "/gestion-plazas/tramites/buscar-vacante": { title: "Buscar Vacante" },
    "/gestion-plazas/tramites/alta/wizard": { title: "Proceso de Alta" },
    "/gestion-plazas/tramites/nuevo-tramite": { title: "Nuevo Trámite" }, // de develop
    "/gestion-plazas/empleados": { title: "Empleados" },
    "/gestion-plazas/empleados/datos-personales": { title: "Información del Empleado" }, // de HEAD
    "/gestion-plazas/control-plazas-presupuestales": { title: "Control de Plazas Presupuestales" },
    "/gestion-plazas/reporte-inventario-plazas": { title: "Reporte de Inventario de Plazas" },
    "/gestion-plazas/incapacidades/alta-de-incapacidades": { title: "Alta de Incapacidades" },
    "/gestion-plazas/incapacidades/alta-de-interinos": { title: "Alta de Interinos" },
    "/gestion-plazas/incapacidades/reportes": { title: "Reportes" },
    "/gestion-plazas/incapacidades": { title: "Incapacidades" },

    "/firma-electronica-ui": { title: "Firma Electrónica" },

    "/catalogos": { title: "Catálogos" },
    "/catalogos/capital-humano": { title: "Capital Humano" },
    "/catalogos/capital-humano/plazas": { title: "Plazas" },
    "/catalogos/empleados": { title: "Empleados" },
    "/catalogos/estructura-organizacional": { title: "Estructura Organizacional" },
    "/catalogos/relacion-alumno-maestro": { title: "Relación Alumnos - Maestro" },
    "/catalogos/aprobacion-plazas": { title: "Aprobación de Plazas" },
    "/catalogos/centros-de-trabajo": { title: "Centros de Trabajo" },
    "/catalogos/control-plazas-presupuestales": { title: "Control de Plazas Presupuestales" },
    "/catalogos/reporte-inventario-de-plazas": { title: "Reporte de Inventario de Plazas" },

    "/centros-trabajo": { title: "Centros de Trabajo" },
    "/centros-trabajo/centros-de-trabajo": { title: "Centros de Trabajo" },
    "/centros-trabajo/tipos-centros-de-trabajo": { title: "Tipos de Centros de Trabajo" },

    "/formatos": { title: "Formatos" },
    "/formatos/filiacion": { title: "Filiación" },
    "/formatos/fup": { title: "Formato Único de Personal - FUP" },
    "/formatos/orden-presentacion": { title: "Orden de Presentación" },

    "/nomina": { title: "Administración de Nómina" },
    "/nomina/calculo": { title: "Cálculo" },
    "/nomina/pre-nomina": { title: "Pre-Nómina" },
    "/nomina/registros-calculo": { title: "Tabla de Cálculos" },
    "/nomina/calculo/aplicacion": { title: "Aplicar" },
    "/nomina/tipos-de-percepcion": { title: "Tipos de Percepción" },
    "/nomina/tipos-de-deduccion": { title: "Tipos de Deducción" },
    "/nomina/clave-interna-percepcion": { title: "Clave Interna de Percepción" },
    "/nomina/clave-interna-deduccion": { title: "Clave Interna de Deducción" },
    "/nomina/concepto-percepciones": { title: "Concepto de Percepciones" },
    "/nomina/concepto-deducciones": { title: "Concepto de Deducciones" },

    // listado Tabuladores (destino real)
    "/nomina/concepto-percepciones-deducciones": { title: "Percepciones y Deducciones" },

    // alias visual actualizado → listado real de tabuladores dentro de configuración
    "/nomina/configuracion-de-nomina/tabuladores": { title: "Tabuladores" },
    "/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador": { title: "Tabuladores del grupo" },
    "/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/tabla": { title: "Tabuladores Agrupados" },
    "/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/crear-tabulador": { title: "Crear Tabulador" },
    "/nomina/configuracion-de-nomina/tabuladores/por-nombre-tabulador/editar-tabulador": { title: "Editar Tabulador" },

    // formulario (con padre Tabuladores)
    "/nomina/configuracion-de-nomina/tabuladores/formulariotabulacion": { title: "Formulario de Tabulación" },
    "/nomina/configuracion-de-nomina/tabuladores/formulariotabulacion/*": { title: "Formulario de Tabulación" },

    "/nomina/configuracion-de-nomina/tipos-nomina": { title: "Tipos de Nómina" },
    "/nomina/configuracion-de-nomina/conceptos": { title: "Conceptos" },
    "/nomina/configuracion-de-nomina/conceptos/nuevo-concepto": { title: "Nuevo Concepto" },           // de develop
    "/nomina/configuracion-de-nomina/conceptos/editar-concepto/:id": { title: "Editar Concepto" },     // de develop
    "/nomina/registro-calculo": { title: "Registro Cálculo" },
    "/nomina/alta-de-incidencias": { title: "Alta de Incidencias" },
    "/nomina/alta-de-incidencias/nueva-alta-incidencia": { title: "Nueva Alta de Incidencia" },
    "/nomina/alta-de-incidencias/:id": { title: "Editar Alta de Incidencia" },
    "/nomina/configuracion-de-nomina": { title: "Configuración de Nómina" },
    "/nomina/configuracion-de-nomina/parametros-de-nomina/nuevo-parametro-nomina": { title: "Crear Parámetro de Nómina" },
    "/nomina/configuracion-de-nomina/parametros-de-nomina": { title: "Parámetros de Nómina" },
    "/nomina/configuracion-de-nomina/tipos-nomina/crear-tipo-nomina": { title: "Crear Tipo de Nómina" },
    "/nomina/configuracion-de-nomina/isr": { title: "ISR" },
    "/nomina/inicio-cierre-periodo": { title: "Inicio/Cierre de Periodo" },
    "/nomina/reportes": { title: "Reportes Nómina" },
    "/nomina/reportes/prenomina": {title: "Reporte Prenómina"},
    "/nomina/reportes/reportes-generales": {title: "Reportes Generales"},

    "/administracion-de-sistema": { title: "Administración de Sistema" },
    "/administracion-de-sistema/cartelera-institucional": { title: "Cartelera Institucional" },
    "/administracion-de-sistema/roles": { title: "Roles" },
    "/administracion-de-sistema/roles/lista": { title: "Lista de Roles" },
    "/administracion-de-sistema/roles/asignar": { title: "Asignar Rol" },
    "/administracion-de-sistema/accesos": { title: "Accesos" },
    "/administracion-de-sistema/accesos/lista": { title: "Lista de Accesos" },
    "/administracion-de-sistema/accesos/nuevo-menuitem": { title: "Crear Menú Item" },
    "/administracion-de-sistema/accesos/editar-menuitem/:id": { title: "Editar Menú Item" },
    "/administracion-de-sistema/accesos/sync": { title: "Añadir o Eliminar Accesos" },
    "/administracion-de-sistema/usuarios": { title: "Usuarios" },
    "/administracion-de-sistema/usuarios/nuevo-usuario": { title: "Crear Usuario" },
    "/administracion-de-sistema/tema": { title: "Configuración de Tema" },
    "/administracion-de-sistema/firmantes": { title: "Firmantes" },
    "/administracion-de-sistema/parametros-sistema": { title: "Parámetros del Sistema" },
    "/administracion-de-sistema/tipos-uso-imagenes": { title: "Lista Tipos Uso Imágenes" },
    "/administracion-de-sistema/tipos-uso-imagenes/crear-tipo-uso-imagenes": { title: "Crear Tipo Uso Imagenes" },
    "/administracion-de-sistema/documentos-por-tramite": { title: "Documentos por Trámite" },

    "/pagos": { title: "Pagos" },
    "/pagos/reintegros": { title: "Reintegros" },
    "/pagos/reporte-pagos": { title: "Reporte de Pagos" },
    "/pagos/cheques": { title: "Cheques" },
    "/pagos/cheques/reasignacion-cancelacion": { title: "Reasignación y Cancelación de Cheques" },
    "/pagos/cheques/reposicion-de-cheques": { title: "Reposicion de Cheques" },
    "/pagos/cheques/asignar-cheques": { title: "Asignar Cheques" },
    "/pagos/cheques/asignar-cheques/:id": { title: "Asignar Cheque" },
    "/pagos/constancia-no-adeudo": { title: "Constancia de No Adeudo" },
  };

  // 👇 normaliza SIEMPRE a minúsculas para construir breadcrumbs/links
  const rawPath = location.pathname || "/";
  const path = rawPath.toLowerCase();

  // convierte patrón de ruta a regex (soporta :param y *)
  const toRegex = (pattern) => {
    const rx =
      "^" +
      pattern
        .replace(/\//g, "\\/")
        .replace(/:\w+/g, "[^/]+")
        .replace(/\*/g, ".*") +
      "$";
    return new RegExp(rx);
  };

  // encuentra el mejor match (prioriza el más específico: cadena más larga)
  const matchRoute = (p) => {
    if (routeMap[p]) return routeMap[p];
    let best = null;
    let bestKeyLen = -1;
    for (const [key, meta] of Object.entries(routeMap)) {
      const re = toRegex(key);
      if (re.test(p) && key.length > bestKeyLen) {
        best = meta;
        bestKeyLen = key.length;
      }
    }
    return best;
  };

  // construir breadcrumbs
  const pathParts = path.split("/").filter(Boolean);
  const breadcrumbs = [{ name: "Inicio", path: "/" }];
  let currentPath = "";

  for (const part of pathParts) {
    currentPath += `/${part}`;
    const meta = matchRoute(currentPath);
    const linkPath = meta?.linkPath || currentPath; // siempre minúsculas
    breadcrumbs.push({
      name: meta?.title ?? part, // títulos con mayúsculas
      path: linkPath,
    });
  }

  // título de la página
  const meta = matchRoute(path);
  const title = meta?.title ?? "Default";

  // inserta padres declarados
  if (meta?.parents?.length) {
    const childIndex = breadcrumbs.length - 1;
    const idxNomina = breadcrumbs.findIndex((b) => b.path === "/nomina");
    let insertAt = idxNomina >= 0 ? idxNomina + 1 : childIndex;

    for (const parentPath of meta.parents) {
      const pm = matchRoute(parentPath) || {};
      const linkPath = pm.linkPath || parentPath;
      if (!breadcrumbs.some((b) => b.path === linkPath)) {
        breadcrumbs.splice(insertAt, 0, {
          name: pm.title ?? parentPath,
          path: linkPath,
        });
        insertAt++;
      }
    }
  }

  // dedupe adyacente por nombre (conserva el más específico)
  const clean = [];
  for (let i = 0; i < breadcrumbs.length; i++) {
    const cur = breadcrumbs[i];
    const next = breadcrumbs[i + 1];
    if (next && next.name === cur.name) continue;
    clean.push(cur);
  }

  return {
    title,
    breadcrumbs: clean.length > 1 ? clean : [{ name: "Inicio", path: "/" }],
  };
}
