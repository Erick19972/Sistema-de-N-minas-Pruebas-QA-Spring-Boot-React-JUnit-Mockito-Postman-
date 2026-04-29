import TableContainer from "@common/TableContainer";
import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";
import nominaControllerService from "@services/nominas/nominaController.service";
import { Button } from "react-bootstrap";
import { Chip } from "@mui/material";
import { formatFecha, formatFechaHora } from "@utils/main";

const AsignarCheques = () => {
  const [jobs, setJobs] = useState([]);
  const [isLoading, setIsLoading] = loadState("useLoader");
  const navigate = useNavigate();

  useEffect(() => {
    const fetchJobs = async () => {
      setIsLoading(true);
      try {
        const response = await nominaControllerService.getNominaJob();
        const jobsData = response.content || [];
        let completedJobs = jobsData.filter(
          (job) => job.status === "COMPLETED"
        );
        completedJobs = completedJobs.sort((a, b) => new Date(b.startTime) - new Date(a.startTime));
        setJobs(completedJobs);
        console.log(completedJobs);
      } catch (error) {
        console.error("Error en la carga de jobs", error);
        setJobs([]);
      } finally {
        setIsLoading(false);
      }
    };
    fetchJobs();
  }, []);

  return (
    <TableContainer
      title="Buscar Nómina"
      tableHeads={[
        "ID",
        "Descripción",
        "Periodo",
        "Estado",
        "Fecha de inicio",
        "Acciones",
      ]}
    >
      {isLoading ? (
        <tr>
          <td colSpan={11} className="text-center py-5">
            <span className="visually-hidden">Cargando...</span>
          </td>
        </tr>
      ) : jobs.length > 0 ? (
        jobs.map((job) => (
          <tr key={job.jobId}>
            <td className="text-center">{job.jobId}</td>
            <td className="text-center">{job.descripcion}</td>
            <td className="text-center">{job.numeroQuincena}</td>
            <td className="text-center">
              <Chip
                label={
                  job.status === "COMPLETED" ? "Completado" : "En Progreso"
                }
                color={job.status === "COMPLETED" ? "success" : "default"}
              />
            </td>
            <td className="text-center">{formatFecha(job.startTime)}</td>
            <td className="text-center">
              <Button
                variant="primary"
                size="sm"
                onClick={() => navigate(`/pagos/cheques/asignar-cheques/${job.jobId}`)}
              >
                Detalle
              </Button>
            </td>
          </tr>
        ))
      ) : (
        <tr>
          <td colSpan={11} className="text-center text-muted py-5">
            No se encontraron registros.
          </td>
        </tr>
      )}
    </TableContainer>
  );
};

export default AsignarCheques;
