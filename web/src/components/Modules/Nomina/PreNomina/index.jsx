import Card from "@utilitiesComponents/card/Card";
import { useEffect, useState } from "react";
import { loadHook as loadState } from "@utils/lattice-design";
import { twoDecimalsFloat } from "@utils/main";
import ModalNominaEmpleado from "./ModalNominaEmpleado";
import TablaLotesEmpleadosVirtualizada from "../TablaLotesEmpleadosVirtualizada";
import * as XLSX from "xlsx";
import ModalConcepto from "./ModalConcepto";
import LoaderFullWidth from "@common/LoaderFullWidth";
import ModalNotas from "./ModalNotas";
import { PANTALLAS } from "@utils/constantes-sistema/pantallas";
import { usePermissionScreens } from "@hooks/usePermissionScreens";
import { useLocation, useNavigate } from "react-router-dom";
import ResumenNomina from "./ResumenNomina";
import { Modal, Button } from "react-bootstrap";
import ModalConfirmarRecalculo from "./ModalConfirmarRecalculo";
import prenominaService from "@services/nominas/prenomina";
import DraggableModal from "@common/DraggableModal";
import { usePermission } from "@hooks/usePermission";
import TablaIncidencias from "./TablaIncidencias";
import { exportarExcel } from "@utils/nomina";

