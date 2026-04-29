import { Form, FormControl } from "react-bootstrap";
import { useParams } from "react-router-dom";
import FormWizard from "react-form-wizard-component";
import "react-form-wizard-component/dist/style.css";
import Paso3Documentos from "../Tramites/Paso3Documentos";
import Paso5Horario from "../Tramites/Paso5Horario";
import { Filiacion } from "../../../Modules/administracion-plazas/filiacion/Filiacion";
import { createRef } from "react";

export default function VacanteLayout() {
  const { id } = useParams();
  const formWizardRef = createRef();

  //   const vacanteData = {
  //     id: id,
  //     rfc: "VECJ880326",
  //     puesto: "docente",
  //     categoria: "Escuela Primaria",
  //     clave_federal: "clave_federal",
  //     numero_empleado: "10101010",
  //     fecha_baja: "01/01/2025",
  //     tipo_baja: null,
  //     cct: "C123ABC-10ABC",
  //     plaza_presupuestal: "plaza_presupuestal",
  //     tipo_nomina: "tipo_nomina",
  //     estatus: "aprobado",
  //   };

  return (
    <>
      <FormWizard
        ref={formWizardRef}
        shape="circle"
        color="#6e1b10"
        // onComplete={handleComplete}
        // onTabChange={tabChanged}
      >
        <FormWizard.TabContent title="Nueva Vacante" icon="ti-settings">
          <NuevaVacanteForm />
        </FormWizard.TabContent>
        <FormWizard.TabContent title="Paso 2" icon="ti-settings">
          <Filiacion />
        </FormWizard.TabContent>
        <FormWizard.TabContent title="Paso 3" icon="ti-settings">
          <Paso3Documentos />
        </FormWizard.TabContent>
        <FormWizard.TabContent title="Paso 4" icon="ti-settings">
          <Paso5Horario />
        </FormWizard.TabContent>

        {/* <FormWizard.TabContent title="Paso 4" icon="ti-settings">
          <h1>Second Tab</h1>
          <p>Some content for the second tab</p>
        </FormWizard.TabContent>
        <FormWizard.TabContent title="Paso 6" icon="ti-settings">
          <h1>Second Tab</h1>
          <p>Some content for the second tab</p>
        </FormWizard.TabContent> */}

        <FormWizard.TabContent title="Paso Final" icon="ti-check">
          <h1>Last Tab</h1>
          <p>Some content for the last tab</p>
        </FormWizard.TabContent>
      </FormWizard>
      {/* add style */}
      <style>{`
        @import url("https://cdn.jsdelivr.net/gh/lykmapipo/themify-icons@0.1.2/css/themify-icons.css");
      `}</style>
    </>
    // <div
    //   className="d-grid w-50"
    //   style={{ gridTemplateColumns: "1fr 1fr 1fr", rowGap: "2rem", columnGap: "1rem" }}
    // >
    //   {Object.keys(vacanteData).map((key, index) => (
    //     <div key={index}>
    //       <Form.Label style={{fontWeight: "bold"}}>{key}</Form.Label>
    //       <Form.Control type="text" placeholder={vacanteData[key]} />
    //     </div>
    //   ))}
    // </div>
  );
}

function NuevaVacanteForm() {
    return (
      <div
        className="d-grid gap-3 mb-4"
        style={{ gridTemplateColumns: "repeat(2, 1fr)" }}
      >
        <FormControl type="text" placeholder="Ingresa CCT" />
        <FormControl type="text" disabled placeholder="Nombre del CCT" />
        <Form.Select>
          <option value={"docente"}>Docente</option>
          <option value={"pae"}>PAE</option>
        </Form.Select>
        {/* <FormControl type="text" placeholder="Clave Federal del Puesto" /> */}
        <Form.Select>
          <option>Clave Federal del Puesto:</option>
          <option>Opcion 1</option>
          <option>Opcion 2</option>
        </Form.Select>
        <Form.Select>
          <option>Selecciona Puesto:</option>
          <option>Opcion 1</option>
          <option>Opcion 2</option>
        </Form.Select>
        <FormControl type="text" placeholder="Ingresa CAT" />
        <Form.Select>
          <option>Selecciona Grado de la Ocupación:</option>
          <option>Opcion 1</option>
          <option>Opcion 2</option>
        </Form.Select>
        <FormControl type="text" placeholder="Alumnado" />
        {/* <Form.Select>
          <option>Selecciona Alumnado:</option>
          <option>Opcion 1</option>
          <option>Opcion 2</option>
        </Form.Select> */}
      </div>
    );
  }