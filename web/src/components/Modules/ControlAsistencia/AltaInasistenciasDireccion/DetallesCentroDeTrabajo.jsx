import { Badge, Button } from "react-bootstrap";
import Card from "@utilitiesComponents/card/Card";
import Swal from "sweetalert2";

export default function DetallesCentroDeTrabajo({
  currentCCT,
  setCurrentCCT,
}) {
  const handleNotificacionIncidencias = () => {
    let faltas = 0;

    // Detecta incidencias o faltas según el tipo de dato
    if (Array.isArray(currentCCT?.incidencias)) {
      faltas = currentCCT.incidencias.length;
    } else if (
      currentCCT?.incidencias !== undefined &&
      !Number.isNaN(Number(currentCCT.incidencias))
    ) {
      faltas = Number(currentCCT.incidencias);
    } else if (
      currentCCT?.faltas !== undefined &&
      !Number.isNaN(Number(currentCCT.faltas))
    ) {
      faltas = Number(currentCCT.faltas);
    }

    // Muestra alerta según haya incidencias o no
    if (faltas > 0) {
      Swal.fire({
        title: "Incidencias detectadas",
        text: `El periodo de reporte se cerrará con ${faltas} faltas reportadas.`,
        icon: "warning",
        confirmButtonText: "Aceptar",
      });
    } else {
      Swal.fire({
        title: "Sin incidencias",
        text: "El periodo de reporte se cerrará sin faltas reportadas.",
        icon: "success",
        confirmButtonText: "Aceptar",
      });
    }
  };

  if (!currentCCT) {
    return (
      <Card title="Detalles Centro de Trabajo">
        <p>Selecciona un Centro de Trabajo</p>
      </Card>
    );
  }

  return (
    // 👇 Este div hace que ocupe todo el espacio disponible en el grid
    <div className="w-100" style={{ transition: "all 0.3s ease" }}>
      <Card
        title="Detalles Centro de Trabajo"
        close
        onClose={() => setCurrentCCT(null)}
        className="w-100 h-100"
        style={{
          width: "100%",
          minHeight: "100%",
        }}
      >
        <div className="px-4 py-3 h-100 d-flex flex-column justify-content-between">
          {/* Información del centro */}
          <div>
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h4 className="mb-0 fw-bold">{currentCCT.nombre}</h4>
              <Badge bg="primary">{currentCCT.claveCct}</Badge>
            </div>

            <div className="small d-flex flex-column gap-2">
              <div className="d-flex gap-2">
                <strong>Zona:</strong>
                <span>{`${currentCCT.zonaEscolar} - ${currentCCT.cctZona}`}</span>
              </div>
              <div className="d-flex gap-2">
                <strong>Domicilio:</strong>
                <span>{`${currentCCT.colonia}, ${currentCCT.localidad}, ${currentCCT.municipio} - ${currentCCT.codPostal}`}</span>
              </div>
              <div className="d-flex gap-2">
                <strong>Teléfono:</strong>
                <span>{"--"}</span>
              </div>
              <div className="d-flex gap-2">
                <strong>Director(a):</strong>
                <span>{"--"}</span>
              </div>
            </div>
          </div>

          {/* Botón al final */}
          <div className="d-flex justify-content-end text-center mt-4">
            <Button
              variant="warning"
              onClick={handleNotificacionIncidencias}
              className="px-4 fw-semibold"
            >
              Notificación de incidencias
            </Button>
          </div>
        </div>
      </Card>
    </div>
  );
}
