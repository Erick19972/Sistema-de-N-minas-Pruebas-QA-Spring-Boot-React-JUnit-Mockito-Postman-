# Rutas

A continuación se describen las rutas principales de la aplicación, junto con sus subrutas, llamadas API relacionadas y permisos necesarios.

## Home/Inicio
Página principal de la aplicación, el punto de entrada para los usuarios.  

/  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## OAuth login redirect
Ruta de redirección para el inicio de sesión utilizando OAuth con WSO2.  

/login/oauth2/code/wso2  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Perfil de usuario
Muestra la información personal y configuración del usuario autenticado.  

/perfil  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Gestión de plazas
Sección dedicada a la administración de plazas dentro del sistema.  

/gestion-plazas  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Trámites
Área para realizar trámites relacionados con las plazas.  

/gestion-plazas/tramites  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

#### Nuevas Vacantes
Formulario para crear una nueva vacante en el sistema.  

/gestion-plazas/tramites/nueva-vacante  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

#### Buscar Vacantes
Herramienta para buscar vacantes existentes.  

/gestion-plazas/tramites/buscar-vacante  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Detalles de Vacantes
Detalles específicos de una vacante identificada por su ID.  

/gestion-plazas/vacante/:id  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Portal del Empleado
Espacio dedicado a los empleados para consultar información personal.  

/portal-empleado  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Licencias y Permisos
Gestión de licencias y permisos del empleado.  

/portal-empleado/licencias-permisos  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Historial Laboral
Consulta del historial laboral del empleado.  

/portal-empleado/historial-laboral  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Nómina
Sección general para la gestión de nóminas.  

/nomina  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Tipos de Nómina
Lista de los diferentes tipos de nómina disponibles.  

/nomina/tipos-de-nomina  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Tipos de Percepción
Tipos de percepciones aplicables en la nómina.  

/nomina/tipos-de-percepcion  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Tipos de Deducción
Tipos de deducciones aplicables en la nómina.  

/nomina/tipos-de-deduccion  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Clave Interna de Percepción
Claves internas asociadas a percepciones.  

/nomina/clave-interna-percepcion  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Clave Interna de Deducción
Claves internas asociadas a deducciones.  

/nomina/clave-interna-deduccion  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionadas**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Concepto de Percepciones
Definición de conceptos relacionados con percepciones.  

/nomina/concepto-percepciones  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Concepto de Deducciones
Definición de conceptos relacionados con deducciones.  

/nomina/concepto-deducciones  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Gestión de Usuario
Administración de usuarios del sistema.  

/gestion-de-usuarios  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Filiación
Información y gestión de filiación de personal.  

/filiacion  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## FUP: Formato Único de Personal
Formulario único para el registro de personal estatal.  

/formato-unico-de-personal-estatal  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Dashboard
Panel de control con información general del sistema.  

/dashboard  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Organigrama
Estructura organizativa del sistema.  

/organigrama  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Plazas Estatales
Gestión de plazas a nivel estatal.  

/plazas-estatales  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Centros de Trabajo
Información sobre los centros de trabajo.  

/centros-de-trabajo  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Tipos de Centros de Trabajo
Clasificación de los tipos de centros de trabajo.  

/tipos-centros-de-trabajo  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Control de Plazas Presupuestales
Control y seguimiento de plazas presupuestales.  

/ControlDePlazasPresupuestales  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Inventario de Plazas
Inventario completo de plazas registradas.  

/inventarioDePlazas  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Proyección de Escenarios de Nómina
Herramienta para proyectar escenarios de nómina.  

/ProyeccionDeEscenariosDeNomina  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Portal de Control de Asistencias
Gestión del control de asistencias de empleados.  

/portal-control-asistencias  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Sincronización de Asistencias
Sincronización de datos de asistencias.  

/portal-control-asistencias/sincronizar  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

### Log de Asistencias
Registro de logs de asistencias procesadas.  

/portal-control-asistencias/logs  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |

## Catálogos de Plazas
Catálogos relacionados con las plazas.  

/plazas-catalogos  

**Llamadas API relacionadas**: 

| Método | Endpoint           | Descripción            |
|--------|--------------------|------------------------|
| GET    | [Ruta específica]  | [Descripción de la llamada] |

**Permisos relacionados**: 

| Permiso            | Descripción            |
|--------------------|------------------------|
| [Permiso requerido]| [Descripción del permiso] |