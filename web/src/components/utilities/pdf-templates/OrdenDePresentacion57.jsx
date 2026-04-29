import React, { useEffect, useState } from "react";
import logoEncabezado from "./assets/LogoSEZCH.jpg";
import footerLogo from "./assets/footerSEZ.jpg";
import ParametrosService from "@services/parametros.service";

const OrdenDePresentacion57 = React.forwardRef((props, ref) => {
  const {
    fecha,
    fundamento,
    nombramiento,
    nivel,
    cicloEscolar,
    motivo,
    nombreFavor,
    convocatoria,
    origenVacante,
    textoEncabezado,
  } = props;
  const [params, setParams] = useState({ name: "", puesto: "" });

  const fetchData = async () => {
    const nameParam = await ParametrosService.getParametroById(13);
    const puestoParam = await ParametrosService.getParametroById(14);
    setParams({
      name: nameParam.valor_parametro,
      puesto: puestoParam.valor_parametro,
    });
  };

  useEffect(() => {
    fetchData();
  }, []);

  return (
    <div ref={ref}>
      <div className="carta">
        <div className="pdf-container px-3">
          <div className="header">
            <img src={logoEncabezado} alt="Logo" className="logo" />
            <div className="date">{fecha}</div>

            <div className="text-section">
              <p>
                {fundamento}, se emitió el nombramiento N°
                <strong>{nombramiento}</strong> {textoEncabezado}
              </p>
            </div>
            <div className="title-large">ORDEN DE PRESENTACIÓN No 1</div>
            <div className="title-medium">Ciclo escolar {cicloEscolar}</div>
            <div className="text-section">
              <p>
                Para <strong>{motivo}</strong> al Servicio Público Educativo en
                el nivel de <strong>{nivel}</strong> a favor de:
              </p>
            </div>
          </div>
          <div className="title-medium">
            <strong>C. {nombreFavor}</strong>
          </div>
          <div className="text-section">
            <p>
              Por lo que le notifico a usted, que deberá entregarlo ante la
              Autoridad Jerárquica Superior inmediata a fin de darle posesión de
              su cargo y empleo. La autoridad antes mencionada dispondrá de tres
              días naturales para entregar en el área de personal de la
              Dirección Regional correspondiente, el inicio de labores y horario
              de trabajo respectivos, así como el formato de Educación a
              Distancia para que el área correspondiente de la Dirección
              Regional remita al día siguiente al Departamento del nivel
              educativo de Adscripción, la documentación respectiva.
            </p>
          </div>
          <div className="text-section">
            <p>
              Esta orden de presentación quedará insubsistente, si con
              posterioridad se detecta por la autoridad competente que no se
              cumplió con los requisitos en la convocatoria para la{" "}
              <strong>{convocatoria}</strong>, o no se presentó a tomar posesión
              del empleo en la fecha indicada en el mismo, sin responsabilidad
              para la Secretaría de Educación.
            </p>
          </div>
          <div className="observations">Observaciones.</div>
          <div className="rectangular-section">
            <p>
              <strong>Origen de la vacancia:</strong> {origenVacante}
              <br />
            </p>
          </div>
          <div className="closing">ATENTAMENTE</div>
          <div className="signature">
            <p>
              {params.name} <br />
              {params.puesto}
            </p>
          </div>
          <div className="w-100">
            <img src={footerLogo} alt="Footer" className="w-100 h-auto" />
          </div>
        </div>
      </div>
    </div>
  );
});

export default OrdenDePresentacion57;
