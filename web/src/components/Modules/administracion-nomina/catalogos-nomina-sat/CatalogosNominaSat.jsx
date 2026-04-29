/* eslint-disable no-unused-vars */
 
import React, { useEffect, useState } from "react";
import Card from "../../../utilities/card/Card";
import Table from "../../../utilities/table/Table";
import CustomForm from "../../../utilities/form/CustomForm";
import CustomModal from "../../../utilities/modal/CustomModal";
import useGetRequest from "../../../../hooks/useGetRequest";
import usePostRequest from "../../../../hooks/usePostRequest";

import Accordion from "react-bootstrap/Accordion";
//import "./centrosDeTrabajo.css";
import { IconButton } from "@mui/material";
import { Dropdown, Space } from "antd";
import { CgEditBlackPoint, CgCloseR } from "react-icons/cg";
import Swal from "sweetalert2";

import TiposPercepcion from "../../../Modules/administracion-nomina/tipos-percepcion/TiposPercepcion";
import TiposDeduccion from "../../../Modules/administracion-nomina/tipos-deduccion/TiposDeduccion";
import TiposContrato from "../tipos-contrato/TiposContrato";
import TiposHora from "../tipos-hora/TiposHora";
import TiposIncapacidad from "../tipos-incapacidad/TiposIncapacidad";
import TiposJornada from "../tipos-jornada/TiposJornada";
import TiposOtroPago from "../tipos-otro-pago/TiposOtroPago";
import TiposRegimen from "../tipos-regimen/TiposRegimen";
import TiposRiesgoPuesto from "../tipos-riesgo-puesto/TiposRiesgoPuesto";

import NominaBancos from "../nomina-bancos/NominaBancos";
import NominaOrigenRecursos from "../nomina-origen-recursos/NominaOrigenRecursos";
import NominaPeriocidadPagos from "../nomina-periocidad-pagos/NominaPeriocidadPagos";

const CatalogosNominaSat = () => {

  return (
    <>
      {/* Titulo  */}
      <h3 className="my-3">Catalogos SAT </h3>

      {/* Formulario por secciones  */}
      {/* <Accordion defaultActiveKey="0"> */}
      <Accordion className="my-4">
        <Accordion.Item eventKey="0">
          <Accordion.Header>Tipos de Percepción</Accordion.Header>
          <Accordion.Body>
            <TiposPercepcion />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="1">
          <Accordion.Header>Tipos de Deducción</Accordion.Header>
          <Accordion.Body>
            <TiposDeduccion />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="2">
          <Accordion.Header>Tipos de Contrato</Accordion.Header>
          <Accordion.Body>
            <TiposContrato />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="3">
          <Accordion.Header>Tipos de Horas</Accordion.Header>
          <Accordion.Body>
            <TiposHora />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="4">
          <Accordion.Header>Tipos de Incapacidad</Accordion.Header>
          <Accordion.Body>
            <TiposIncapacidad />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="5">
          <Accordion.Header>Tipos de Jornada</Accordion.Header>
          <Accordion.Body>
            <TiposJornada />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="6">
          <Accordion.Header>Tipos de Otro Pago</Accordion.Header>
          <Accordion.Body>
            <TiposOtroPago />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="7">
          <Accordion.Header>Tipos de Régimen</Accordion.Header>
          <Accordion.Body>
            <TiposRegimen />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="8">
          <Accordion.Header>Tipos de Riego del Puesto</Accordion.Header>
          <Accordion.Body>
            <TiposRiesgoPuesto />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="9">
          <Accordion.Header>Nomina bancos</Accordion.Header>
          <Accordion.Body>
            <NominaBancos />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="10">
          <Accordion.Header>Nomina origen recursos</Accordion.Header>
          <Accordion.Body>
            <NominaOrigenRecursos />
          </Accordion.Body>
        </Accordion.Item>

        <Accordion.Item eventKey="11">
          <Accordion.Header>Nomina periocidad</Accordion.Header>
          <Accordion.Body>
            <NominaPeriocidadPagos />
          </Accordion.Body>
        </Accordion.Item>

      </Accordion>
    </>
  );

};


export default CatalogosNominaSat;
