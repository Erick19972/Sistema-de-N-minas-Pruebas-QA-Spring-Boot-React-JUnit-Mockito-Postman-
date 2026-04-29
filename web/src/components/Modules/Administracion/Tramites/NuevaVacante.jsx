import React, { useEffect, useState, createContext} from "react";
import {Form,  } from "react-bootstrap";
import "react-form-wizard-component/dist/style.css";
import { IoPerson } from "react-icons/io5";
import { FaChalkboardTeacher } from "react-icons/fa";
import TablaDeVacantes from "./TablaDeVacantes";
import { IoMdArrowRoundBack } from "react-icons/io";
import { Link } from "react-router-dom";

// Crear el contexto para la vacante
export const VacanteContext = createContext({
  personaData: {
    rfc: '',
    nombre: '',
    tipoPersona: 'fisica',
    telefono: '',
    correoElectronico: '',
    contacto: {
      movil: '',
      email: ''
    }
  },
  setPersonaData: () => {},
  categoria: ''
});

export default function NuevaVacante() {
  const [tipoVacante, setTipoVacante] = useState("default");

  useEffect(() => {
    console.log(tipoVacante);
  }, [tipoVacante]);

  const renderWizard = (tipoVacante) => {
    return <TablaDeVacantes tipoVacante={tipoVacante} />;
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
    // console.log(e.target.value)
    localStorage.setItem("tipoVacante", e.target.value);
    setTipoVacante(e.target.value);
    //setCategoria(e.target.value)
    
    console.log("object", e.target.value);
    
  };

  return (
    <div className="">
      {/* <Link style={{width: "2rem"}} to="/gestion-plazas/tramites">
        <p style={{ fontSize: "1.5rem", marginTop: "-1rem" }}>
          <IoMdArrowRoundBack />
        </p>
      </Link> */}

      <div className="d-flex gap-3 align-items-center justify-content-center mb-3">
        <Form.Select
          className="w-25"
          defaultValue={"default"}
          onChange={handleTipoVacante}
        >
          <option disabled value={"default"}>
            Selecciona tipo de vacante:
          </option>
          <option value={"docente"}>Docente</option>
          <option value={"pae"}>PAAE</option>
        </Form.Select>

        {renderIcon(tipoVacante)}
      </div>

      {renderWizard(tipoVacante)}
    </div>
  );
}

