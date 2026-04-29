import { formatFechaHora } from "@utils/main";
import StatusChip from "@common/StatusChip";

export default function DetallesNomina({
  data,
  newStatus,
}) {
  return (
    <div>
      {/* Titulo y estado de la nómina */}
      <div className="d-flex flex-column gap-2 align-items-start mb-2 w-90">
        <h2 className="m-0">
          {data["job-status"].descripcion}
        </h2>
        {/* <StatusChip
          status={
            newStatus
              ? newStatus
              : data["job-status"].businessJobStatus
          }
        /> */}
      </div>

      {/* Detalles de la nómina */}
      <p>
        <span>{"Tipo de Nómina: "}</span>
        <b>{data["job-status"].tipoNomina}</b>
      </p>
      <p>
        <span>{"Tabulador: "}</span>
        <b>{data["job-status"].tabuladorDescripcion}</b>
      </p>
      <p>
        <span>{"Número de Quincena: "}</span>
        <b>{data["job-status"].numeroQuincena}</b>
      </p>
      <div>
        <p>
          <span>{"Fecha de Inicio: "}</span>
          <b>
            {data["job-status"].startTime &&
              formatFechaHora(data["job-status"].startTime)}
          </b>
        </p>
        <p>
          <span>{"Fecha Completado: "}</span>
          <b>
            {data["job-status"].endTime &&
              formatFechaHora(data["job-status"].endTime)}
          </b>
        </p>
      </div>
    </div>
  );
}
