import React, { useEffect, useState, useRef, useContext } from "react";
import { Button } from "react-bootstrap";
import FormWizard from "react-form-wizard-component";
import "react-form-wizard-component/dist/style.css";
import Paso3Documentos from "./Paso3Documentos";
import Paso5Horario from "./Paso5Horario";
import { Filiacion } from "../../../Modules/administracion-plazas/filiacion/Filiacion";
import FUP, { DynamicFinishButton  } from "./../../../FUP";
import FormOrdenPresentacion from "../../administracion-plazas/formulario-orden-presentacion/FormOrdenPresentacion";
import { useLocation } from "react-router-dom";
import NuevaVacante, { VacanteContext } from "./NuevaVacante";
import { loadHook as loadState } from "@utils/lattice-design";
import { SharedState } from "@utils/lattice-design";
import Paso3Filiacion from "./Paso3Filiacion";
import DocumentService from "../../../../services/document.service";
import Documentos from "./Documentos";
import { useNavigate } from "react-router";
import ReporteDeInventarioDePlazas from "@modulesComponents/administracion-plazas/reporte-de-inventario-de-plazas/ReporteDeInventarioDePlazas";
import PlazaAsignadaCard from "./PlazaAsignada";
import TramiteService from "@services/tramite.service";
import { BsFillPersonLinesFill } from "react-icons/bs";
import { IoDocuments } from "react-icons/io5";
import {
  FaFileSignature,
  FaUserGraduate,
} from "react-icons/fa6";
import { FaChalkboardTeacher } from "react-icons/fa";
import { MdEditDocument } from "react-icons/md";
import { TbFileUpload } from "react-icons/tb";

export const useWizardControl = SharedState({
  handleNext: null,
});

