import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { Button } from "react-bootstrap";
import { loadHook } from "@utils/lattice-design";
import { useEffect, useRef, useState } from "react";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaReintegrosVirtual({
    rowData,
    quickFilterText,
    showSelected,
    onLoteChange,
    setFilteredCount,
}) {
    const [columnDefs, setColumnDefs] = useState([]);
    const [theme] = loadHook("useTheme");

    useEffect(() => {
        let theads = Object.keys(rowData[0]);
        theads = theads.map((th) => ({
            headerName: capFirst(th),
            field: th,
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        }));
        setColumnDefs(theads)
    }, []);

    const gridRef = useRef();

    return (
        <div
            className="ag-theme-alpine"
            style={{
                minHeight: "35vh",
                height: "35vh",
                width: "100%",
                // marginTop: "1rem",
            }}
        >
            <style>{styles(theme)}</style>
            <AgGridReact
                ref={gridRef}
                rowData={rowData}
                columnDefs={columnDefs}
                rowHeight={60}
                defaultColDef={{
                    sortable: true,
                }}
                // quickFilterText={quickFilterText}
            />
        </div>
    );
}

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
`;

function capFirst(str) {
    return str.charAt(0).toUpperCase() + str.slice(1);
}
