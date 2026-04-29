import { formatFechaHora } from "@utils/main";
import { parseISO } from "date-fns";
import { differenceInSeconds } from "date-fns";
import StatusChip from "@common/StatusChip";
import { formatID } from "@utils/main";
import { useNavigate } from "react-router-dom";

export default function RegistroRow({
    registro,
    // setCurrentView,
    // setCurrentLote,
}) {
    const navigate = useNavigate();

    function gotoRegistro(jobId) {
        navigate("/nomina/pre-nomina", {
            state: { jobId },
        });
    }

    const duracion =
        registro.status == "COMPLETED"
            ? getDuration(
                  registro.startTime,
                  registro.endTime
              )
            : "En Proceso";

    return (
        <>
            {registro && (
                <tr>
                    <td
                        className={`fs-9 ${
                            registro.status == "COMPLETED"
                                ? "text-primary"
                                : ""
                        }`}
                        style={{
                            width: "8rem",
                            textDecoration:
                                registro.status !=
                                "COMPLETED"
                                    ? "none"
                                    : "underline",
                            cursor:
                                registro.status !=
                                "COMPLETED"
                                    ? "default"
                                    : "pointer",
                        }}
                        onClick={() =>
                            gotoRegistro(registro.jobId)
                        }
                    >
                        {formatID(registro.jobId)}
                    </td>
                    <td>{registro.numeroQuincena}</td>
                    <td>{registro.descripcion}</td>
                    <td>
                        {registro.startTime &&
                            formatFechaHora(
                                registro.startTime
                            )}
                    </td>
                    <td>{duracion}</td>
                    <td className="text-center">
                        {registro.totalBatches}
                    </td>
                    <td
                        className="px-3"
                        style={{ textAlign: "center" }}
                    >
                        <div className="d-flex flex-column gap-1 align-items-center justify-content-center">
                            <StatusChip
                                status={
                                    registro.businessJobStatus
                                }
                            />
                            <StatusText
                                status={registro.status}
                            />
                        </div>
                    </td>
                </tr>
            )}
        </>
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
