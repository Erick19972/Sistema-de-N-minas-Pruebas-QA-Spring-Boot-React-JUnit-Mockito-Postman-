import { useEffect, useRef, useState } from "react";
import FormWizard from "react-form-wizard-component";
import Documentos from "./Documentos";
import { useLocation, useNavigate } from "react-router-dom";
import DocumentService from "@services/document.service";
import FUP, {
  DynamicFinishButton,
  useIsTramiteReady,
} from "../../../FUP";

import {
  loadHook as loadState,
  SharedState,
} from "@utils/lattice-design";
import Card from "../../../utilities/card/Card";
import FormOrdenPresentacion from "../../administracion-plazas/formulario-orden-presentacion/FormOrdenPresentacion";
import ReporteDeInventarioDePlazas from "@modulesComponents/administracion-plazas/reporte-de-inventario-de-plazas/ReporteDeInventarioDePlazas";
import { Button } from "react-bootstrap";
import { BsFillPersonLinesFill } from "react-icons/bs";
import { IoDocumentAttach } from "react-icons/io5";
import { IoDocuments } from "react-icons/io5";
import { MdEditDocument } from "react-icons/md";
import { FaUserGraduate } from "react-icons/fa6";

const WizardTramites = () => {
  const [docTypes, setDocTypes] = useState([]);
  const [trabajador, setTrabajador] =
    loadState("useTrabajador");
  const formWizardRef = useRef(null);
  const location = useLocation();
  const navigate = useNavigate();
  const { tramite, empleado, finalizado, nombreTramite } =
    location.state;
  const [isTramiteReady, setIsTramiteReady] =
    useIsTramiteReady();
  const tramiteStatus = tramite?.estatus;

  useEffect(() => {
    const countKeys = Object.keys(trabajador).length;
    if (countKeys > 0 && finalizado) {
      formWizardRef.current.goToTab(2);
    }
  }, [trabajador]);

  const handleNext = () => {
    if (formWizardRef.current) {
      formWizardRef.current.nextTab();
    } else {
      console.error(
        "No se puede avanzar: formWizardRef.current es nulo"
      );
    }
  };

  useEffect(() => {
    console.log("trabajador", trabajador);
  }, [trabajador]);

  useEffect(() => {
    const fetchData = async () => {
      const tipoTramiteId =
        tramite?.tipoTramite?.id || tramite?.tipoTramiteId;

      const dt = await DocumentService.getDocumentTypes(
        tipoTramiteId
      );
      setDocTypes(dt);
      setTrabajador({
        ...empleado,
        tramiteId: tramite.id || tramite.empleadoTramiteId,
      });
    };

    localStorage.setItem(
      "personaData",
      JSON.stringify({
        ...empleado,
        idEmpleado: empleado.idNumeroEmpleado,
        tramiteId: tramite.id || tramite.empleadoTramiteId,
      })
    );
    fetchData();
    localStorage.setItem(
      "currentRfc",
      empleado.persona.rfc
    );
  }, []);

  const handleBack = () => {
    if (formWizardRef.current) {
      formWizardRef.current.prevTab();
    } else {
      console.error(
        "No se puede retroceder: formWizardRef.current es nulo"
      );
    }
  };

  return (
    <div className="w-100 m-auto">
      <style>{`
        @import url("https://cdn.jsdelivr.net/gh/lykmapipo/themify-icons@0.1.2/css/themify-icons.css");
      `}</style>

      <p className="text-center fs-5 mb-4 fw-bold w-75 mx-auto">
        {nombreTramite}
      </p>

      {empleado && Object.keys(empleado).length > 0 && (
        <TrabajadorWizardCard
          trabajador={{
            ...empleado,
            idTramite: tramite.folio,
          }}
        />
      )}
      <FormWizard
        ref={formWizardRef}
        shape="circle"
        color="#6e1b10"
        backButtonText="Atrás"
        nextButtonText="Siguiente"
        finishButtonTemplate={() => {
          return <DynamicFinishButton />;
        }}
        backButtonTemplate={(handleBack) => {
          console.log("isTramiteReady", isTramiteReady);
          return (
            <DynamicBackButton handleBack={handleBack} />
          );
        }}
      >
        <FormWizard.TabContent
          title="Informacion General"
          icon={<BsFillPersonLinesFill />}
        >
          {/* <FormularioInformacionGeneral data={empleado} /> */}
          {/* {console.log(empleado)} */}
          <InformacionGeneral empleado={empleado} />
        </FormWizard.TabContent>

        <FormWizard.TabContent
          title="Documentos"
          icon={<IoDocuments />}
        >
          <Documentos
            tiposDeDocumentos={docTypes}
            tipoNotaId={
              tramite.id || tramite.empleadoTramiteId
            }
            title="Documentos"
          />
        </FormWizard.TabContent>

        {tramite.conOrden && (
          <FormWizard.TabContent
            title="Orden de Presentacion"
            icon={<MdEditDocument />}
          >
            <FormOrdenPresentacion />
          </FormWizard.TabContent>
        )}

        {tramite.conVacante && (
          <FormWizard.TabContent
            title="Vacante"
            icon={<FaUserGraduate />}
          >
            <ReporteDeInventarioDePlazas
              tableTitle="Plazas Disponibles"
              withSelectButton={true}
              onClickSelectButton={handleNext}
            />
          </FormWizard.TabContent>
        )}

        <FormWizard.TabContent
          title="FUP"
          icon="ti-check"
        >
          <div className="w-100 mt-3 mb-5">
            <FUP
              trabajador={trabajador}
              handleBack={handleBack}
              tramiteStatusInicial={tramiteStatus}
            />
          </div>
        </FormWizard.TabContent>
      </FormWizard>
    </div>
  );
};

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
        <p
          className="text-white m-0"
          style={{ fontSize: "0.8rem" }}
        >
          Nombre del empleado:
        </p>
        <p className="text-center m-0">
          <b className="text-white">{`${
            trabajador?.persona?.nombre || ""
          } ${trabajador?.persona?.primerApellido || ""} ${
            trabajador?.persona?.segundoApellido || ""
          }`}</b>
        </p>
      </div>
      <div className="d-flex flex-column align-items-center">
        <p
          className="text-white m-0"
          style={{ fontSize: "0.8rem" }}
        >
          Número de Tramite:
        </p>
        <b className="text-white">
          {trabajador?.idTramite || ""}
        </b>
      </div>
      <div className="d-flex flex-column align-items-center">
        <p
          className="text-white m-0"
          style={{ fontSize: "0.8rem" }}
        >
          RFC:
        </p>
        <b className="text-white">
          {trabajador?.persona?.rfc || ""}
        </b>
      </div>
    </div>
  );
}