export default function PreNomina() {
  const [brandTheme] = loadState("useTheme");
  const location = useLocation();
  const jobId = location.state?.jobId;
  const navigate = useNavigate();
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [detalleNomina, setDetalleNomina] = useState(null);
  const [nominaEmpleado, setNominaEmpleado] =
    useState(null);
  const [showModal, setShowModal] = useState(false);
  const [searchTerm, setSearchTerm] = useState("");
  const [conceptoID, setConceptoID] = useState(null);
  const [showModalConcepto, setShowModalConcepto] =
    useState(false);
  const [monto, setMonto] = useState(null);
  const [showModalNotas, setShowModalNotas] =
    useState(null);
  const [currentEmpleadoID, setCurrentEmpleadoID] =
    useState(null);
  const [currentNumEmpleado, setCurrentNumEmpleado] =
    useState(null);
  const [movimientos, setMovimientos] = useState([]);
  const [currentJobID, setCurrentJobID] = useState(null);
  const [filtroNotas, setFiltroNotas] = useState("todos");
  const [filtroIncidencias, setFiltroIncidencias] =
    useState("todos");
  const [showModalConfirm, setShowModalConfirm] =
    useState(false);
  const [currentLote, setCurrentLote] = useState({
    seleccionados: [],
    omitidos: [],
  });
  const [visibleRows, setVisibleRows] = useState({
    selected: true,
    unselected: true,
  });
  const [selectedPeriodo, setSelectedPeriodo] =
    useState(null);

  const { can } = usePermission();
  const canViewIncidenciaButton = can(
    "Incidencia a Revisar"
  );
  // usePermissionScreens(PANTALLAS.APLICAR_CALCULO);
  usePermissionScreens(PANTALLAS.PRE_NOMINA);
  const isEnValidacion =
    detalleNomina?.["job-status"]?.businessJobStatus ===
    "VALIDACION";
  const tienePermisoIncidencia = can("Ver con Incidencia");
  const isFiltroIncidenciaLocked =
    isEnValidacion && tienePermisoIncidencia;

  useEffect(() => {
    const isEnValidacion =
      detalleNomina?.["job-status"]?.businessJobStatus ===
      "VALIDACION";
    const tienePermisoIncidencia = can(
      "Ver con Incidencia"
    );
    if (isEnValidacion && tienePermisoIncidencia) {
      setFiltroIncidencias("con-incidencias");
    }
  }, [detalleNomina, can]);

  useEffect(() => {
    if (!jobId) {
      navigate("sin-datos");
    }
    if (jobId) {
      prenominaService.getJob(jobId).then((jobResp) => {
        // console.log("jobResp", JSON.parse(jobResp) || null);
        setDetalleNomina(jobResp);

        // Promise.all([
        //   prenominaService.getPrenominaConceptos(jobId),
        //   prenominaService.getPrenominaTotales(jobId),
        // ]).then(([conceptosResp, totalesResp]) => {
        //   console.log("conceptosResp", conceptosResp);
        //   console.log("totalesResp", totalesResp);
        // });
      });
    }
  }, [jobId]);

  // useEffect(() => {
  //     if (detalleNomina) {
  //         fetchMovimientos();
  //     }
  // }, [detalleNomina]);

  const handleExportarExcel = () => {
    // console.log(currentLote);
    exportarExcel(detalleNomina, currentLote);
  };

  function updateJobStatus(jobId, status) {
    console.log(jobId, status);
    setDetalleNomina((prevDetalle) => ({
      ...prevDetalle,
      "job-status": {
        ...prevDetalle["job-status"],
        businessJobStatus: status,
      },
    }));
  }

  const updateLote = (
    selectedIndexes,
    unselectedIndexes
  ) => {
    setCurrentLote({
      seleccionados: selectedIndexes,
      omitidos: unselectedIndexes,
    });
  };

  const handleModalOpen = () => {
    setSelectedPeriodo(
      detalleNomina["job-status"].numeroQuincena
    );
    setIsModalOpen(true);
  };

  return (
    <Card title={"Pre-Nómina"}>
      <div className="d-flex flex-column gap-4 align-items-start w-100">
        {!detalleNomina && (
          <LoaderFullWidth
            msg={"Espere un momento por favor."}
          />
        )}
        {detalleNomina && (
          <ResumenNomina
            data={detalleNomina}
            exportarExcel={handleExportarExcel}
            searchTerm={searchTerm}
            setSearchTerm={setSearchTerm}
            // can={can}
            filtroNotas={filtroNotas}
            setFiltroNotas={setFiltroNotas}
            filtroIncidencias={filtroIncidencias}
            setFiltroIncidencias={setFiltroIncidencias}
            updateJobStatus={updateJobStatus}
            setShowModalConfirm={setShowModalConfirm}
            visibleRows={visibleRows}
            setVisibleRows={setVisibleRows}
            lote={currentLote}
            handleModalOpen={handleModalOpen}
            isFiltroIncidenciaLocked={
              isFiltroIncidenciaLocked
            }
            canViewIncidenciaButton={
              canViewIncidenciaButton
            }
          />
        )}
        {detalleNomina && (
          <TablaLotesEmpleadosVirtualizada
            empleados={detalleNomina.empleados}
            theads={detalleNomina.titulos}
            setNominaEmpleado={setNominaEmpleado}
            setShowModal={setShowModal}
            searchTerm={searchTerm}
            setConceptoID={setConceptoID}
            setShowModalConcepto={setShowModalConcepto}
            setMonto={setMonto}
            setShowModalNotas={setShowModalNotas}
            // setNotasDetalle={setNotasDetalle}
            setCurrentEmpleadoID={setCurrentEmpleadoID}
            setCurrentNumEmpleado={setCurrentNumEmpleado}
            setCurrentJobID={setCurrentJobID}
            filtroNotas={filtroNotas}
            filtroIncidencias={filtroIncidencias}
            visibleRows={visibleRows}
            setVisibleRows={setVisibleRows}
            lote={currentLote}
            onLoteChange={updateLote}
          />
        )}
        {nominaEmpleado && (
          <ModalNominaEmpleado
            nominaEmpleado={nominaEmpleado}
            showModal={showModal}
            setShowModal={setShowModal}
          />
        )}
        {conceptoID && (
          <ModalConcepto
            conceptoID={conceptoID}
            showModal={showModalConcepto}
            setShowModal={setShowModalConcepto}
            monto={monto}
          />
        )}
        {currentEmpleadoID && currentJobID && (
          <ModalNotas
            empleadoID={currentEmpleadoID}
            jobID={currentJobID}
            showModal={showModalNotas}
            setShowModal={setShowModalNotas}
            setCurrentEmpleadoID={setCurrentEmpleadoID}
            setCurrentNumEmpleado={setCurrentNumEmpleado}
            currentNumEmpleado={currentNumEmpleado}
            setCurrentJobID={setCurrentJobID}
            setDetalleNomina={setDetalleNomina}
            detalleNomina={detalleNomina}
          />
        )}

        <ModalConfirmarRecalculo
          showModalConfirm={showModalConfirm}
          setShowModalConfirm={setShowModalConfirm}
          jobID={detalleNomina?.["job-status"].jobId}
          lote={currentLote}
          detalleNomina={detalleNomina}
        />
      </div>

      <DraggableModal
        isOpen={isModalOpen}
        onClose={() => {
          setIsModalOpen(false);
          setSelectedPeriodo(null);
        }}
        title="Lista de Incidencias"
      >
        <TablaIncidencias
          // movimientos={movimientos || []}
          periodo={selectedPeriodo}
        />
      </DraggableModal>
    </Card>
  );
}
