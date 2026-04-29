import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Button } from "react-bootstrap";
import ButtonSelector from "@common/ButtonSelector";
import FormularioConceptosPorOficios from './Form';
import Card from '@utilitiesComponents/card/Card';
import AltaMasiva from "./AltaMasiva";
import { FaUsers, FaEdit } from "react-icons/fa";

const AltaDeIncidencias = () => {
  const navigate = useNavigate();
  const [vistaActual, setVistaActual] = useState('individual');
  const [pasoMasivo, setPasoMasivo] = useState('seleccion');
  const [empleadosSeleccionados, setEmpleadosSeleccionados] = useState([]);

  const opcionesDeVista = [
    { label: 'INDIVIDUAL', value: 'individual' },
    { label: 'MASIVO', value: 'masivo' }
  ];

  const handleAceptarMasivo = (empleados) => {
    setEmpleadosSeleccionados(empleados);
    setPasoMasivo('formulario');
  };

  const handleCancelarMasivo = () => {
    setEmpleadosSeleccionados([]);
    setPasoMasivo('seleccion');
  };

  const renderContent = () => {
    if (vistaActual === 'individual') {
      return <FormularioConceptosPorOficios />;
    }

    if (vistaActual === 'masivo') {
      if (pasoMasivo === 'seleccion') {
        return (
          <AltaMasiva
            empleadosYaSeleccionados={empleadosSeleccionados}
            onAceptar={handleAceptarMasivo}
            onCancelar={() => navigate('/nomina/alta-de-incidencias')}
          />
        );
      }
      if (pasoMasivo === 'formulario') {
        return (
         <>
            <div className="d-flex justify-content-between align-items-center p-3 mb-4 bg-light rounded border">
                <div className="d-flex align-items-center text-primary">
                    <FaUsers size="1.5em" className="me-2" />
                    <span className="fw-bold">
                        Incidencia para {empleadosSeleccionados.length} empleados seleccionados.
                    </span>
                </div>
                <Button variant="outline-primary" size="sm" onClick={() => setPasoMasivo('seleccion')}>
                    <FaEdit className="me-2" />
                    Modificar Selección
                </Button>
            </div>
            <FormularioConceptosPorOficios
              isMasivo={true}
              empleadosParaCarga={empleadosSeleccionados}
              onCancelMasivo={handleCancelarMasivo}
            />
          </>
        );
      }
    }
    return null;
  };

  return (
    <Card title="Alta de Incidencias">
      <div className="mb-4 d-flex gap-3">
        <ButtonSelector
          options={opcionesDeVista}
          value={vistaActual}
          onChange={(valor) => setVistaActual(valor)}
          disabled={pasoMasivo === 'formulario'}
        />
      </div>
      <div>
        {renderContent()}
      </div>
    </Card>
  );
}

export default AltaDeIncidencias;
