import LoaderFullWidth from "@common/LoaderFullWidth";
import prenominaService from "@services/nominas/prenomina";
import { loadHook as loadState } from "@utils/lattice-design";
import { useState, useEffect, useMemo } from "react";
import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";
import { Form } from "react-bootstrap";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaIncidencias({ periodo }) {
    const [movimientos, setMovimientos] = useState(null);
    const [searchTerm, setSearchTerm] = useState("");
    const columnDefinitions = getColumnDefinitions();

    useEffect(() => {
        if (periodo) {
            fetchMovimientos();
        }
    }, [periodo]);

    const fetchMovimientos = async () => {
        // return;
        const movimientos =
            await prenominaService.getMovimientosByPeriodo(
                periodo
            );
        // console.log(movimientos[0]);
        const computed =
            getComputedMovimientos(movimientos);
        setMovimientos(computed);
    };

    return (
        <div>
            {!movimientos && (
                <LoaderFullWidth msg="Cargando movimientos..." />
            )}
            {movimientos && movimientos.length === 0 && (
                <p className="text-center my-5">
                    {
                        "No hay movimientos registrados para este periodo."
                    }
                </p>
            )}

            {movimientos && movimientos.length > 0 && (
                <div>
                    <Form.Control
                        className="mb-3 w-25"
                        type="text"
                        placeholder="Buscar movimiento"
                        onChange={(e) => {
                            setSearchTerm(e.target.value);
                        }}
                    />
                    <div style={{ height: "35vh" }}>
                        <AgGridReact
                            rowData={movimientos}
                            columnDefs={columnDefinitions}
                            localeText={AG_GRID_LOCALE_ES}
                            defaultColDef={{
                                flex: 1,
                                minWidth: 80,
                            }}
                            rowHeight={70}
                            autoSizeStrategy={{
                                type: "fitCellContents",
                            }}
                            quickFilterText={searchTerm}
                        />
                    </div>
                </div>
            )}
        </div>
    );
}

function getColumnDefinitions() {
    return [
        {
            headerName: "Revisada",
            field: "revisada",
            valueGetter: ({ data }) => {
                return data.revisada ? "Si" : "No";
            },
            cellStyle: {
                display: "flex",
                justifyContent: "center",
            },
        },
        {
            headerName: "Tipo Mov.",
            field: "tipo",
        },
        {
            headerName: "Monto",
            field: "monto",
        },
        {
            headerName: "Num. Emp.",
            field: "numeroEmpleado",
        },
        {
            headerName: "Nombre Empleado",
            cellRenderer: NombreCompletoCell,
            getQuickFilterText: ({ data }) => {
                return data.nombre
                    ? `${data.nombre} ${data.primerApellido} ${data.segundoApellido}`
                    : "";
            },
        },
        {
            headerName: "RFC",
            field: "rfc",
        },
        {
            headerName: "CURP",
            field: "curp",
        },
        {
            headerName: "Region",
            field: "region",
        },
        {
            headerName: "CCT",
            field: "cct",
        },
        {
            headerName: "Cve. Fed",
            field: "cveFed",
        },
        {
            headerName: "Puesto",
            field: "puesto",
        },
        {
            headerName: "Categoria",
            field: "categoria",
        },
        {
            headerName: "Descripcion",
            field: "descripcion",
            minWidth: 300,
        },
    ];
}

function NombreCompletoCell({ data }) {
    return (
        <div>
            <p
                className="mb-0"
                style={{ lineHeight: "2" }}
            >
                {data.nombre || "-"}
            </p>
            <p
                className="mb-0"
                style={{ lineHeight: "1" }}
            >
                {`${data.primerApellido || ""} ${
                    data.segundoApellido || ""
                }`}
            </p>
        </div>
    );
}

function getComputedMovimientos(movimientos) {
    if (!movimientos) return null;
    if (movimientos.length === 0) return [];

    const computed = movimientos.map((m) => {
        const { persona } = m.empleado;
        return {
            revisada: m.revisada,
            tipo: m.tipo?.descripcion || "-",
            numeroEmpleado:
                m.empleado.numeroEmpleado || "-",
            nombre: persona.nombre || "",
            primerApellido: persona.primerApellido || "",
            segundoApellido: persona.segundoApellido || "",
            rfc: persona.rfc || "-",
            curp: m.empleado.curp || "-",
            region: m.plaza?.centroTrabajo.serreg || "-",
            cct: m.plaza?.centroTrabajo?.claveCct || "-",
            cveFed: m.plaza?.puesto.claveFederalId || "-",
            puesto: m.plaza?.puesto.puestoId || "-",
            categoria: m.plaza?.puesto.categoriaId || "-",
            descripcion: m.descripcion || "-",
            monto: m.monto || "$0.00",
        };
    });
    return computed;
}
