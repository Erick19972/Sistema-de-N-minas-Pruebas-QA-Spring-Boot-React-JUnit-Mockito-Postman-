import React from "react";
import "../theme.css";
import { Link } from "react-router-dom";
import { loadHook as loadState } from "@utils/lattice-design";

const AccessDenied = () => {
  const [theme] = loadState("useTheme")
  return (
    <div
      className={`d-flex justify-content-center align-items-center bg-${theme}`}
      style={{ width: "100vw", height: "100vh" }}
    >
      <div className="d-flex flex-column mb-5 align-items-center gap-2">
        <img style={{width: "18rem"}} src={"/logo-sez.png"}/>
        <h3 style={{fontWeight: "200"}} className="text-white mt-4">ACCESO DENEGADO</h3>
        <h4 style={{fontWeight: "200"}} className="text-white mt-4">Contacta con el departamento de Administracion de Sistema</h4>
        <Link className="text-white text-decoration-underline" to={"/"}>Regresar a Inicio</Link>
      </div>
    </div>
  );
};

export default AccessDenied;