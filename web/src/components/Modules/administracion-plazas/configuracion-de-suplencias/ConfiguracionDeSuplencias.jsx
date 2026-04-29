import Card from '../../../utilities/card/Card';
import React, { useState } from 'react';

const SuplenciaForm = () => {
  const [fechaInicio, setFechaInicio] = useState('');
  const [fechaFin, setFechaFin] = useState('');
  const [criteriosActivacion, setCriteriosActivacion] = useState('');
  const [criteriosCancelacion, setCriteriosCancelacion] = useState('');
  const [fechaReincorporacion, setFechaReincorporacion] = useState('');
  const [errores, setErrores] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();

    if (!fechaInicio || !fechaFin || !criteriosActivacion || !criteriosCancelacion) {
      setErrores('Por favor, complete todos los campos.');
      return;
    }

    if (new Date(fechaInicio) > new Date(fechaFin)) {
      setErrores('La fecha de inicio no puede ser posterior a la de fin.');
      return;
    }

    console.log('Suplencia configurada:', {
      fechaInicio,
      fechaFin,
      criteriosActivacion,
      criteriosCancelacion,
      fechaReincorporacion,
    });

    setFechaInicio('');
    setFechaFin('');
    setCriteriosActivacion('');
    setCriteriosCancelacion('');
    setFechaReincorporacion('');
    setErrores('');
  };

  return (
    <div className="form-container">
      <Card title="Configurar Suplencia Automática">
      <form onSubmit={handleSubmit}>
        <div className="domicilio-container">
          <div>
            <label>Fecha de inicio</label>
            <input
              type="date"
              value={fechaInicio}
              onChange={(e) => setFechaInicio(e.target.value)}
              required
            />
          </div>
          <div>
            <label>Fecha de fin</label>
            <input
              type="date"
              value={fechaFin}
              onChange={(e) => setFechaFin(e.target.value)}
              required
            />
          </div>
        </div>
        <div className="domicilio-container">
          <div>
            <label>Criterios de activación</label>
            <input
              type="text"
              value={criteriosActivacion}
              onChange={(e) => setCriteriosActivacion(e.target.value)}
              required
            />
          </div>
          <div>
            <label>Criterios de cancelación</label>
            <input
              type="text"
              value={criteriosCancelacion}
              onChange={(e) => setCriteriosCancelacion(e.target.value)}
              required
            />
          </div>
        </div>
        <div>
          <label>Fecha de reincorporación (opcional)</label>
          <input
            type="date"
            value={fechaReincorporacion}
            onChange={(e) => setFechaReincorporacion(e.target.value)}
          />
        </div>
        {errores && <div className="error">{errores}</div>}
        <button className="btn btn-custom-primary" type="button" onClick={() => setFechaInicio('')}>Cancelar</button>
        <button className="btn btn-custom-primary" type="submit">Registrar Movimiento</button>
      </form>
      </Card>
    </div>
  );
};

export default SuplenciaForm;
