import React from 'react';
import { Card, Button } from 'react-bootstrap';
import { loadHook } from '@utils/lattice-design'; 

// Pequeña función de ayuda para obtener valores de objetos anidados de forma segura
const getNestedValue = (obj, path) => {
  return path.split('.').reduce((acc, part) => acc && acc[part], obj);
};

const PlazaAsignadaCard = ({ plaza, onCambiarPlaza }) => {
  const [theme] = loadHook("useTheme"); 

  if (!plaza) {
    return <p>No se encontró información de la plaza asignada.</p>;
  }

  // Definimos los campos que queremos mostrar y su ruta en el objeto JSON
  const plazaFields = [
    { label: "Clave CCT", path: "centroTrabajo.claveCct" },
    { label: "Categoría", path: "categoriaPuesto" },
    { label: "Tipo de Plaza", path: "tipoPlaza.nombre" },
    { label: "Nivel del Puesto", path: "puesto.nivel" },
    { label: "Horas", path: "horas" },
    { label: "Consecutivo", path: "conPlaza" },
    { label: "Unidad", path: "unidad" },
    { label: "Sub-Unidad", path: "subUnidad" },
    { label: "Código de Pago", path: "codigoPago" },
  ];

  return (
    <Card className="shadow-sm">
      <Card.Header as="h5" className="bg-light text-dark">
        Plaza Asignada Actualmente
      </Card.Header>
      <Card.Body className="p-4">
        <Card.Title as="h4" className={`text-${theme} mb-1`}>
            {plaza.plazaConcat  || 'Plaza sin descripción'}
        </Card.Title>
        <Card.Subtitle className="mb-4 text-muted">
            {plaza.centroTrabajo?.nombre || 'Centro de Trabajo no especificado'}
        </Card.Subtitle>

        <div
          className="d-grid gap-3"
          style={{
            gridTemplateColumns: "repeat(auto-fill, minmax(250px, 1fr))",
          }}
        >
          {plazaFields.map((field, idx) => {
            const value = getNestedValue(plaza, field.path);
            return (
              <div key={idx} className="d-flex flex-column">
                <b>{field.label}</b>
                <span>{value ?? 'N/A'}</span>
              </div>
            );
          })}
        </div>

        <hr className="my-4" />
        <Button  onClick={onCambiarPlaza} className="btn btn-custom-primary">
          Cambiar Plaza
        </Button>
      </Card.Body>
    </Card>
  );
};

export default PlazaAsignadaCard;