export default function Wizard() {
  let navigate = useNavigate();
  const formWizardRef = useRef(null);
  const location = useLocation();
  const [datosPersonales, setDatosPersonales] = useState(null);
  const [filiacionData, setFiliacionData] = useState(
    localStorage.getItem("personaData")
  );
  const { puesto,  stateRFC, finalizado, tramite, empleado} =
    location.state || {};
  
  const [wizardControl, setWizardControl] = useWizardControl();
  const [docTypes, setDocTypes] = useState([]);
  const [scheduleDocTypes, setScheduleDocTypes] = useState([]);
  const [trabajador, setTrabajador] = loadState("useTrabajador");
  const tramiteStatus = tramite?.estatus;
  const [isNextEnabled, setIsNextEnabled] = loadState("useNextTabWizard");
  const [, setPermisos] = loadState("usePermisos");
  const [plazaAsignada, setPlazaAsignada] = useState(null);
  const [mostrarTabla, setMostrarTabla] = useState(false);
  const [cargandoPlaza, setCargandoPlaza] = useState(true);

  useEffect(() => {
    const docTypes = async () => {
      const dt = await DocumentService.getDocumentTypes(1);
      setDocTypes(dt);
      const sdt = await DocumentService.getDocumentTypes(5);
      setScheduleDocTypes(sdt);
    };
    docTypes();
    if (tramite && empleado) {
      setTrabajador({
        ...empleado,
        tramiteId: tramite.id || tramite.empleadoTramiteId,
        folioTramite: tramite.folio,
        filiacion: { ...empleado.persona }, 
      });
      localStorage.setItem(
        "personaData",
        JSON.stringify({
          ...empleado,
          idEmpleado: empleado.idNumeroEmpleado,
          tramiteId: tramite.id || tramite.empleadoTramiteId,
        })
      );
      localStorage.setItem("currentRfc", empleado.persona.rfc);
      if (location.state.finalizado || tramite.estatus === "FIRMA_ELECTRONICA") {
        if (formWizardRef.current) {
          formWizardRef.current.goToTab(6);
        }
      }
    } else {
      setIsNextEnabled(false);
      setTrabajador({});
      localStorage.removeItem("currentRfc");
      localStorage.removeItem("personaData");
    }
    setWizardControl({ handleNext: handleNext });
  }, []);


  // useEffect(() => {
  //   if (Object.keys(trabajador).length == 0 && filiacionData) {
  //     const filiacionJSON = JSON.parse(filiacionData);
  //     setTrabajador(filiacionJSON);
  //   }
  // }, []);

  useEffect(() => {
    const logContext = () => {
      if (filiacionData) {
        try {
          const parsedData = JSON.parse(filiacionData);
          setDatosPersonales(parsedData);
        } catch (error) {
          console.error("Error al analizar los datos de filiación:", error);
          alert("Error al mostrar los datos de filiación: " + error.message);
        }
      }
    };

    logContext();
  }, [filiacionData]);

  useEffect(() => {
    const verificarPlazaAsignada = async () => {
      if (filiacionData) {
        try {
          const personaData = JSON.parse(filiacionData);
          console.log("Verificando el contenido de personaData:", personaData);
          const empleadoId = personaData?.idEmpleado;
          const tramiteId = personaData?.tramiteId;

          if (empleadoId && tramiteId) {
            const plazaData = await TramiteService.getTramitesEmpleadoNomina(
              empleadoId,
              tramiteId
            );
            console.log("DATA EMPLEADO PLAZA", plazaData);
            if (plazaData && Object.keys(plazaData).length > 0) {
              setPlazaAsignada(plazaData);
              setMostrarTabla(false);
            } else {
              setMostrarTabla(true);
            }
          } else {
             console.log("Falta empleadoId o tramiteId en personaData. Mostrando tabla.");
            setMostrarTabla(true);
          }
        } catch (error) {
          console.error("Error al verificar la plaza asignada:", error);
          setMostrarTabla(true);
        } finally {
          setCargandoPlaza(false);
        }
      } else {
        setCargandoPlaza(false);
        setMostrarTabla(true);
      }
    };

    verificarPlazaAsignada();
  }, [filiacionData]);

  const handleCambiarPlaza = () => {
    setMostrarTabla(true);
  };

  const handleNext = () => {
    const datosActualizados = localStorage.getItem("personaData");
    setFiliacionData(datosActualizados);
    if (formWizardRef.current) {
      formWizardRef.current.nextTab();
      setPermisos([]);
    } else {
      console.error("No se puede avanzar: formWizardRef.current es nulo");
    }
  };

  const handlePlazaAsignadaDesdeTabla = (plazaData) => {
    const plazaNormalizada = {
      ...plazaData,
      plazaConcat: plazaData.puestoName || "Plaza sin descripción",
      centroTrabajo: {
        nombre: "Centro de Trabajo no especificado",
        claveCct: plazaData.claveCct,
      },
      tipoPlaza: {
        nombre: plazaData.nombreTipoPlaza,
      },
      puesto: {
        nivel: "N/A",
      },
      categoriaPuesto: plazaData.categoriaName,
    };

    setPlazaAsignada(plazaNormalizada);
    setMostrarTabla(false);
  };

  return (
    <>
      {trabajador && Object.keys(trabajador).length > 0 && (
        <TrabajadorWizardCard trabajador={trabajador} />
      )}
      <FormWizard
        ref={formWizardRef}
        shape="circle"
        // color="#6e1b10"
        backButtonText="Atrás"
        nextButtonTemplate={(handleNext) => (
          <div className="wizard-footer-right float-end rounded">
            <Button
              className="wizard-btn"
              onClick={handleNext}
              disabled={!isNextEnabled}
            >
              Siguiente
            </Button>
          </div>
        )}
        finishButtonText="Finalizar Trámite"
        finishButtonTemplate={(handleComplete) => { 
          return <DynamicFinishButton />; 
        }}
        onComplete={(values) => {
          navigate("/gestion-plazas/tramites/buscar");
        }}
      >
        <FormWizard.TabContent
          title="Llenar Filiación"
          icon={<BsFillPersonLinesFill />}
        >
          <Filiacion
            onNext={handleNext}
            formWizardRef={formWizardRef}
            stateRFC={stateRFC}
          />
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Carga de Documentos"
          icon={<IoDocuments />}
        >
          {/* <Paso3Documentos onNext={handleNext} formWizardRef={formWizardRef} /> */}
          <Documentos
            tiposDeDocumentos={docTypes}
            title="Subida de Documentos"
            tipoNotaId={1}
          />
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Subir Documento Firmado"
          icon={<FaFileSignature />}
        >
          <Paso3Filiacion />
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Seleccionar Vacante"
          icon={<FaUserGraduate />}
        >
          {/* <NuevaVacante /> */}
          {cargandoPlaza ? (
            <p>Verificando plaza asignada...</p>
          ) : plazaAsignada && !mostrarTabla ? (
            <PlazaAsignadaCard
              plaza={plazaAsignada}
              onCambiarPlaza={handleCambiarPlaza}
            />
          ) : (
            <ReporteDeInventarioDePlazas
              tableTitle="Plazas Disponibles"
              withSelectButton={true}
              onClickSelectButton={handleNext}
              onPlazaAsignada={handlePlazaAsignadaDesdeTabla}
            />
          )}
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Llenar Orden de Presentación"
          icon={<MdEditDocument />}
        >
          <FormOrdenPresentacion
            categoria={puesto}
            onNext={handleNext}
            formWizardRef={formWizardRef}
            datosPersonales={datosPersonales}
          />
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Carga Documentos FUP"
          icon={<TbFileUpload />}
        >
          {/* <Paso5Horario onNext={handleNext} formWizardRef={formWizardRef} /> */}
          <Documentos
            tiposDeDocumentos={scheduleDocTypes}
            title="Carga Documentos FUP"
            tipoNotaId={2}
          />
        </FormWizard.TabContent>

        <FormWizard.TabContent title="FUP" icon="ti-check">
          <FUP trabajador={trabajador} tramiteStatusInicial={tramiteStatus}/>
        </FormWizard.TabContent>
      </FormWizard>

      <style>{`
        @import url("https://cdn.jsdelivr.net/gh/lykmapipo/themify-icons@0.1.2/css/themify-icons.css");
      `}</style>
    </>
  );
}

function TrabajadorWizardCard({ trabajador }) {
  const [theme] = loadState("useTheme");
  return (
    <div
      className={`d-grid gap-2 bg-${theme} py-3 px-5 brand-shadow`}
      style={{
        borderRadius: "0.5rem",
        gridTemplateColumns: "1fr 1fr 1fr",
      }}
    >
      <div className="d-flex flex-column align-items-center">
        <p className="text-white m-0" style={{ fontSize: "0.8rem" }}>
          Nombre del empleado:
        </p>
        <p className="text-center m-0">
          <b className="text-white">{`${
            trabajador?.filiacion?.nombre || ""
          } ${
            trabajador?.filiacion?.primerApellido || ""
          } ${
            trabajador?.filiacion?.segundoApellido || ""
          }`}</b>
        </p>
      </div>
      <div className="d-flex flex-column align-items-center">
        <p className="text-white m-0" style={{ fontSize: "0.8rem" }}>
          Número de trámite:
        </p>
        <b className="text-white">{trabajador?.folioTramite || ""}</b>
      </div>
      <div className="d-flex flex-column align-items-center">
        <p className="text-white m-0" style={{ fontSize: "0.8rem" }}>
          RFC:
        </p>
        <b className="text-white">{trabajador?.filiacion?.rfc || ""}</b>
      </div>
    </div>
  );
}
