import Acciones from "./Acciones";
import TablaRegistros from "./TablaRegistros";
import { useState } from "react";
import { useEffect } from "react";
import nominaControllerService from "@services/nominas/nominaController.service";
import Card from "@utilitiesComponents/card/Card";

export default function Registros({
  title = "Registros",
  hideEstatusFilter = false,
  showReportButton = false,
  onReportButtonClick = () => {},
  onSelectionChange = () => {},
  defaultBusinessStatus = "TODOS",
}) {
  const [registros, setRegistros] = useState(null);
  const [searchTerm, setSearchTerm] = useState("");
  const [filtros, setFiltros] = useState({
    periodo: "todos",
    businessStatus: defaultBusinessStatus,
  });
  const [visibleRows, setVisibleRows] = useState({
    selected: true,
    unselected: true,
  });
  const [lote, setLote] = useState({
    seleccionados: [],
    omitidos: [],
  });
  useEffect(() => {
    fetchRegistros();
  }, []);

  const fetchRegistros = async () => {
    setRegistros(null);
    nominaControllerService.getNominaJob().then((jobsResp) => {
      console.log(jobsResp);
      const sortedJobs = jobsResp.content.sort((a, b) => sortByStartTime(a, b));
      setRegistros(sortedJobs);
    });
  };

  const updateLote = (selectedIndexes, unselectedIndexes) => {
    setLote({
      seleccionados: selectedIndexes,
      omitidos: unselectedIndexes,
    });
    if (registros) {
      const selectedRecords = registros.filter((_, idx) =>
        selectedIndexes.includes(idx)
      );
      onSelectionChange(selectedRecords);
    }
  };

  return (
    <Card title={title}>
      <Acciones
        searchTerm={searchTerm}
        setSearchTerm={setSearchTerm}
        filtros={filtros}
        setFiltros={setFiltros}
        fetchRegistros={fetchRegistros}
        visibleRows={visibleRows}
        setVisibleRows={setVisibleRows}
        lote={lote}
        registros={registros}
        setLote={setLote}
        hideEstatusFilter={hideEstatusFilter}
        showReportButton={showReportButton}
        onReportButtonClick={onReportButtonClick}
      />

      <TablaRegistros
        registros={registros}
        searchTerm={searchTerm}
        filtros={filtros}
        visibleRows={visibleRows}
        lote={lote}
        onLoteChange={updateLote}
        isReportView={showReportButton}
      />
    </Card>
  );
}

function sortByStartTime(a, b) {
  const dateA = a.startTime ? new Date(a.startTime) : new Date(0);
  const dateB = b.startTime ? new Date(b.startTime) : new Date(0);
  return dateB - dateA;
}
