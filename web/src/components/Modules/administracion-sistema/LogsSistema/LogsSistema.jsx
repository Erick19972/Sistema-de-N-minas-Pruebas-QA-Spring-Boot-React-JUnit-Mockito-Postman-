import React, { useState, useMemo } from 'react';
import { VerticalTimeline, VerticalTimelineElement } from 'react-vertical-timeline-component';
import 'react-vertical-timeline-component/style.min.css';
import { FaUserCircle, FaLaptop, FaEdit, FaFileDownload, FaSignInAlt, FaSignOutAlt, FaExclamationCircle } from 'react-icons/fa';
import Card from '@utilitiesComponents/card/Card'; 

import './LogsSistema.css'; 

const LogsSistema = () => {
  const [query, setQuery] = useState("");
  const [filter, setFilter] = useState("todos");

  // JSON de datos de prueba
  const logsData = [
    {
      ID: '001',
      Usuario: 'juan.perez',
      'Fecha y Hora': '2025-07-04 10:00:00',
      Pantalla: 'Login',
      'Tipo de Movimiento': 'Inicio de Sesión',
      Datos: 'IP: 192.168.1.1',
    },
    {
      ID: '002',
      Usuario: 'ana.gomez',
      'Fecha y Hora': '2025-07-04 10:05:30',
      Pantalla: 'Dashboard',
      'Tipo de Movimiento': 'Acceso a Módulo',
      Datos: 'Módulo: Reportes',
    },
    {
      ID: '003',
      Usuario: 'carlos.ruiz',
      'Fecha y Hora': '2025-07-04 10:15:45',
      Pantalla: 'Configuración',
      'Tipo de Movimiento': 'Modificación de Datos',
      Datos: 'Usuario ID: 123, Campo: email',
    },
    {
      ID: '004',
      Usuario: 'maria.lopez',
      'Fecha y Hora': '2025-07-04 10:20:10',
      Pantalla: 'Usuarios',
      'Tipo de Movimiento': 'Creación de Registro',
      Datos: 'Nuevo Usuario: pedro.garcia',
    },
    {
      ID: '005',
      Usuario: 'pedro.sanchez',
      'Fecha y Hora': '2025-07-04 10:25:00',
      Pantalla: 'Login',
      'Tipo de Movimiento': 'Intento de Sesión Fallido',
      Datos: 'Usuario: pedro.sanchez, Error: Contraseña inválida',
    },
    {
      ID: '006',
      Usuario: 'laura.martin',
      'Fecha y Hora': '2025-07-04 10:30:15',
      Pantalla: 'Pedidos',
      'Tipo de Movimiento': 'Consulta',
      Datos: 'Filtro: Activos, Cantidad: 50',
    },
    {
      ID: '007',
      Usuario: 'juan.perez',
      'Fecha y Hora': '2025-07-04 10:40:00',
      Pantalla: 'Logout',
      'Tipo de Movimiento': 'Cierre de Sesión',
      Datos: 'Duración: 40 min',
    },
    {
      ID: '008',
      Usuario: 'ana.gomez',
      'Fecha y Hora': '2025-07-04 10:45:20',
      Pantalla: 'Dashboard',
      'Tipo de Movimiento': 'Acceso a Módulo',
      Datos: 'Módulo: Estadísticas',
    },
    {
      ID: '009',
      Usuario: 'maria.lopez',
      'Fecha y Hora': '2025-07-04 10:50:05',
      Pantalla: 'Reportes',
      'Tipo de Movimiento': 'Descarga de Archivo',
      Datos: 'Archivo: reporteVentas.xlsx',
    },
    {
      ID: '010',
      Usuario: 'carlos.ruiz',
      'Fecha y Hora': '2025-07-04 11:00:00',
      Pantalla: 'Ajustes',
      'Tipo de Movimiento': 'Configuración de Sistema',
      Datos: 'Cambio: zona horaria',
    },
  ];

  // Filtrado
  const filteredLogs = useMemo(() => {
    return logsData
      .filter((log) => filter === "todos" || log['Tipo de Movimiento'].toLowerCase().includes(filter))
      .filter((log) => {
        if (!query) return true;
        const q = query.toLowerCase();
        return (
          log.Usuario.toLowerCase().includes(q) ||
          log['Tipo de Movimiento'].toLowerCase().includes(q) ||
          log.Pantalla.toLowerCase().includes(q) ||
          log.Datos.toLowerCase().includes(q)
        );
      });
  }, [logsData, query, filter]);

  // ícono
  const getIconForMovement = (movement) => {
    const lowerCaseMovement = movement.toLowerCase();
    const iconProps = { color: "white", size: 20 }; 

    if (lowerCaseMovement.includes('inicio de sesión')) return <FaSignInAlt {...iconProps} />;
    if (lowerCaseMovement.includes('cierre de sesión')) return <FaSignOutAlt {...iconProps} />;
    if (lowerCaseMovement.includes('modificación') || lowerCaseMovement.includes('configuración')) return <FaEdit {...iconProps} />;
    if (lowerCaseMovement.includes('descarga')) return <FaFileDownload {...iconProps} />;
    if (lowerCaseMovement.includes('creación')) return <FaUserCircle {...iconProps} />;
    if (lowerCaseMovement.includes('fallido')) return <FaExclamationCircle {...iconProps} />;
    return <FaLaptop {...iconProps} />;
  };

  {/*const getColorForMovement = (movement) => {
    const lowerCaseMovement = movement.toLowerCase();
    if (lowerCaseMovement.includes('fallido')) return '#dc3545';
    return '#7B241C'; 
  }; */}

  return (
    <div className="logs-sistema-full-page-container">
      <div className="logs-sistema-container">
        <h1 className="logs-sistema-title">Logs de Sistema</h1>

        <div className="flex gap-3 mb-4 logs-controls">
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Buscar por usuario, movimiento, etc..."
            className="px-3 py-2 border rounded-md"
          />

          <select
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
            className="px-3 py-2 border rounded-md"
          >
            <option value="todos">Todos</option>
            <option value="inicio de sesión">Inicio de Sesión</option>
            <option value="cierre de sesión">Cierre de Sesión</option>
            <option value="modificación">Modificaciones</option>
            <option value="configuración">Configuración</option>
            <option value="creación">Creación</option>
            <option value="descarga">Descargas</option>
            <option value="fallido">Fallidos</option>
          </select>
        </div>

        <Card className="logs-section-card" title="Listado de Logs">
          {/*<VerticalTimeline animate={true}>
            {filteredLogs.map((log) => (
              <VerticalTimelineElement
                key={log.ID}
                contentStyle={{ 
                  background: 'white', 
                  color: '#333',
                  borderTop: `3px solid ${getColorForMovement(log['Tipo de Movimiento'])}`
                }}
                contentArrowStyle={{ borderRight: '7px solid  #f4f4f4' }}
                date={log['Fecha y Hora']}
                iconStyle={{ 
                  background: getColorForMovement(log['Tipo de Movimiento']), 
                  color: '#fff',
                  boxShadow: '0 0 0 4px #e9ecef, inset 0 2px 0 rgba(0,0,0,.08), 0 3px 0 4px rgba(0,0,0,.05)'
                }}
                icon={getIconForMovement(log['Tipo de Movimiento'])}
              >
                <h3 className="vertical-timeline-element-title" style={{ color: '#212529' }}>{log['Tipo de Movimiento']}</h3>
                <h4 className="vertical-timeline-element-subtitle" style={{ color: '#6c757d' }}>{log.Usuario}</h4>
                <p>
                  <span style={{ fontWeight: 'bold' }}>Pantalla:</span> {log.Pantalla} <br />
                  <span style={{ fontWeight: 'bold' }}>Datos:</span> {log.Datos}
                </p>
              </VerticalTimelineElement>
            ))}
          </VerticalTimeline> */}
        </Card>
      </div>
    </div>
  );
};

export default LogsSistema;
