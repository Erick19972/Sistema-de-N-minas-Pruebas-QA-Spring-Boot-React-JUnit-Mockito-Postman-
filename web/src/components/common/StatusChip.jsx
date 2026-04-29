import { Chip } from "@mui/material";
import { useEffect, useState } from "react";

export default function StatusChip({ status }) {
    let [statusObj, setStatusObj] = useState({
        color: null,
        label: null,
    });

    useEffect(() => {
        switch (status) {
            case "ERROR":
                setStatusObj({
                    color: "error",
                    label: "Error",
                });
                break;
            case "COMPLETED":
                setStatusObj({
                    color: "success",
                    label: "Completado",
                });
                break;
            case "PROCESSING":
                setStatusObj({
                    color: "warning",
                    label: "Procesando",
                });
                break;
            case "PRE_NOMINA":
                setStatusObj({
                    color: "info",
                    label: "Pre-Nómina",
                });
                break;
            case "ARCHIVADO":
                setStatusObj({
                    color: "default",
                    label: "Archivado",
                });
                break;
            case "VALIDACION":
                setStatusObj({
                    color: "success",
                    label: "Validación",
                });
                break;
            case null:
                setStatusObj({
                    color: "warning",
                    label: status,
                });
                break;
            default:
                setStatusObj({
                    color: "default",
                    label: status,
                });
                break;
        }
    }, [status]);
    return (
        <>
            {statusObj.color && (
                <Chip
                    color={statusObj.color || "default"}
                    label={statusObj.label || "(Sin Datos)"}
                />
            )}
        </>
    );
}
