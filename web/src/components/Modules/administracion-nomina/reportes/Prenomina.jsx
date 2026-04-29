import React, { useState } from "react";
import Registros from "@modulesComponents/Nomina/Registros";
import Swal from "sweetalert2";
import nominaControllerService from "@services/nominas/nominaController.service";

//Función para descargar el archivo
const downloadFile = (blob, filename) => {
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.style.display = "none";
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  window.URL.revokeObjectURL(url);
  document.body.removeChild(a);
};

const GenerarReportePrenomina = () => {
  const [selectedRecords, setSelectedRecords] = useState([]);

  const handleGenerarReporte = async () => {
    if (selectedRecords.length === 0) {
      Swal.fire({
        icon: "warning",
        title: "Selección vacía",
        text: "Por favor, selecciona al menos un registro de la tabla.",
      });
      return;
    }
    Swal.fire({
      title: "Procesando Solicitud...",
      text: `Obteniendo empleados de ${selectedRecords.length} cálculo(s) seleccionado(s).`,
      allowOutsideClick: false,
      showConfirmButton: false,
      didOpen: () => {
        Swal.showLoading();
      },
    });

    try {
      const jobIds = selectedRecords.map((reg) => reg.jobId);
      const payloadJobs = {
        filtros: [
          {
            campo: "jobId",
            operador: "in",
            valor: jobIds.join(","),
          }
        ]
      };
      const results = await nominaControllerService.getEmpleadosPorJobIds(payloadJobs);
      const allEmpleados = results && results.content && Array.isArray(results.content)
        ? results.content.map((emp) => emp.numeroEmpleado) 
        : [];
      const uniqueEmpleados = [...new Set(allEmpleados)];
      if (uniqueEmpleados.length === 0) {
        Swal.fire(
          "Error",
          "No se encontraron empleados en los cálculos seleccionados.",
          "error"
        );
        return;
      }
      const payload = {
        filtros: [
          {
            campo: "numeroEmpleado",
            operador: "IN",
            valor: uniqueEmpleados.join(","),
          },
        ],
      };

      Swal.update({
        text: `Generando reporte para ${uniqueEmpleados.length} empleados...`,
      });
      const pdfBlob = await nominaControllerService.generarReportePrenomina(
        payload
      );

      if (pdfBlob) {
        downloadFile(pdfBlob, "Reporte_Prenomina.pdf");
        Swal.fire(
          "¡Éxito!",
          "El reporte de prenómina se ha descargado.",
          "success"
        );
      } else {
        throw new Error("El servicio no devolvió un archivo.");
      }
    } catch (error) {
      console.error("Error generando el reporte:", error);
      Swal.fire(
        "Error",
        "Ocurrió un error al generar el reporte. Revisa la consola.",
        "error"
      );
    }
  };

  return (
    <Registros
      title="Generar Reporte de Prenómina"
      hideEstatusFilter={true}
      showReportButton={true}
      onReportButtonClick={handleGenerarReporte}
      onSelectionChange={setSelectedRecords}
      defaultBusinessStatus="PRE_NOMINA"
    />
  );
};

export default GenerarReportePrenomina;
