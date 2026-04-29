import { AgGridReact } from "ag-grid-react";
import {
    AllCommunityModule,
    ModuleRegistry,
} from "ag-grid-community";
import { loadHook } from "@utils/lattice-design";
import { useRef } from "react";
import { Badge, Button } from "react-bootstrap";
import { formatFecha } from "@utils/main";
import { FaCircleInfo } from "react-icons/fa6";
import AccionesDocumento from "./AccionesDocumento";

ModuleRegistry.registerModules([AllCommunityModule]);

export default function TablaDocumentosVirtualizada({
    documentos,
    setCurrentDocumento,
    setShow,
    setShowFirmar,
    setShowModalNotas,
    setNotas,
    setUsuarioRechazo,
    puedeFirmar,
    isFirmante,
    searchTerm,
    searchKeys,
    filtro,
    can,
}) {
    const [usuario] = loadHook("useUsuario");
    const [theme] = loadHook("useTheme");

    const columnDefs = [
        {
            headerName: "Folio",
            field: "folio",
            width: 180,
            cellStyle: {
                justifyContent: "center",
                fontWeight: 700,
            },
            // pinned: "left",
        },
        {
            headerName: "Nombre",
            field: "nombreEmpleado",
            // cellRenderer: NombreCompleto,
            // flex: 1,
            // minWidth: 200,
        },
        {
            headerName: "Tramite",
            field: "nombreTramite",
            // flex: 1,
            // minWidth: 300,
        },
        {
            headerName: "Fecha de Carga",
            field: "fechaCarga",
            valueFormatter: ({ value }) =>
                formatFecha(value),
            getQuickFilterText: ({ value }) =>
                formatFecha(value),
            // flex: 1,
            // minWidth: 120,
        },
        {
            headerName: "Estado (Firmantes)",
            field: "firmantes",
            cellRenderer: FirmantesInfo,
            // flex: 1,
            // minWidth: 100,
        },
        {
            headerName: "Estado",
            field: "validado",
            // flex: 1,
            width: 130,
            cellStyle: {
                justifyContent: "start",
            },
            cellRenderer: ValidatedBadge,
            getQuickFilterText: ({ value }) =>
                getValidadoText(value),
        },
        {
            headerName: "Acciones",
            field: "acciones",
            // flex: 1,
            wrapText: true,
            autoHeight: true,
            cellStyle: {
                display: "flex",
                justifyContent: "end",
                lineHeight: 'unset', 
                whiteSpace: 'normal',
            },
            cellRenderer: ({ data }) => {
                return (
                    <AccionesDocumento
                        documento={data}
                        setCurrentDocumento={
                            setCurrentDocumento
                        }
                        setShow={setShow}
                        setShowFirmar={setShowFirmar}
                        setShowModalNotas={
                            setShowModalNotas
                        }
                        setNotas={setNotas}
                        setUsuarioRechazo={
                            setUsuarioRechazo
                        }
                        isFirmante={isFirmante(
                            usuario.rfc,
                            data.firmantes
                        )}
                        puedeFirmar={puedeFirmar(
                            usuario.rfc,
                            data.firmantes
                        )}
                        can = {can}
                    />
                );
            },
            pinned: "right",
        },
    ];

    const gridRef = useRef();
    const isExternalFilterPresent = () => filtro != "ALL";

    const doesExternalFilterPass = (node) => {
        return aplicarFiltro(filtro, node.data);
    };

    return (
        <div
            id="tabla-documentos"
            className="ag-theme-alpine"
            style={{
                height: "60vh",
                width: "100%",
                // marginTop: "1rem",
            }}
        >
            <style>{styles(theme)}</style>
            <AgGridReact
                ref={gridRef}
                rowData={documentos}
                columnDefs={columnDefs}
                rowHeight={60}
                defaultColDef={{
                    sortable: true,
                }}
                quickFilterText={searchTerm}
                isExternalFilterPresent={
                    isExternalFilterPresent
                }
                doesExternalFilterPass={
                    doesExternalFilterPass
                }
            />
        </div>
    );
}

const styles = (theme) => `
    #tabla-documentos .ag-cell {
        display: flex;
        align-items: center; /* vertical alignment */
    }
    
    #tabla-documentos .ellipsis-cell {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }

    /* Header background */
    #tabla-documentos.ag-theme-alpine .ag-header {
        background-color: var(--${theme}); /* Replace with your desired bg color */
    }

    /* Header text color */
    #tabla-documentos.ag-theme-alpine .ag-header-cell-label {
        color: white;
    }

    #tabla-documentos .ag-header-cell-resize {
    &:after {
        background-color: white;
        opacity: 0.3;
    }
`;

function ValidatedBadge({ value }) {
    return (
        <Badge
            style={{ fontSize: "0.8rem" }}
            bg={
                value
                    ? `success`
                    : value == false
                    ? "danger"
                    : "warning"
            }
        >
            {getValidadoText(value)}
        </Badge>
    );
}

function getValidadoText(validado) {
    return validado
        ? `Validado`
        : validado == false
        ? "Rechazado"
        : "Pendiente";
}

// function AccionesDocumento({ value }) {
//     return (
//         <div className="d-flex gap-2">
//             <Button
//                 className="py-1 px-2"
//                 style={{ fontSize: "0.8rem" }}
//             >
//                 {"Detalles"}
//             </Button>
//             <Button
//                 className="py-1 px-2"
//                 style={{ fontSize: "0.8rem" }}
//             >
//                 {"Ver Documento"}
//             </Button>
//             <Button
//                 className="py-1 px-2"
//                 style={{ fontSize: "0.8rem" }}
//             >
//                 {"Ver y Firmar"}
//             </Button>
//             <Button
//                 className="py-1 px-2"
//                 style={{ fontSize: "0.8rem" }}
//             >
//                 {"Ver Motivo Rechazo"}
//             </Button>
//         </div>
//     );
// }

function FirmantesInfo({ value }) {
    const total = value.length;
    const firmados = value.filter(
        (f) => f.status != "PENDING"
    ).length;
    return (
        <p
            // style={{ textAlign: "right" }}
            className="w-100 small mb-0"
        >
            <span className="me-1 text-primary">
                <FaCircleInfo />
            </span>
            <b>{firmados}</b>
            {" de "}
            <b>{total}</b>
            {" han firmado"}
        </p>
    );
}

function aplicarFiltro(filtro, data) {
    if (filtro != "ALL") {
        switch (filtro) {
            case "PENDING":
                return data.validado == null;
                break;
            case "VALIDATED":
                return data.validado;
                break;
            case "REJECTED":
                return data.validado == false;
                break;
            default:
                break;
        }
    } else {
        return true;
    }
}
