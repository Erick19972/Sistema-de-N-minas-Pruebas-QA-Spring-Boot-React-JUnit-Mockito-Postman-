export const CURRENT_TITLE = [
    'Historial de movimientos',
    'Bitacora de movimientos'
]

export const columns = [
    {
        header: "Id de Trabajador",
        accessorKey: "id",
        filterFn: "includesString",
    },
    {
        header: "Nombre",
        accessorKey: "name",
        filterFn: "includesString",
    },
    {
        header: "Categoria",
        accessorKey: "category",
        filterFn: "includesString",
    },
    {
        header: "Tipo de ultimo movimiento",
        accessorKey: "movType",
        filterFn: "includesString",
    },
    {
        header: "Fecha de ultimo movimiento",
        accessorKey: "date",
        filterFn: "includesString",
    },
]

export const columnsMov = [
    {
        header: "Campo modificado",
        accessorKey: "Campo",
        filterFn: "includesString",
    },
    {
        header: "Valor previo",
        accessorKey: "ValorP",
        filterFn: "includesString",
    },
    {
        header: "Valor nuevo",
        accoessorKey: "ValorN",
        filterFn: "includesString",
    },
    {
        header: "Fecha y hora de la modificacion",
        accessorKey: "FechaHr",
        filterFn: "includesString",
    },
    {
        header: "Usuario que realizo la modificacion",
        accessorKey: "Usuario",
        filterFn: "includesString",
    },

]


export const Mov = [
    { Campo: "Actualizacion de plaza", ValorP: "Inactivo", ValorN: "Activo", FechaHr: "21-01-2025 20:52:32", Usuario: "Lopez" },
    { Campo: "Cambio de salario", ValorP: "$12,000", ValorN: "$14,000", FechaHr: "20-01-2025 15:30:21", Usuario: "Perez" },
    { Campo: "Actualización de horario", ValorP: "8:00 AM - 4:00 PM", ValorN: "9:00 AM - 5:00 PM", FechaHr: "19-01-2025 10:15:00", Usuario: "Martinez" },
    { Campo: "Asignación de proyecto", ValorP: "N/A", ValorN: "Proyecto Alfa", FechaHr: "18-01-2025 12:45:11", Usuario: "Hernandez" },
    { Campo: "Cambio de puesto", ValorP: "Auxiliar", ValorN: "Supervisor", FechaHr: "17-01-2025 09:25:33", Usuario: "Ramirez" },
    { Campo: "Modificación de días de vacaciones", ValorP: "10 días", ValorN: "15 días", FechaHr: "16-01-2025 14:00:00", Usuario: "Gomez" },
    { Campo: "Actualización de estatus", ValorP: "Activo", ValorN: "Inactivo", FechaHr: "15-01-2025 11:40:55", Usuario: "Fernandez" },
    { Campo: "Registro de licencia médica", ValorP: "N/A", ValorN: "15 días", FechaHr: "14-01-2025 08:22:40", Usuario: "Diaz" },
    { Campo: "Cambio de sucursal", ValorP: "Sucursal Norte", ValorN: "Sucursal Centro", FechaHr: "13-01-2025 13:10:20", Usuario: "Lopez" }
]


export const data = [
    { id: "12345", name: "Eduardo", category: "Maestro", movType: "licencia economica", date: "22/01/25" },
    { id: "23456", name: "Juan", category: "Maestro", movType: "licencia economica", date: "22/01/25" },
    { id: "34567", name: "Luis", category: "Maestro", movType: "licencia economica", date: "22/01/25" }

]