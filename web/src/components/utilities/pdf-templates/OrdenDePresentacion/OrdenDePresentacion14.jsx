import React, { useEffect, useState } from "react";
import barraVertical from "../assets/BarraVertical.png";
import barraHorizontal from "../assets/BarraHorizontal.png";
import HeaderSEZACD from "../assets/LogoSEZACD.jpg";
import Direccion from "../assets/iconoUbicacion.png";
import Telefono from "../assets/iconoTelefono.png";
import Web from "../assets/iconoWeb.png";
import "./OrdenDePresentacion.css";
import ParametrosService from "@services/parametros.service";

const OrdenDePresentacion14 = React.forwardRef((props, ref) => {
  const {
    fechaRegistro,
    derivadoDel,
    presente,
    forma,
    categoria,
    autoridadSuperior,
    proceso,
    clavePresupuestal,
    centroTrabajoProcedencia,
    claveCT,
    efectos,
    region,
    zona,
    nombreNuevoCT,
    localidad,
    municipio,
    recurso,
    motivo1,
    sustituye,
    motivo2,
    observaciones,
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
    <div ref={ref} className="modalOverlay">
      <div className="modalContent">
        <div style={{ textAlign: "center", marginBottom: "20px" }}>
          <img className="logo" src={HeaderSEZACD} alt="..." />
        </div>
        <div className="modalTitle">ORDEN DE PRESENTACIÓN No #</div>
        <div className="modalDate">{fechaRegistro}</div>
        <div className="modalPresente">
          <p>
            {presente} <br />
            Presente
          </p>
        </div>
        <div className="modalText">
          <p>
            {derivadoDel}, tengo a bien extender a Usted la Orden de
            Presentación de forma <strong>{forma}</strong> con la categoría de{" "}
            <strong>{categoria}</strong>, la cual deberá entregar ante la
            Autoridad Superior Inmediata ({autoridadSuperior}) para su
            conocimiento, proporcionando los siguientes datos:
          </p>
        </div>
        <div className="modalBoldText">
          <p>
            Tipo de Proceso: <strong>{proceso}</strong>
          </p>
        </div>
        <div className="modalInfo">
          <p>
            <strong>Clave Presupuestal:</strong> {clavePresupuestal}
            <br />
            {centroTrabajoProcedencia ? (
              <>
                <strong>C.T. de Procedencia:</strong> {centroTrabajoProcedencia}
                <br />
              </>
            ) : (
              ""
            )}
            <strong>Clave del Centro de Trabajo:</strong> {claveCT}
            <br />
            <strong>Efecto:</strong> {efectos}
            <br />
            <strong>Región:</strong> {region}
            <br />
            <strong>Zona:</strong> {zona}
            <br />
            <strong>Nombre del Nuevo C.T.:</strong> {nombreNuevoCT}
            <br />
            <strong>Localidad:</strong> {localidad}
            <br />
            <strong>Municipio:</strong> {municipio}
            <br />
          </p>
        </div>
        <div className="modalTableContainer">
          <table className="modalTable">
            <tbody>
              <tr>
                <td>
                  <strong>Recurso:</strong> {recurso}
                </td>
                <td>
                  <strong>Motivo:</strong> {motivo1}
                </td>
              </tr>
              <tr>
                <td>
                  <strong>Sustituye:</strong> {sustituye}
                </td>
                <td>
                  <strong>Motivo:</strong> {motivo2}
                </td>
              </tr>
            </tbody>
          </table>
          <p>{observaciones}</p>
        </div>
        <div className="modalText">
          <p>
            El presente documento deberá entregarlo al día siguiente ante la
            autoridad mencionada, para darle posesión de su empleo. La autoridad
            inmediata dispondrá de 3 días hábiles para entregar al área de
            Personal de la Dirección Regional correspondiente, el inicio de
            labores y horario de trabajo respectivo, asímismo el área de
            personal de la Dirección Regional educativa remitirá la
            documentación al nivel educativo.
          </p>
        </div>
        <div className="modalText">
          <p>
            Esta orden de presentación quedará insubsistente, si con
            posterioridad se deteca por la autoridad competente, que no se
            cumplió con los requisitos correspondientes en la Convocatoria o no
            se presentó a tomar posesión del empleo en la fecha indicada en el
            párrafo anterior, sin responsabilidad para la Secretaría de
            Educación
          </p>
        </div>
        <div className="modalSignature">
          <p>ATENTAMENTE</p>
          <p>
            {params.name} <br />
            {params.puesto}
          </p>
        </div>
        <div className="modalFooter">
          <table className="modalTable">
            <tbody>
              <tr>
                <td>
                  <img src={Direccion} alt="Ubicación" className="modalIcon" />
                  <span>
                    Lateral López Portillo No. 305, Col. Dependencias Federales
                    Guadalupe C.P. 98618, Zacatecas, México
                  </span>
                </td>
                <td>
                  <img src={Telefono} alt="Teléfono" className="modalIcon" />
                  <span>492 923 9600 Ext. 5622</span>
                </td>
              </tr>
              <tr>
                <td colSpan="2">
                  <img src={Web} alt="Web" className="modalIcon" />
                  <span>www.seduzac.gob.mx</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
});

export default OrdenDePresentacion14;
