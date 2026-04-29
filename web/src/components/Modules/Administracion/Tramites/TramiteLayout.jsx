import { useParams } from "react-router-dom";
import FUP_UI from "../../../FUP";
import { useEffect, useState } from "react";

export default function TramiteLayout() {
  let title = "";
  const { tipoTramite } = useParams();

  switch (tipoTramite) {
    case "cambio-adscripcion":
      title = "Cambio de Adscripción";
      break;
    default:
      title = tipoTramite.charAt(0).toUpperCase() + tipoTramite.slice(1);
      break;
  }

  return (
    <div className="mb-5">
      <h1>{title}</h1>
      <FUP_UI tipoTramite={tipoTramite} />
    </div>
  );
}
