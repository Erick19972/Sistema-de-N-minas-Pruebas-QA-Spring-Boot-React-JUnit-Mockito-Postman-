import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { AG_GRID_LOCALE_ES } from "@ag-grid-community/locale";
import { Button, Form } from "react-bootstrap";
import { useEffect, useMemo, useRef } from "react";
import { toMXN } from "@utils/main";
import { useNavigate } from "react-router-dom"; // Importa useNavigate

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaJobs({
    empleados,
    searchTerm,
    onFolioChange = () => {},
    onAsignarFolio,
    folios = {},
}) {
    const gridContext = useMemo(
        () => ({
            folios,
            onFolioChange,
            onAsignarFolio,
        }),
        [folios, onFolioChange, onAsignarFolio]
    );
    const gridRef = useRef();

    useEffect(() => {
        console.log("Object Structure [0]", empleados[0]);
    }, []);

    const columnDefs = useMemo(() => {
        return getColumnDefs();
    }, []);

    return (
        <div style={{ height: "75vh", width: "100%" }}>
            <AgGridReact
                ref={gridRef}
                rowData={empleados}
                localeText={AG_GRID_LOCALE_ES}
                columnDefs={columnDefs}
                context={gridContext}
                rowHeight={60}
                defaultColDef={{
                    sortable: true,
                    filter: true,
                    cellStyle: {
                        display: "flex",
                        alignItems: "center",
                    },
                    // getQuickFilterText: () => "",
                }}
                quickFilterText={searchTerm}
            />
        </div>
    );
}

const getColumnDefs = () => {
    return [
        {
            headerName: "Num. Emp.",
            field: "numeroEmpleado",
            width: 130,
            // pinned: "left",
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Nombre Completo",
            field: "nombre",
            cellRenderer: NombreCompleto,
            flex: 1,
            minWidth: 220,
            getQuickFilterText: ({ value, data }) =>
                `${value} ${data.primerApellido} ${data.segundoApellido}` ||
                "",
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
            headerName: "Clave Federal",
            field: "descClaveFederal",
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Puesto",
            field: "descPuesto",
            flex: 1,
            minWidth: 120,
        },
        {
            headerName: "Categoría",
            field: "descCategoria",
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Neto",
            field: "totalNeto",
            cellRenderer: ({ value }) => (
                <b>{toMXN(value)}</b>
            ),
            flex: 1,
            minWidth: 120,
            cellStyle: {
                justifyContent: "flex-end",
            },
            getQuickFilterText: ({ value }) =>
                toMXN(value) || "",
        },
        {
            headerName: "Folio Cheque",
            cellRenderer: FolioChequeCell,
            minWidth: 280,
            sortable: false,
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Estatus",
            field: "status",
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Banco",
            field: "banco",
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        },
        {
            headerName: "Número de cuenta",
            field: "numeroCuenta",
            flex: 1,
            minWidth: 120,
            cellStyle: { justifyContent: "center" },
        },
    ];
};

const NombreCompleto = ({ data: empleado }) => {
    return (
        <div className="nombreCompleto">
            <p
                className="mb-2"
                style={{ lineHeight: "1" }}
            >{`${empleado.nombre}`}</p>
            <p
                className="m-0"
                style={{ lineHeight: "1" }}
            >
                {`${empleado.primerApellido} ${empleado.segundoApellido}`}
            </p>
        </div>
    );
};

const FolioChequeCell = (props) => {
    const { data, context } = props;
    const { folios, onFolioChange, onAsignarFolio } =
        context;
    const navigate = useNavigate();

    const handleNavigate = (folio) => {
        navigate(
            "/pagos/cheques/reasignacion-cancelacion",
            { state: { folioCheque: folio } }
        );
    };

    if (data.cheque) {
        return (
            <a
                href=""
                onClick={() => handleNavigate(data.cheque)}
                style={{
                    color: "black",
                    textDecoration: "underline",
                }}
            >
                {data.cheque}
            </a>
        );
    }

    // Si no hay cheque, muestra el input para asignarlo
    return (
        <div className="d-flex align-items-center">
            <Form.Control
                type="text"
                size="sm"
                placeholder="Folio..."
                value={folios[data.numeroEmpleado] || ""}
                onClick={(e) => e.stopPropagation()}
                onChange={(e) =>
                    onFolioChange(
                        data.numeroEmpleado,
                        e.target.value
                    )
                }
            />
            <Button
                variant="primary"
                size="sm"
                className="ms-2"
                onClick={() => onAsignarFolio(data)}
            >
                Asignar
            </Button>
        </div>
    );
};
