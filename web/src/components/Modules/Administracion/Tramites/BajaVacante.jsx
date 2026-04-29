import React, { useEffect, useState, useRef } from "react";
import { Form, FormControl } from "react-bootstrap";
import FormWizard from "react-form-wizard-component";
import "react-form-wizard-component/dist/style.css";
import { FaLock } from "react-icons/fa";
import { IoPerson } from "react-icons/io5";
import { FaChalkboardTeacher } from "react-icons/fa";
import EmpleadoService from "@services/empleado.service";

function DatosBajaForm() {
  return (
    <div
      className="d-grid gap-3 mb-4"
      style={{ gridTemplateColumns: "repeat(2, 1fr)" }}
    >
      <FormControl type="text" placeholder="Ingresa la clave de la vacante a dar de baja" />
      <Form.Select>
        <option>Motivo de la Baja:</option>
        <option>Renuncia</option>
        <option>Jubilación</option>
        <option>Defunción</option>
        <option>Abandono de empleo</option>
      </Form.Select>
      <FormControl type="date" placeholder="Fecha efectiva de la baja" />
      <FormControl type="text" placeholder="Observaciones Adicionales" />
    </div>
  );
}

function ConfirmarBaja() {
  return (
    <div className="p-3">
      <h4>¿Deseas confirmar la baja?</h4>
      <p className="text-muted">
        Una vez confirmada, el sistema cambiará el estatus de la vacante a “Cerrada” y
        no podrá ser asignada.
      </p>
    </div>
  );
}

function DocumentosBaja() {
  return (
    <div className="p-3">
      <h5>Documentación de baja (mock)</h5>
      <p className="text-muted">
        Si requieres cargar un documento que justifique la baja (por ej.
        carta de renuncia), cárgalo aquí.
      </p>
      <FormControl type="file" accept="application/pdf" />
    </div>
  );
}

export default function BajaVacante() {
  const [tipoVacante, setTipoVacante] = useState("default");
  const [step, setStep] = useState(1);
  const formWizardRef = useRef(null);

  useEffect(() => {
    console.log("Tipo de vacante a dar de baja:", tipoVacante);
  }, [tipoVacante]);


  const renderWizard = (tipoVacante) => {
    switch (tipoVacante) {
      case "docente":
      case "pae":
        return <BajaWizard formWizardRef={formWizardRef} />;
      default:
        return <></>;
    }
  };

  const renderIcon = (tipoVacante) => {
    switch (tipoVacante) {
      case "docente":
        return (
          <p className="mb-1" style={{ fontSize: "1.8rem" }}>
            <FaChalkboardTeacher />
          </p>
        );
      case "pae":
        return (
          <p className="mb-1" style={{ fontSize: "1.7rem" }}>
            <IoPerson />
          </p>
        );
      default:
        return <></>;
    }
  };

  const handleTipoVacante = (e) => {
    setTipoVacante(e.target.value);
  };

  return (
    <div>
      <div className="d-flex gap-3 align-items-center mb-3">
        <Form.Select
          className="w-25"
          defaultValue={"default"}
          onChange={handleTipoVacante}
        >
          <option disabled value={"default"}>
            Seleccionar tipo de vacante a dar de baja:
          </option>
          <option value={"docente"}>Docente</option>
          <option value={"pae"}>PAE</option>
        </Form.Select>
        {renderIcon(tipoVacante)}
      </div>

      {renderWizard(tipoVacante)}
    </div>
  );
}

function BajaWizard({ formWizardRef }) {
  return (
    <>
    
      <FormWizard
        ref={formWizardRef}
        shape="circle"
        color="#6e1b10"
      >
        <FormWizard.TabContent title="Datos de Baja" icon={<FaLock />}>
          <DatosBajaForm />
        </FormWizard.TabContent>

        <FormWizard.TabContent title="Confirmar" icon="ti-check">
          <ConfirmarBaja />
        </FormWizard.TabContent>

        <FormWizard.TabContent title="Documentos" icon="ti-folder">
          <DocumentosBaja />
        </FormWizard.TabContent>

        <FormWizard.TabContent title="Final" icon="ti-check">
          <h3>La vacante ha sido dada de baja (mock)</h3>
          <p>Puedes regresar o salir.</p>
        </FormWizard.TabContent>
      </FormWizard>

      <style>{`
        @import url("https://cdn.jsdelivr.net/gh/lykmapipo/themify-icons@0.1.2/css/themify-icons.css");
      `}</style>
    </>
  );
}
