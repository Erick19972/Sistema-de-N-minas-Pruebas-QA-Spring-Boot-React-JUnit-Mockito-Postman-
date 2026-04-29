import { useState } from "react";
import Card from "@utilitiesComponents/card/Card";

const formatos = [
  { id: 1, nombre: "Actualización de cédulas de beneficiarios", archivo: "cedula_beneficiarios.pdf" },
  { id: 2, nombre: "Solicitudes de beca", archivo: "solicitud_beca.pdf" },
  { id: 3, nombre: "Gestión de bajas laborales", archivo: "baja_laboral.pdf" },
  { id: 4, nombre: "Permisos económicos", archivo: "permisos_economicos.pdf" },
  { id: 5, nombre: "Gestión de cuentas bancarias", archivo: "gestion_cuentas.pdf" }
];

export default function DescargaFormatos() {
  const [formatoSeleccionado, setFormatoSeleccionado] = useState("");

  const manejarDescarga = () => {
    if (!formatoSeleccionado) {
      alert("Por favor, selecciona un formato");
      return;
    }

    console.log(`Descarga registrada: ${formatoSeleccionado}`);

    let rutaDescarga = `/descargas/${formatoSeleccionado}`;

    // Verifica si el formato seleccionado es "Solicitudes de beca"
    if (formatoSeleccionado === "solicitud_beca.pdf") {
      rutaDescarga = "http://localhost:8000/solicitud.pdf";
    }

    // Crea el enlace de descarga
    const link = document.createElement("a");
    link.href = rutaDescarga;

    // Para la descarga
    link.download = formatoSeleccionado;

    // Abre en una nueva pestaña
    link.target = "_blank";

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="flex flex-col items-center p-6 bg-gray-100 rounded-lg shadow-lg max-w-md mx-auto">
      <Card title="Formatos">
        <h2 className="text-xl font-semibold mb-4">Descarga de Formatos</h2>
        <select
          className="w-full p-2 border border-gray-300 rounded-md"
          value={formatoSeleccionado}
          onChange={(e) => setFormatoSeleccionado(e.target.value)}
        >
          <option value="">Selecciona un formato</option>
          {formatos.map((formato) => (
            <option key={formato.id} value={formato.archivo}>
              {formato.nombre}
            </option>
          ))}
        </select>
        <button
          className="mt-4 bg-blue-500 text-white px-4 py-2 rounded-md hover:bg-blue-600"
          onClick={manejarDescarga}
        >
          Descargar
        </button>
      </Card>
    </div>
  );
}
