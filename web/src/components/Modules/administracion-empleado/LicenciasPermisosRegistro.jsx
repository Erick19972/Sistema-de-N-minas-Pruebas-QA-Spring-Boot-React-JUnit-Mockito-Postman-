import React, { useState, useEffect } from 'react';
import './LicenciasPermisos.css';
import Card from '@utilitiesComponents/card/Card';


function LicenciasPermisos() {
  const [tipoIncidencia, setTipoIncidencia] = useState('Permiso');

  const [fechaInicio, setFechaInicio] = useState(new Date(2025, 3, 11)); 
  const [fechaTermino, setFechaTermino] = useState(new Date(2025, 3, 12)); 

  const [fechaInicioInput, setFechaInicioInput] = useState('11/04/2025');
  const [fechaTerminoInput, setFechaTerminoInput] = useState('12/04/2025');

  const [horas, setHoras] = useState(''); 
  const [motivo, setMotivo] = useState('');
  const [observaciones, setObservaciones] = useState('');

  const [dato1, setDato1] = useState(''); 
  const [dato2, setDato2] = useState(''); 

  const [currentMonth, setCurrentMonth] = useState(new Date(2025, 3)); 
  const [selectedStartDate, setSelectedStartDate] = useState(new Date(2025, 3, 11));
  const [selectedEndDate, setSelectedEndDate] = useState(new Date(2025, 3, 12));
  const [selectingStartDate, setSelectingStartDate] = useState(true);


  const parseDateInput = (value) => {
    const regex = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/; 
    const match = regex.exec(value.trim());
    if (!match) return null;

    const day = parseInt(match[1], 10);
    const month = parseInt(match[2], 10) - 1; 
    const year = parseInt(match[3], 10);

    const date = new Date(year, month, day);
    return isNaN(date.getTime()) ? null : date;
  };

  useEffect(() => {
    setCurrentMonth(
      new Date(selectedStartDate.getFullYear(), selectedStartDate.getMonth())
    );
  }, [selectedStartDate]);

  const changeMonth = (increment) => {
    const newMonth = new Date(currentMonth);
    newMonth.setMonth(currentMonth.getMonth() + increment);
    setCurrentMonth(newMonth);
  };

  const selectDate = (day) => {
    const newDate = new Date(
      currentMonth.getFullYear(),
      currentMonth.getMonth(),
      day
    );

    if (selectingStartDate) {
      setSelectedStartDate(newDate);
      setFechaInicio(newDate);
      setFechaInicioInput(newDate.toLocaleDateString('es-MX'));
      setSelectingStartDate(false);
    } else {
      if (newDate >= selectedStartDate) {
        setSelectedEndDate(newDate);
        setFechaTermino(newDate);
        setFechaTerminoInput(newDate.toLocaleDateString('es-MX'));
        setSelectingStartDate(true);
      } else {
        alert('La fecha de término no puede ser anterior a la fecha de inicio.');
      }
    }
  };

  const handleSubmit = () => {
    console.log({
      tipoIncidencia,
      fechaInicio: fechaInicio.toISOString().split('T')[0], 
      fechaTermino: fechaTermino.toISOString().split('T')[0],
      horas,
      motivo,
      observaciones,
      dato1, 
      dato2, 
    });
    // BE
  };

  const daysInMonth = new Date(
    currentMonth.getFullYear(),
    currentMonth.getMonth() + 1,
    0
  ).getDate();
  const firstDayOfMonth = new Date(
    currentMonth.getFullYear(),
    currentMonth.getMonth(),
    1
  ).getDay(); 
  const monthName = currentMonth.toLocaleString('es-MX', { month: 'long' });
  const year = currentMonth.getFullYear();

  const days = [];
  for (let i = 0; i < firstDayOfMonth; i++) days.push(<td key={`e-${i}`} />);
  for (let i = 1; i <= daysInMonth; i++) {
    const currentDate = new Date(year, currentMonth.getMonth(), i);

    const isSelectedStart =
      selectedStartDate &&
      currentDate.toDateString() === selectedStartDate.toDateString();
    const isSelectedEnd =
      selectedEndDate &&
      currentDate.toDateString() === selectedEndDate.toDateString();
    const isInRange =
      selectedStartDate &&
      selectedEndDate &&
      currentDate >= selectedStartDate &&
      currentDate <= selectedEndDate;
    const isToday =
      new Date().toDateString() === currentDate.toDateString();

    days.push(
      <td
        key={i}
        className={`${isSelectedStart ? 'selected-start' : ''} ${
          isSelectedEnd ? 'selected-end' : ''
        } ${isInRange ? 'in-range' : ''} ${isToday ? 'today' : ''}`}
        onClick={() => selectDate(i)}
      >
        {i}
      </td>
    );
  }

  const weeks = [];
  for (let i = 0; i < days.length; i += 7)
    weeks.push(<tr key={i}>{days.slice(i, i + 7)}</tr>);

  return (
    <Card title='Licencias y Permisos Registrados'>
      <div className='licencias-permisos-container'>
        <h1>Licencias y Permisos</h1>

        <div className='main-container'>
          {/* ---------- Formulario ---------- */}
          <div className='form-data-container'>
            <h2>Licencias y Permisos</h2>

            <div className='form-group'>
              <label htmlFor='tipoIncidencia'>Tipo de Incidencia:</label>
              <select
                id='tipoIncidencia'
                value={tipoIncidencia}
                onChange={(e) => setTipoIncidencia(e.target.value)}
              >
                <option>Permiso</option>
                <option>Económico</option>
                <option>Temporal</option>
                <option>Baja definitiva</option>
              </select>
            </div>

            {/* ---- Fecha Inicio ---- */}
            <div className='form-group'>
              <label htmlFor='fechaInicio'>Fecha de Inicio:</label>
              <input
                type='text'
                placeholder='dd/mm/yyyy'
                id='fechaInicio'
                value={fechaInicioInput}
                onChange={(e) => setFechaInicioInput(e.target.value)}
                onBlur={() => {
                  const d = parseDateInput(fechaInicioInput);
                  if (d) {
                    setFechaInicio(d);
                    setSelectedStartDate(d);
                    if (d > fechaTermino) {
                      setFechaTermino(d);
                      setSelectedEndDate(d);
                      setFechaTerminoInput(d.toLocaleDateString('es-MX'));
                    }
                  } else {
                    alert('Formato inválido. Usa dd/mm/yyyy');
                    setFechaInicioInput(
                      fechaInicio.toLocaleDateString('es-MX')
                    );
                  }
                }}
              />
            </div>

            <div className='form-group'>
              <label htmlFor='fechaTermino'>Fecha de Término:</label>
              <input
                type='text'
                placeholder='dd/mm/yyyy'
                id='fechaTermino'
                value={fechaTerminoInput}
                onChange={(e) => setFechaTerminoInput(e.target.value)}
                onBlur={() => {
                  const d = parseDateInput(fechaTerminoInput);
                  if (d && d >= fechaInicio) {
                    setFechaTermino(d);
                    setSelectedEndDate(d);
                  } else {
                    alert(
                      'Formato inválido o la fecha de término es anterior a la de inicio.'
                    );
                    setFechaTerminoInput(
                      fechaTermino.toLocaleDateString('es-MX')
                    );
                  }
                }}
              />
            </div>

            <div className='form-group'>
              <label htmlFor='horas'>Horas:</label>
              <input
                type='number' 
                id='horas'
                value={horas}
                onChange={(e) => setHoras(e.target.value)}
                placeholder='Ej. 8' 
              />
            </div>

            <div className='form-group full-width'>
              <label htmlFor='motivo'>Motivo:</label>
              <input
                type='text'
                id='motivo'
                value={motivo}
                onChange={(e) => setMotivo(e.target.value)}
              />
            </div>

            <div className='form-group full-width'>
              <label htmlFor='observaciones'>Observaciones:</label>
              <textarea
                id='observaciones'
                value={observaciones}
                onChange={(e) => setObservaciones(e.target.value)}
              />
            </div>

            <div className='form-group'>
              <label htmlFor='dato1'>Dato:</label>
              <input 
                type='text' 
                id='dato1' 
                value={dato1} 
                onChange={(e) => setDato1(e.target.value)} 
                placeholder='Ingresa el dato' 
              />
            </div>

            <div className='form-group'>
              <label htmlFor='dato2'>Dato:</label>
              <input 
                type='text' 
                id='dato2' 
                value={dato2} 
                onChange={(e) => setDato2(e.target.value)} 
                placeholder='Ingresa el dato ' 
              />
            </div>
          </div>

          <div className='calendar-section'>
            <div className='calendar-header'>
              <button onClick={() => changeMonth(-1)}>&lt;</button>
              <h2>{`${monthName.charAt(0).toUpperCase() + monthName.slice(1)} ${year}`}</h2>
              <button onClick={() => changeMonth(1)}>&gt;</button>
            </div>

            <table>
              <thead>
                <tr>
                  <th>Dom</th>
                  <th>Lun</th>
                  <th>Mar</th>
                  <th>Mié</th>
                  <th>Jue</th>
                  <th>Vie</th>
                  <th>Sáb</th>
                </tr>
              </thead>
              <tbody>{weeks}</tbody>
            </table>

            <div className='calendar-legend'>
              <div className='legend-item'>
                <span className='legend-color inhabilitado' />
                <span>Días Inhábiles</span>
              </div>
              <div className='legend-item'>
                <span className='legend-color permiso' />
                <span>Permisos</span>
              </div>
              <div className='legend-item'>
                <span className='legend-color licencia' />
                <span>Licencias</span>
              </div>
              <div className='legend-item'>
                <span className='legend-color vacaciones' />
                <span>Vacaciones</span>
              </div>
            </div>
          </div>
        </div>

        <button className='solicitar-button' onClick={handleSubmit}>
          Solicitar
        </button>
      </div>
    </Card>
  );
}

export default LicenciasPermisos;