import { loadHook } from "@utils/lattice-design";
import { useEffect, useRef } from "react";
import LoaderFullWidth from "@common/LoaderFullWidth";
import { formatID, haystackSearch } from "@utils/main";
import { formatFechaHora } from "@utils/main";
import "../../../../assets/css/TableContainer.css";
import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { parseISO, differenceInSeconds } from "date-fns";
import StatusChip from "@common/StatusChip";
import { useNavigate } from "react-router-dom";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaRegistros({
    searchTerm,
    registros,
    filtros,
    visibleRows,
    lote,
    onLoteChange,
    isReportView,
}) {
    const [theme] = loadHook("useTheme");
    const gridRef = useRef();
    const columnDefs = columnDefinitions(isReportView);

    useEffect(() => {
        console.log(registros);
    }, [registros]);

    const isExternalFilterPresent = () =>
        visibleRows.selected != true ||
        visibleRows.unselected != true ||
        filtros.periodo != "todos" ||
        filtros.businessStatus != "TODOS";

    const doesExternalFilterPass = (node) => {
        const isRowSelected = node.isSelected();
        const passesFilters = validateFilters(
            node,
            isRowSelected,
            visibleRows,
            filtros
        );

        return passesFilters;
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

    const onGridReady = (params) => {
        if (!lote || !lote.seleccionados) return;

        params.api.forEachNode((node) => {
            if (
                lote.seleccionados.includes(node.rowIndex)
            ) {
                node.setSelected(true, false, true);
            }
        });
        handleSelectionChanged();
    };

    return (
        <div>
            <div
                id="TablaRegistros"
                style={{
                    height: `${
                        registros ? "75vh" : "35vh"
                    }`,
                    width: "100%",
                }}
            >
                <style>{styles(theme)}</style>
                {!registros && (
                    <div className="w-100 h-100 py-5">
                        <LoaderFullWidth msg="Cargando registros..." />
                    </div>
                )}
                {registros && (
                    <AgGridReact
                        ref={gridRef}
                        rowData={registros}
                        localeText={AG_GRID_LOCALE_ES}
                        columnDefs={columnDefs}
                        rowHeight={80}
                        defaultColDef={{
                            sortable: true,
                            filter: true,
                            cellStyle: {
                                display: "flex",
                                alignItems: "center",
                            },
                        }}
                        quickFilterText={searchTerm}
                        autoSizeStrategy={{
                            type: "fitCellContents",
                        }}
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
                        onSelectionChanged={
                            handleSelectionChanged
                        }
                        onGridReady={onGridReady}
                    />
                )}
            </div>
        </div>
    );
}

const columnDefinitions = (isReportView) => [
    {
        headerName: "ID",
        field: "jobId",
        cellRenderer: ({ data }) => <IDCell data={data} isReportView={isReportView}/>,
    },
    { headerName: "Periodo", field: "numeroQuincena" },
    { headerName: "Descripción", field: "descripcion" },
    {
        headerName: "Fecha Inicio",
        valueGetter: ({ data }) =>
            data.startTime
                ? formatFechaHora(data.startTime)
                : "--",
        getQuickFilterText: ({ data }) =>
            data.startTime
                ? formatFechaHora(data.startTime)
                : "--",
    },
    {
        headerName: "Duración",
        field: "duration",
        valueFormatter: ({ data }) =>
            data.status == "COMPLETED"
                ? getDuration(data.startTime, data.endTime)
                : "En Proceso",
    },
    { headerName: "Lotes", field: "totalBatches" },
    { headerName: "Tabulador", field: "tabuladorDescripcion" },
    {
        headerName: "Estado",
        field: "businessJobStatus",
        cellRenderer: ({ data }) => (
            <StatusInfo
                businessJobStatus={data.businessJobStatus}
                status={data.status}
            />
        ),
        cellStyle: {
            justifyContent: "center",
            paddingTop: "0.8rem",
            // width: "20rem",
        },
        width: 300,
    },
];

const styles = (theme) => `
    #TablaRegistros .ag-cell {
        display: flex;
        align-items: center; /* vertical alignment */
    }

    /* Header background */
    #TablaRegistros .ag-header {
        background-color: var(--${theme}); /* Replace with your desired bg color */
    }

    /* Header text color */
    #TablaRegistros .ag-header-cell-label {
        color: white;
    }

    #TablaRegistros .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }

    #TablaRegistros .ag-icon-filter {
        color: white !important;
    }

    #TablaRegistros .ag-icon-menu-alt {
        color: white !important;
    }
`;

function formatObjectDate(reg) {
    return {
        ...reg,
        startTime: reg.startTime
            ? formatFechaHora(reg.startTime)
            : null,
    };
}

function sortByStartTime(a, b) {
    const dateA = a.startTime
        ? new Date(a.startTime)
        : new Date(0);
    const dateB = b.startTime
        ? new Date(b.startTime)
        : new Date(0);
    return dateB - dateA;
}

function getDuration(startIso, endIso) {
    // Parse ISO strings to Date objects
    const startDate = parseISO(startIso);
    const endDate = parseISO(endIso);

    // Calculate difference in seconds
    const secondsDiff = differenceInSeconds(
        endDate,
        startDate
    );

    // Ensure non-negative (handle if end is before start)
    const absSeconds = Math.abs(secondsDiff);

    // Format minutes and seconds
    const minutes = Math.floor(absSeconds / 60)
        .toString()
        .padStart(2, "0");
    const seconds = (absSeconds % 60)
        .toString()
        .padStart(2, "0");

    return `${minutes}:${seconds} mins.`;
}

function IDCell({ data, isReportView }) {
    const navigate = useNavigate();

    function gotoRegistro(jobId) {
        navigate("/nomina/pre-nomina", {
            state: { jobId },
        });
    }
    const isClickable = data.status == "COMPLETED" && !isReportView;
    return (
        <span
            className={`fs-9 ${
                isClickable
                    ? "text-primary"
                    : ""
            }`}
            style={{
                width: "8rem",
                textDecoration:
                   isClickable
                        ? "underline"
                        : "none",
                cursor:
                    isClickable
                        ? "pointer"
                        : "default",
            }}
            onClick={() => isClickable ? gotoRegistro(data.jobId) : null}
        >
            {formatID(data.jobId)}
        </span>
    );
}

function StatusInfo({ businessJobStatus, status }) {
    return (
        <div className="d-flex flex-column gap-0 align-items-center justify-content-center">
            <StatusChip status={businessJobStatus} />
            <StatusText status={status} />
        </div>
    );
}

function StatusText({ status }) {
    const statusInfo = {
        COMPLETED: {
            color: "success",
            text: "Completado",
        },
        PROCESSING: {
            color: "primary",
            text: "Procesando",
        },
        PENDING: {
            color: "warning",
            text: "Pendiente",
        },
        ERROR: {
            color: "danger",
            text: "Error",
        },
    };
    return (
        <p className={`m-0 fs-8`}>
            {"("}
            <span
                className={`text-${statusInfo[status].color}`}
            >{`${statusInfo[status].text}`}</span>
            {")"}
        </p>
    );
}

function validateFilters(
    node,
    isRowSelected,
    visibleRows,
    filtros
) {
    // Filtros
    const { selected: s, unselected: u } = visibleRows;
    const { periodo: fP, businessStatus: fBS } = filtros;

    // Registro
    const r = {
        s: isRowSelected,
        u: !isRowSelected,
    };
    const { numeroQuincena: rP, businessJobStatus: rBS } =
        node.data;

    // Validación
    // Simplified filter logic
    const matchPeriodo = fP === "todos" || `${rP}` === fP;
    const matchStatus =
        fBS === "TODOS"
            ? true
            : fBS === "NULO"
            ? rBS === null
            : rBS === fBS;

    if (s && u) {
        return matchPeriodo && matchStatus;
    } else if (s && !u) {
        return matchPeriodo && matchStatus && r.s;
    } else if (u && !s) {
        return matchPeriodo && matchStatus && r.u;
    }

    // if (s && u) {
    //     if (fP != "todos" && fBS == "TODOS") {
    //         return `${rP}` == fP;
    //     } else if (fP == "todos" && fBS != "TODOS") {
    //         return rBS == fBS;
    //     } else if (fP != "todos" && fBS != "TODOS") {
    //         return `${rP}` == fP && rBS == fBS;
    //     }
    // } else if (s && !u) {
    //     if (fP != "todos" && fBS == "TODOS") {
    //         return `${rP}` == fP && r.s;
    //     } else if (fP == "todos" && fBS != "TODOS") {
    //         return rBS == fBS && r.s;
    //     } else if (fP != "todos" && fBS != "TODOS") {
    //         return `${rP}` == fP && rBS == fBS && r.s;
    //     }
    // } else if (u && !s) {
    //     if (fP != "todos" && fBS == "TODOS") {
    //         return `${rP}` == fP && r.u;
    //     } else if (fP == "todos" && fBS != "TODOS") {
    //         return rBS == fBS && r.u;
    //     } else if (fP != "todos" && fBS != "TODOS") {
    //         return `${rP}` == fP && rBS == fBS && r.u;
    //     }
    // }
}
