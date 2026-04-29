import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { loadHook } from "@utils/lattice-design";
import { useRef } from "react";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaEmpleadosVirtualizada({
    empleados,
    quickFilterText,
    visibleRows,
    onLoteChange,
    loteState,
    onFilterCountChange,
    setTotalResults,
}) {
    const [theme] = loadHook("useTheme");
    const columnDefs = columnDefinitions();

    const gridRef = useRef();

    const isExternalFilterPresent = () =>
        visibleRows.selected != true ||
        visibleRows.unselected != true;

    const doesExternalFilterPass = (node) => {
        const isRowSelected = node.isSelected();
        // console.log(node);

        return visibleRows.selected
            ? isRowSelected
            : !isRowSelected;
    };

    const handleSelectionChanged = () => {
        const selectedIndexes = [];
        const unselectedIndexes = [];

        gridRef.current.api.forEachNode((node, index) => {
            if (node.isSelected()) {
                selectedIndexes.push(index);
            } else {
                unselectedIndexes.push(index);
            }
        });

        // Send both indexes to parent
        onLoteChange(selectedIndexes, unselectedIndexes);
    };

    const onFilterChanged = () => {
        if (
            gridRef.current &&
            gridRef.current.api &&
            onFilterCountChange
        ) {
            const count =
                gridRef.current.api.getDisplayedRowCount();
            onFilterCountChange(count);
        }

        // Update total results when quick filter changes
        if (
            gridRef.current &&
            gridRef.current.api &&
            setTotalResults
        ) {
            const filteredCount =
                gridRef.current.api.getDisplayedRowCount();
            setTotalResults(filteredCount);
        }
    };

    const onGridReady = (params) => {
        if (!loteState || !loteState.seleccionados) return;

        params.api.forEachNode((node) => {
            if (
                loteState.seleccionados.includes(
                    node.rowIndex
                )
            ) {
                node.setSelected(true, false, true);
            }
        });
        setTotalResults(params.api.getDisplayedRowCount());
        onFilterChanged();
    };

    return (
        <div
            id="TablaEmpleadosVirtualizada"
            className="ag-theme-alpine"
            style={{
                height: "75vh",
                width: "100%",
                // marginTop: "1rem",
            }}
        >
            <style>{styles(theme)}</style>
            <AgGridReact
                ref={gridRef}
                rowData={empleados}
                localeText={AG_GRID_LOCALE_ES}
                columnDefs={columnDefs}
                rowHeight={60}
                // getRowId={({ data }) =>
                //     `${data.idRegistroEmpleado}-${data.numeroEmpleado}-${data.rfc}-${data.curp}`
                // }
                defaultColDef={{
                    sortable: true,
                    filter: true,
                }}
                quickFilterText={quickFilterText}
                rowSelection={{
                    mode: "multiRow",
                    checkboxes: true,
                    headerCheckbox: true,
                    enableClickSelection: false, // Replaces suppressRowClickSelection
                    selectAll: "filtered",
                }}
                selectionColumnDef={{
                    pinned: "left",
                }}
                isExternalFilterPresent={
                    isExternalFilterPresent
                }
                doesExternalFilterPass={
                    doesExternalFilterPass
                }
                onSelectionChanged={handleSelectionChanged}
                onGridReady={onGridReady}
                // onFilterChanged={updateFilteredCount}
                // onModelUpdated={updateFilteredCount}
                onFilterChanged={onFilterChanged}
            />
        </div>
    );
}

const columnDefinitions = () => [
    {
        headerName: "Empleado",
        field: "numeroEmpleado",
        width: 100,
        cellStyle: {
            justifyContent: "center",
            fontWeight: 700,
        },
        pinned: "left",
    },
    {
        headerName: "Nombre Completo",
        field: "nombre",
        getQuickFilterText: ({ value, data }) => {
            return value
                ? `${value} ${data.primerApellido} ${data.segundoApellido}`
                : "";
        },
        cellRenderer: NombreCompleto,
        flex: 1,
        minWidth: 220,
    },
    {
        headerName: "RFC",
        field: "rfc",
        flex: 1,
        minWidth: 180,
    },
    {
        headerName: "CURP",
        field: "curp",
        flex: 1,
        minWidth: 220,
    },
    {
        headerName: "Centro de Trabajo",
        field: "claveCct",
        flex: 1,
        minWidth: 140, // fixed width
    },
    {
        headerName: "Clave Federal",
        field: "claveFederal",
        flex: 1,
        minWidth: 120,
    },
    {
        headerName: "Región",
        field: "region",
        flex: 1,
        minWidth: 130,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Puesto",
        field: "puesto",
        flex: 1,
        minWidth: 120,
    },
    {
        headerName: "Horas",
        field: "horas",
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Tipo Nomina",
        field: "tipoNomina",
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Categoria",
        field: "categoria",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Región CCT",
        field: "centroTrabajoRegion",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Clave Zona",
        field: "claveZona",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Zona Escolar",
        field: "zonaEscolar",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Modelo",
        field: "modeloNombre",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 150,
    },
    {
        headerName: "Tipo Modelo",
        field: "tipoModelo",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 150,
    },
    {
        headerName: "Modelo Sub Nombre",
        field: "modeloSubNombre",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 150,
    },
    {
        headerName: "Código de Pago",
        field: "codigoPago",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Unidad",
        field: "unidad",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Sub Unidad",
        field: "subUnidad",
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Actividad",
        field: "actividad",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Componente",
        field: "componente",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Objetivo",
        field: "objetivo",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Programa",
        field: "programa",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Sub Programa",
        field: "subPrograma",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Proyecto",
        field: "proyecto",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 120,
        cellStyle: { justifyContent: "center" },
    },
    {
        headerName: "Unid",
        field: "unid",
        cellRenderer: nonNullDataCell,
        flex: 1,
        minWidth: 100,
        cellStyle: { justifyContent: "center" },
    },
];

const styles = (theme) => `
    .ag-cell {
        display: flex;
        align-items: center; /* vertical alignment */
    }

    .ag-cell:has(.nombreCompleto) {
        line-height: 2; /* your desired line height */
    }
    
    .ellipsis-cell {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }

    /* Header background */
    .ag-theme-alpine .ag-header {
        background-color: var(--${theme}); /* Replace with your desired bg color */
    }

    /* Header text color */
    .ag-theme-alpine .ag-header-cell-label {
        color: white;
    }

    .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }

    #TablaEmpleadosVirtualizada .ag-icon-filter {
        color: white !important;
    }

    #TablaEmpleadosVirtualizada .ag-icon-menu-alt {
        color: white !important;
    }
`;

const NombreCompleto = ({ data: empleado }) => {
    return (
        <div className="nombreCompleto">
            <p className="m-0">{`${empleado.nombre}`}</p>
            <p className="m-0">
                {`${empleado.primerApellido} ${empleado.segundoApellido}`}
            </p>
        </div>
    );
};

const nonNullDataCell = ({ value }) => {
    return (
        <p
            className={`mb-0 ${
                value
                    ? ""
                    : "text-muted-strong fs-8 text-center"
            }`}
        >
            {/* {value ? value : "--"} */}
            {value ? value : "(sin datos)"}
        </p>
    );
};
