import { loadHook } from "@utils/lattice-design";
import { useEffect, useState } from "react";
import { Button } from "react-bootstrap";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { AgGridReact } from "ag-grid-react";
import IncidenciasService from "@services/control-asistencia/incidencias";
import LoaderFullWidth from "@common/LoaderFullWidth";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaEmpleados({
    currentCCT,
    setCurrentEmpleado,
    setShowModal,
    empleadoQuery,
}) {
    const [empleadosCCT, setEmpleadosCCT] = useState(null);
    const [theme] = loadHook("useTheme");

    useEffect(() => {
        if (currentCCT) {
            setEmpleadosCCT(null);
            IncidenciasService.getEmpleadosCentroDeTrabajo(
                currentCCT.claveCct
            ).then((empleadosResp) => {
                console.log(
                    "Object Structure:",
                    empleadosResp[0]
                );
                setEmpleadosCCT(empleadosResp);
            });
        }
    }, [currentCCT]);

    const columnDefs = [
        {
            headerName: "Empleado",
            valueGetter: (params) =>
                params.data?.empleado?.numeroEmpleado,
            width: 150,
            cellStyle: {
                justifyContent: "center",
                fontWeight: 700,
            },
            pinned: "left",
        },
        {
            headerName: "RFC",
            minWidth: 140,
            valueGetter: (params) =>
                params.data?.empleado?.persona?.rfc || "--",
        },
        {
            headerName: "Nombre Completo",
            valueGetter: (params) => {
                const persona =
                    params.data?.empleado?.persona;
                if (!persona) return "--";
                const {
                    nombre,
                    primerApellido,
                    segundoApellido,
                } = persona;
                return [
                    nombre,
                    primerApellido,
                    segundoApellido,
                ]
                    .filter(Boolean)
                    .join(" ");
            },
            flex: 1,
            minWidth: 220,
        },
        {
            headerName: "CURP",
            valueGetter: (params) =>
                params.data?.empleado?.curp || "--",
            minWidth: 160,
        },
        {
            headerName: "Centro de Trabajo",
            valueGetter: (params) =>
                params.data?.centroTrabajo?.claveCct ||
                "--",
            minWidth: 140,
        },
        // {
        //     headerName: "Clave Federal",
        //     valueGetter: (params) =>
        //         params.data?.plaza?.conPlaza || "--",
        //     minWidth: 120,
        // },
        // {
        //     headerName: "Puesto",
        //     valueGetter: (params) => {
        //         const puestoId =
        //             params.data?.plaza?.puesto?.puestoId;
        //         const tipoPlazaNombre =
        //             params.data?.plaza?.tipoPlaza?.nombre;
        //         if (!puestoId && !tipoPlazaNombre)
        //             return "--";
        //         return [puestoId, tipoPlazaNombre]
        //             .filter(Boolean)
        //             .join(" - ");
        //     },
        //     minWidth: 140,
        // },
        // {
        //     headerName: "Categoria",
        //     valueGetter: (params) =>
        //         params.data?.plaza?.puesto?.categoriaId ||
        //         "--",
        //     minWidth: 100,
        // },
        // {
        //     headerName: "Unidad",
        //     valueGetter: (params) =>
        //         params.data?.plaza?.unidad || "--",
        //     minWidth: 90,
        // },
        // {
        //     headerName: "Sub Unidad",
        //     valueGetter: (params) =>
        //         params.data?.plaza?.subUnidad || "--",
        //     minWidth: 110,
        // },
        {
            headerName: "Acciones",
            // field: "incidencia",
            minWidth: 130,
            sortable: false,
            filter: false,
            pinned: "right",
            cellStyle: {
                display: "flex",
                justifyContent: "center",
                alignItems: "center",
            },
            cellRenderer: (params) => (
                <Button
                    className="py-2"
                    onClick={() => {
                        setShowModal(true);
                        setCurrentEmpleado(params.data);
                        console.log(params.data);
                    }}
                >
                    {"Alta Inasistencias"}
                </Button>
            ),
        },
    ];

    const defaultColDef = {
        resizable: true,
        sortable: true,
        filter: false, // maqueta: sin filtros
    };

    return (
        // <Card
        //     className="mt-3"
        //     title="Empleados"
        // >
        <div
            id="tabla-empleados-inasistencias"
            className="ag-theme-quartz"
            style={{ height: 480, width: "100%" }}
        >
            <style>{styles(theme)}</style>
            {!empleadosCCT && (
                <LoaderFullWidth msg="Cargando empleados..." />
            )}

            {empleadosCCT && (
                <AgGridReact
                    rowData={empleadosCCT || []}
                    columnDefs={columnDefs}
                    defaultColDef={defaultColDef}
                    headerHeight={40}
                    rowHeight={60}
                    quickFilterText={empleadoQuery}
                />
            )}
        </div>
        // </Card>
    );
}

const styles = (theme) => `
    /* Header background */
    #tabla-empleados-inasistencias .ag-header {
        background-color: var(--${theme}) !important;
    }

    /* Header text color */
    #tabla-empleados-inasistencias .ag-header-cell-label {
        color: white;
    }

    /* Header resize bar */
    #tabla-empleados-inasistencias .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }

    /* Cell */
    #tabla-empleados-inasistencias .ag-cell {
        display: flex;
        align-items: center; /* vertical alignment */
    }

    /* Ellipsis cell */
    #tabla-empleados-inasistencias .ellipsis-cell {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }
`;
