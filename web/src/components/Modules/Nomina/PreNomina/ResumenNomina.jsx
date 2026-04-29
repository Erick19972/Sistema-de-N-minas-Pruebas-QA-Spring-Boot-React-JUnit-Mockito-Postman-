import { useState, useEffect } from "react";
import { Button, Form } from "react-bootstrap";
import DetallesNomina from "./DetallesNomina";
import ReciboTotalNomina from "./ReciboTotalNomina";
import AccionesPreNomina from "./AccionesPrenomina";
import SwitchFiltros from "../SwitchFiltros";
import DraggableModal from "@common/DraggableModal";

export default function ResumenNomina({
  data,
  exportarExcel,
  searchTerm,
  setSearchTerm,
  can,
  filtroNotas,
  setFiltroNotas,
  filtroIncidencias,
  setFiltroIncidencias,
  updateJobStatus,
  setShowModalConfirm,
  visibleRows,
  setVisibleRows,
  lote,
  handleModalOpen,
  isFiltroIncidenciaLocked,
  canViewIncidenciaButton,
}) {
  const [newStatus, setNewStatus] = useState(null);
  useEffect(() => {
    console.log("data", data);
  }, [data]);

  return (
    <div className="w-100">
      <div className="w-100 d-flex justify-content-between align-items-start">
        <DetallesNomina data={data} newStatus={newStatus} />
        <ReciboTotalNomina data={data} newStatus={newStatus} />
      </div>

      <div
        className={`d-flex w-100 justify-content-between align-items-start my-3`}
      >
        <div className="d-flex flex-column gap-4">
          <AccionesPreNomina
            exportarExcel={exportarExcel}
            can={can}
            detalleNomina={data}
            setNewStatus={setNewStatus}
            updateJobStatus={updateJobStatus}
            setShowModalConfirm={setShowModalConfirm}
          />
          <SwitchFiltros
            visibleRows={visibleRows}
            setVisibleRows={setVisibleRows}
            lote={lote}
          />
        </div>

        <FiltrosPreNomina
          filtroNotas={filtroNotas}
          setFiltroNotas={setFiltroNotas}
          filtroIncidencias={filtroIncidencias}
          setFiltroIncidencias={setFiltroIncidencias}
          searchTerm={searchTerm}
          setSearchTerm={setSearchTerm}
          handleModalOpen={handleModalOpen}
          isLocked={isFiltroIncidenciaLocked}
          canViewIncidenciaButton={canViewIncidenciaButton}
        />
      </div>
    </div>
  );
}

function FiltrosPreNomina({
  filtroNotas,
  setFiltroNotas,
  filtroIncidencias,
  setFiltroIncidencias,
  searchTerm,
  setSearchTerm,
  handleModalOpen,
  isLocked,
  canViewIncidenciaButton,
}) {
  return (
    <div className="d-flex align-items-center gap-2 flex-column w-40">
      <Form.Control
        type="text"
        placeholder="Buscar"
        value={searchTerm}
        onChange={(e) => {
          setSearchTerm(e.target.value);
        }}
        // className="w-40"
      />

      <Form.Select
        value={filtroNotas}
        onChange={(e) => {
          setFiltroNotas(e.target.value);
        }}
        disabled={isLocked}
      >
        <option value="todos">{"Mostrar Todos (Notas)"}</option>
        <option value="con-notas">{"Con Notas"}</option>
        <option value="sin-notas">{"Sin Notas"}</option>
      </Form.Select>

      <Form.Select
        value={filtroIncidencias}
        onChange={(e) => {
          setFiltroIncidencias(e.target.value);
        }}
        disabled={isLocked}
      >
        <option value="todos">{"Mostrar Todos (Incidencias)"}</option>
        <option value="con-incidencias">{"Con Incidencias"}</option>
        <option value="sin-incidencias">{"Sin Incidencias"}</option>
      </Form.Select>
      <br />
       {canViewIncidenciaButton && (
        <Button className="w-60" onClick={handleModalOpen}>
          Incidencia a Revisar
        </Button>
      )}
    </div>
  );
}