function DynamicBackButton({ handleBack }) {
  const [theme] = loadState("useTheme");
  const [isTramiteReady] = useIsTramiteReady();
  const shouldRenderBack = isTramiteReady === 1 || isTramiteReady === 2;

  return (
    <>
      {shouldRenderBack && (
          <button
            className={`wizard-button bg-${theme} fs-9`}
            onClick={handleBack}
            style={{ width: "8rem" }}
          >
            {"Atrás"}
          </button>
        )}
    </>
  );
}

function InformacionGeneral({ empleado }) {
  return (
    <Card title="Informacion General">
      <h5>Datos Generales</h5>
      <p className="m-0">
        <strong>Nombre Completo:</strong>{" "}
        {`${empleado?.persona.primerApellido || ""} ${
          empleado?.persona.segundoApellido || ""
        } ${empleado?.persona.nombre || ""}`}
      </p>
      <p className="m-0">
        <strong>RFC:</strong> {empleado?.persona.rfc || "-"}
      </p>
      <p className="m-0">
        <strong>CURP:</strong> {empleado?.curp || "-"}
      </p>
      <p className="m-0">
        <strong>NSS:</strong> {empleado?.nss || "-"}
      </p>
      <p className="m-0">
        <strong>Correo Electronico:</strong>{" "}
        {empleado?.email || "-"}
      </p>
      <p className="m-0">
        <strong>Telefono:</strong>{" "}
        {empleado?.telefono || "-"}
      </p>
    </Card>
  );
}

export default WizardTramites;
