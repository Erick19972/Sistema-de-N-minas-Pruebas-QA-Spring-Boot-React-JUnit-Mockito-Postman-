import StatusChip from "@common/StatusChip";
import { loadHook } from "@utils/lattice-design";
import { toMXN } from "@utils/main";
import {
  Button,
  OverlayTrigger,
  Popover,
  Table,
} from "react-bootstrap";
import { FaInfoCircle } from "react-icons/fa";

//Calcular Duración
const calculateDuration = (start, end) => {
  if (!start || !end) return "N/A";
  const startTime = new Date(start);
  const endTime = new Date(end);
  const diffMs = endTime - startTime;

  if (isNaN(diffMs) || diffMs < 0) return "N/A";

  const hours = Math.floor(diffMs / 3600000)
    .toString()
    .padStart(2, "0");
  const minutes = Math.floor((diffMs % 3600000) / 60000)
    .toString()
    .padStart(2, "0");
  const seconds = Math.floor((diffMs % 60000) / 1000)
    .toString()
    .padStart(2, "0");

  return `${hours}:${minutes}:${seconds}`;
};

export default function ReciboTotalNomina({
  data,
  newStatus,
}) {
  const [theme] = loadHook("useTheme");
  const jobStatus = data["job-status"] || {};

  const calcularTotales = (tipo) => {
    if (!data || !data.empleados) return 0;
    let total = 0;
    data.empleados.forEach((empleado) => {
      switch (tipo) {
        case "percepciones":
          total = total + empleado.totalPercepciones;
          break;
        case "deducciones":
          total = total + empleado.totalDeducciones;
          break;
        case "netos":
          total = total + empleado.totalNeto;
          break;
        default:
          break;
      }
    });
    return total;
  };

  const popover = (
    <Popover
      id="popover-job-details"
      className="shadow-lg shadow border-2 border-dark"
    >
      <Popover.Header as="h3">
        Detalles del Proceso
      </Popover.Header>
      <Popover.Body>
        <Table
          striped
          bordered
          hover
          size="sm"
        >
          <tbody>
            <tr>
              <td>
                <strong>Lotes Totales</strong>
              </td>
              <td>{jobStatus.totalBatches ?? "N/A"}</td>
            </tr>
            <tr>
              <td>
                <strong>Estatus</strong>
              </td>
              <td>
                {jobStatus.businessJobStatus ?? "N/A"}
              </td>
            </tr>
            <tr>
              <td>
                <strong>Registros Totales</strong>
              </td>
              <td>{jobStatus.totalRegistros ?? "N/A"}</td>
            </tr>
            <tr>
              <td>
                <strong>Correctos</strong>
              </td>
              <td>{jobStatus.totalOk ?? "N/A"}</td>
            </tr>
            <tr>
              <td>
                <strong>Errores</strong>
              </td>
              <td>{jobStatus.totalErrores ?? "N/A"}</td>
            </tr>
            <tr>
              <td>
                <strong>Inicio</strong>
              </td>
              <td>
                {jobStatus.startTime
                  ? new Date(
                      jobStatus.startTime
                    ).toLocaleString()
                  : "N/A"}
              </td>
            </tr>
            <tr>
              <td>
                <strong>Fin</strong>
              </td>
              <td>
                {jobStatus.endTime
                  ? new Date(
                      jobStatus.endTime
                    ).toLocaleString()
                  : "N/A"}
              </td>
            </tr>
            <tr>
              <td>
                <strong>Duración (HH:MM:SS)</strong>
              </td>
              <td>
                {calculateDuration(
                  jobStatus.startTime,
                  jobStatus.endTime
                )}
              </td>
            </tr>
          </tbody>
        </Table>
      </Popover.Body>
    </Popover>
  );

  return (
    <div
      style={{
        border: `2px solid var(--${theme})`,
      }}
      className={`p-3 rounded w-40 d-flex flex-column gap-2 shadow shadow-sm`}
    >
      <div className="w-100 d-flex justify-content-between align-items-center">
        <OverlayTrigger
          trigger="click"
          placement="left"
          overlay={popover}
          rootClose
        >
          <Button
            variant="outline-secondary"
            className="d-inline-flex align-items-center justify-content-center p-0 rounded-circle"
            style={{ width: 28, height: 28 }}
          >
            <FaInfoCircle size={16} />
          </Button>
        </OverlayTrigger>

        <div style={{ marginRight: "-10px" }}>
          <StatusChip
            status={
              newStatus
                ? newStatus
                : data["job-status"].businessJobStatus
            }
          />
        </div>
      </div>

      <div className="d-flex gap-3 align-items-end justify-content-between">
        <p className="m-0">
          {"Personal Estatal Seleccionado:"}
        </p>
        <p
          className="m-0"
          style={{
            fontSize: "1.2rem",
            fontWeight: 700,
          }}
        >
          {data.empleados ? data.empleados.length : 0}
        </p>
      </div>

      <div className="d-flex gap-3 align-items-end justify-content-between">
        <p className="m-0">{"Percepciones:"}</p>
        <p
          className="m-0"
          style={{
            fontSize: "1.2rem",
            fontWeight: 700,
            color: "green",
          }}
        >{`${toMXN(
          calcularTotales("percepciones"),
          true
        )}`}</p>
      </div>

      <div className="d-flex gap-3 align-items-end justify-content-between">
        <p className="m-0">{"Deducciones:"}</p>
        <p
          className="m-0 text-danger"
          style={{
            fontSize: "1.2rem",
            fontWeight: 700,
          }}
        >{`${toMXN(
          calcularTotales("deducciones"),
          true
        )}`}</p>
      </div>

      <div
        className="d-flex pt-3 gap-3 align-items-center justify-content-between"
        style={{
          borderTop: "1px solid black",
        }}
      >
        <p className="m-0">{"Neto:"}</p>
        <p
          className="m-0 text-primary"
          style={{
            fontSize: "1.2rem",
            fontWeight: 700,
          }}
        >{`${toMXN(calcularTotales("netos"), true)}`}</p>
      </div>
    </div>
  );
}
