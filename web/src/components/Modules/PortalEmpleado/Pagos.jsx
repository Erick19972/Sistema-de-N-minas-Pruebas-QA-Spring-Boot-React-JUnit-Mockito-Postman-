import React, { useState, useRef, useEffect, useCallback } from "react";
import "react-datepicker/dist/react-datepicker.css";
import Card from "@utilitiesComponents/card/Card";
import "./Pagos.css";
import { useNavigate } from "react-router-dom";
import TableContainer from "@common/TableContainer";
import ReportePagoDetalle from "./ReportePagoDetalle";
import { Button, Dropdown, Modal } from "react-bootstrap";
import Swal from "sweetalert2";
import { BsThreeDots } from "react-icons/bs";
import pagosService from "@services/pagos.service";
import FiltrosPagos from "./FiltroPagos";
import { axiosInstance } from "@utils/axios.config";

function PantallaBusquedaConTailwind() {
  const [pagos, setPagos] = useState([]);
  const [loading, setLoading] = useState(false);
  const [haBuscado, setHaBuscado] = useState(false);
  const [selectedPago, setSelectedPago] = useState(null);

  const [filtros, setFiltros] = useState({
    nombre: "",
    rfc: "",
    claveCct: "",
    numeroEmpleado: "",
    desde: { valor: "", operador: ">=" },
    hasta: { valor: "", operador: "<=" },
    status: "",
  });

  const [paginationInfo, setPaginationInfo] = useState({
    currentPage: 0,
    totalPages: 0,
    totalElements: 0,
    size: 10,
  });
  const [expandedRow, setExpandedRow] = useState({ id: null, type: null });
  const [expandedDetailId, setExpandedDetailId] = useState(null);

  const navigate = useNavigate();

  const handleBuscar = useCallback(
    async (page = 0) => {
      if (!haBuscado) setHaBuscado(true);
      setSelectedPago(null);

      const userFiltros = { ...filtros };
      const hasUserFilters = Object.values(userFiltros).some((val) => {
        if (typeof val === "object" && val !== null) return val.valor !== "";
        return val !== "";
      });

      // if (!hasUserFilters) {
      //   Swal.fire(
      //     "Búsqueda vacía",
      //     "Por favor, ingresa al menos un filtro para buscar.",
      //     "info"
      //   );
      //   return;
      // }

      setLoading(true);
      const filtrosParaApi = [];

      const textFilters = {
        nombre: "like",
        rfc: "like",
        claveCct: "like",
        numeroEmpleado: "=",
      };

      Object.entries(textFilters).forEach(([campo, operador]) => {
        if (filtros[campo]) {
          filtrosParaApi.push({ campo, operador, valor: filtros[campo] });
        }
      });
      if (filtros.desde && filtros.desde.valor) {
        filtrosParaApi.push({
          campo: "desde",
          operador: filtros.desde.operador,
          valor: filtros.desde.valor,
        });
      }

      if (filtros.hasta && filtros.hasta.valor) {
        filtrosParaApi.push({
          campo: "hasta",
          operador: filtros.hasta.operador,
          valor: filtros.hasta.valor,
        });
      }
      if (filtros.status == "") {
        filtrosParaApi.push({
          campo: "status",
          operador: "!=",
          valor: "PRE_NOMINA",
        });
      } else {
        filtrosParaApi.push({
          campo: "status",
          operador: "in",
          valor: filtros.status,
        });
      }

      const body = { filtros: filtrosParaApi };
      try {
        const data = await pagosService.getPayrolls(
          body,
          page,
          paginationInfo.size
        );
        const pagosEncontrados = data.content || [];
        setPagos(pagosEncontrados);
        if (pagosEncontrados.length === 0) {
          Swal.fire(
            "Sin resultados",
            "No se encontraron pagos que coincidan con los filtros de búsqueda.",
            "info"
          );
        }
        setPagos(data.content || []);
        setPaginationInfo({
          currentPage: data.number,
          totalPages: data.totalPages,
          totalElements: data.totalElements,
          size: data.size,
        });
      } catch (error) {
        console.error("Error al buscar los pagos:", error);
        setPagos([]);
        Swal.fire(
          "Error",
          "No se pudieron obtener los pagos. Inténtalo de nuevo.",
          "info"
        );
      } finally {
        setLoading(false);
      }
    },
    [filtros, haBuscado, paginationInfo.size]
  );

  const handleRowToggle = (e, pago, type) => {
    e.stopPropagation();
    setSelectedPago(pago);
    setExpandedDetailId(null);
    setExpandedRow((prev) =>
      prev.id === pago.id && prev.type === type
        ? { id: null, type: null }
        : { id: pago.id, type }
    );
  };

  const handleNameClick = (e, pago) => {
    e.stopPropagation();
    setSelectedPago(pago);
    setExpandedRow({ id: null, type: null });
    setExpandedDetailId((prevId) => (prevId === pago.id ? null : pago.id));
  };

  const handleRowClick = (pago) => {
    setSelectedPago((prevSelected) =>
      prevSelected?.id === pago.id ? null : pago
    );
    setExpandedDetailId(null);
    setExpandedRow({ id: null, type: null });
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < paginationInfo.totalPages) {
      handleBuscar(newPage);
    }
  };

  const handleMarcarPagoIndividualEnDemasia = async (pago) => {
    const confirmacion = await Swal.fire({
      title: "¿Estás seguro?",
      text: `Se marcará el pago de ${pago.nombre} ${
        pago.primerApellido
      } (Cheque: ${
        pago.cheque || "N/A"
      }) y todos sus conceptos como "PAGO_DEMASIA".`,
      icon: "warning",
      showCancelButton: true,
      confirmButtonColor: "#3085d6",
      cancelButtonColor: "#d33",
      confirmButtonText: "Sí, marcar",
      cancelButtonText: "Cancelar",
    });

    if (confirmacion.isConfirmed) {
      try {
        setLoading(true);
        const pagoId = pago.id;
        const conceptosIds = pago.conceptos
          ? pago.conceptos.map((c) => c.id)
          : [];
        await pagosService.actualizarStatusPagoYConceptos(
          pagoId,
          conceptosIds,
          "PAGO_DEMASIA"
        );
        setPagos((pagosActuales) =>
          pagosActuales.map((p) =>
            p.id === pagoId ? { ...p, status: "PAGO_DEMASIA" } : p
          )
        );
        Swal.fire(
          "¡Actualizado!",
          "El estatus del pago y sus conceptos ha sido cambiado a PAGO_DEMASIA.",
          "success"
        );
      } catch (error) {
        console.error("Error al marcar pago individual en demasía:", error);
        Swal.fire(
          "Error",
          "No se pudo actualizar el estatus del pago. Por favor, inténtalo de nuevo.",
          "error"
        );
      } finally {
        setLoading(false);
      }
    }
  };

  const handleReportePorConepto = (pago) => {
    if (pago && pago.conceptos) {
      navigate("/pagos/reporte-conceptos-estatales", {
        state: {
          pagoSeleccionado: pago,
          conceptos: pago.conceptos,
          empleado: {
            nombre: `${pago.nombre} ${pago.primerApellido} ${pago.segundoApellido}`,
            rfc: pago.rfc,
            numeroEmpleado: pago.numeroEmpleado,
          },
        },
      });
    } else {
      Swal.fire(
        "",
        "Debe seleccionar un pago para generar el reporte.",
        "info"
      );
    }
  };

  const formatCurrencyForPayload = (amount) => {
    const number = parseFloat(amount);
    return isNaN(number) ? "0.00" : number.toFixed(2);
  };

  const handleExportarPDF = async (pagoSeleccionado) => {
    if (!pagoSeleccionado) {
      Swal.fire("", "No hay datos del pago para generar el PDF.", "info");
      return;
    }

    const payload = {
      fecha: new Date().toLocaleDateString("es-MX"),
      nombre: `${pagoSeleccionado.nombre || ""} ${
        pagoSeleccionado.primerApellido || ""
      } ${pagoSeleccionado.segundoApellido || ""}`.trim(),
      rfc: pagoSeleccionado.rfc || "N/A",
      cheque: pagoSeleccionado.cheque || "N/A",
      plaza: String(pagoSeleccionado.plazaId) || "N/A",
      nivel: pagoSeleccionado.descCategoria || "N/A",
      cct: pagoSeleccionado.claveCct || "N/A",
      ud: "N/A",
      estatus: pagoSeleccionado.status || "N/A",
      qnaPago: pagoSeleccionado.proc || "N/A",
      qnaInicio: pagoSeleccionado.desde || "N/A",
      qnaFin: pagoSeleccionado.hasta || "N/A",
      qnaProc: pagoSeleccionado.proc || "N/A",
      cuenta: "N/A",
      percepciones: formatCurrencyForPayload(
        pagoSeleccionado.totalPercepciones
      ),
      deducciones: formatCurrencyForPayload(pagoSeleccionado.totalDeducciones),
      liquido: formatCurrencyForPayload(pagoSeleccionado.totalNeto),
      listPercepciones: pagoSeleccionado.conceptos
        .filter((c) => c.tipoConcepto === "PERCEPCION")
        .map((p) => ({
          cpto: p.claveEstatal || "N/A",
          denominacion: p.descripcion || "N/A",
          desde: pagoSeleccionado.desde || "N/A",
          hasta: pagoSeleccionado.hasta || "N/A",
          importe: formatCurrencyForPayload(p.monto),
        })),
      listDeducciones: pagoSeleccionado.conceptos
        .filter((c) => c.tipoConcepto === "DEDUCCION")
        .map((d) => ({
          cpto: d.claveEstatal || "N/A",
          denominacion: d.descripcion || "N/A",
          desde: pagoSeleccionado.desde || "N/A",
          hasta: pagoSeleccionado.hasta || "N/A",
          importe: formatCurrencyForPayload(d.monto),
        })),
    };

    try {
      const url = `/recursos_humanos/reportes-pagos/pdfPagoQuincena`;
      const response = await axiosInstance.post(url, payload, {
        responseType: "blob",
      });

      const blob = response.data;
      const pdfUrl = window.URL.createObjectURL(blob);

      Swal.fire({
        title: "Reporte generado",
        html: `<iframe src="${pdfUrl}" style="width: 100%; height: 65vh;"></iframe>`,
        width: "65vw",
        showCancelButton: true,
        confirmButtonText: "Descargar",
        cancelButtonText: "Cerrar",
      }).then((result) => {
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `reporte_pago_${pagoSeleccionado.rfc}.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }
        URL.revokeObjectURL(pdfUrl);
      });
    } catch (error) {
      console.error("Error al generar el PDF:", error);
      Swal.fire("Alerta!", "No se pudo generar el PDF.", "info");
    }
  };

  const handleExportarPDFPeriodo = async () => {
    // Para el nombre del archivo, asegúrate de tener la variable correcta.
    // Usaré el 'nombre' del payload como ejemplo si 'selectedPagoDetails' no está disponible.
    const nombreEmpleadoParaArchivo = "OSCAR GUZMAN GOMEZ"; // Reemplaza esto con la variable correcta, ej: selectedPagoDetails.nombre

    const payload = {
      fecha: new Date().toLocaleDateString("es-MX", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
      }),
      nombre: "OSCAR GUZMAN GOMEZ",
      rfc: "00003434341",
      cheque: "45343453454",
      plaza: "7909WERDFEWF123434134",
      nivel: "23",
      cct: "32ET43421Q",
      estatus: "Cheque Pagado",
      qnaPago: "202414",
      qnaProc: "202424",
      cuenta: "007878634545",
      percepciones: "20,890.90",
      deducciones: "5,100.43",
      liquido: "15,890.40",
      listPercepciones: [
        {
          cpto: "01",
          denominacion: "sueldo",
          desde: "202415",
          hasta: "202415",
          importe: "4,089.20",
        },
        {
          cpto: "02",
          denominacion: "compensacion",
          desde: "202415",
          hasta: "202415",
          importe: "2,059.20",
        },
        {
          cpto: "03",
          denominacion: "beneficion supervivencia seg",
          desde: "202415",
          hasta: "202415",
          importe: "321.10",
        },
      ],
      listDeducciones: [
        {
          cpto: "50",
          denominacion: "ISR",
          desde: "202415",
          hasta: "202415",
          importe: "996.22",
        },
        {
          cpto: "52",
          denominacion: "Cuotas sindicales",
          desde: "202415",
          hasta: "202415",
          importe: "40.23",
        },
      ],
    };

    let pdfUrl = null; // Declarar la URL fuera del try para poder revocarla en el finally

    try {
      const url = `/recursos_humanos/reportes-pagos/pdfPagoPeriodo`;

      // 1. La respuesta de Axios contiene los datos directamente en 'response.data'
      const response = await axiosInstance.post(url, payload, {
        responseType: "blob", // Esto le dice a Axios que espere un blob
      });

      // El blob ya está en response.data
      const blob = response.data;
      pdfUrl = window.URL.createObjectURL(blob);

      // 2. Usar 'await' para esperar la respuesta del usuario en el Swal
      const result = await Swal.fire({
        title: "Reporte generado exitosamente",
        html: `<iframe src="${pdfUrl}" style="width: 100%; height: 65vh;"></iframe>`,
        width: "65vw",
        showCancelButton: true,
        confirmButtonText: "Descargar y continuar",
        cancelButtonText: "Solo continuar",
        allowOutsideClick: false,
      });

      // Si el usuario confirma, se inicia la descarga
      if (result.isConfirmed) {
        const a = document.createElement("a");
        a.href = pdfUrl;
        // 4. Usar una variable definida para el nombre del archivo
        a.download = `reporte_pago_${
          nombreEmpleadoParaArchivo || "desconocido"
        }.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
      }
    } catch (error) {
      console.error(
        "Hubo un problema con la petición de exportación a PDF por periodo:",
        error
      );

      // El error de Axios está en error.response
      const errorMessage =
        error.response?.data?.message || error.message || "Error desconocido";

      Swal.fire({
        title: "Error",
        text: `Error al generar el PDF del reporte por periodo. Por favor, inténtalo de nuevo. Detalles: ${errorMessage}`,
        icon: "error",
      });
    } finally {
      // 3. Revocar la URL del objeto en el bloque 'finally' para asegurar que se limpie
      // sin importar si la operación fue exitosa o falló.
      if (pdfUrl) {
        URL.revokeObjectURL(pdfUrl);
      }
    }
  };

  const getButtonTitle = () => {
    if (selectedPago) {
      const nombreCompleto = `${selectedPago.nombre || ""} ${
        selectedPago.primerApellido || ""
      } ${selectedPago.segundoApellido || ""}`.trim();
      return `Reporte por Conceptos de: ${nombreCompleto}`;
    }
    return "Reporte por Conceptos";
  };

  return (
    <>
      <Card title="Pagos">
        <FiltrosPagos
          filtros={filtros}
          setFiltros={setFiltros}
          onBuscar={() => handleBuscar(0)}
          loading={loading}
        />

        <TableContainer
          title="Pagos Filtrados"
          actionButtonTitle={getButtonTitle()}
          containerClassName="tabla-altura-fija"
          actionButtonClick={() => handleReportePorConepto(selectedPago)}
          actionButtonDisabled={!selectedPago}
          tableHeads={[
            "#",
            "NOMBRE",
            "PLAZA",
            "CT",
            "RFC",
            "CHEQUE",
            "Q.INI",
            "Q.FIN",
            "Q.PROC",
            "ESTATUS",
            "LIQ.",
            "OPC.",
          ]}
        >
          {!haBuscado && (
            <tr>
              <td
                colSpan="12"
                style={{ textAlign: "center", padding: "10rem 0" }}
              >
                Utilice los filtros para iniciar una búsqueda.
              </td>
            </tr>
          )}
          {loading && (
            <tr>
              <td
                colSpan="12"
                style={{ textAlign: "center", padding: "10rem 0" }}
              >
                Buscando...
              </td>
            </tr>
          )}
          {haBuscado && !loading && pagos.length === 0 && (
            <tr>
              <td
                colSpan="12"
                style={{ textAlign: "center", padding: "10rem 0" }}
              >
                No se encontraron resultados para tu búsqueda.
              </td>
            </tr>
          )}
          {haBuscado &&
            !loading &&
            pagos.length > 0 &&
            pagos.map((pago, index) => {
              const detallesParaModal = {
                rfc: pago.rfc,
                nombre: `${pago.nombre} ${pago.primerApellido} ${pago.segundoApellido}`,
                numEmp: pago.numeroEmpleado,
                plaza: pago.plazaId,
                nivelSueldo: pago.descCategoria,
                ct: pago.claveCct,
                ud: "N/A",
                estatus: pago.status || "N/A",
                qnaIni: pago.desde || "N/A",
                qnaFin: pago.hasta || "N/A",
                qnaProc: "N/A",
                noCuenta: "N/A",
                noCheque: "N/A",
                conceptos: pago.conceptos || [],
                totalNeto: pago.totalNeto,
                totalPercepciones: pago.totalPercepciones,
                totalDeducciones: pago.totalDeducciones,
              };

              const isSelected = selectedPago?.id === pago.id;

              return (
                <React.Fragment key={pago.id || pago.empleadoId}>
                  <tr
                    className={`fila-principal ${
                      isSelected ? "fila-seleccionada" : ""
                    }`}
                    onClick={() => handleRowClick(pago)}
                  >
                    <td className="td-columna-id text-center">
                      {paginationInfo.currentPage * paginationInfo.size +
                        index +
                        1}
                    </td>
                    <td
                      onClick={(e) => handleNameClick(e, pago)}
                      className="celda-nombre-clickable text-center"
                    >
                      {`${pago.nombre || ""} ${pago.primerApellido || ""} ${
                        pago.segundoApellido || ""
                      }`}
                    </td>
                    <td
                      onClick={(e) => handleRowToggle(e, pago, "plaza")}
                      className="celda-clickable text-center"
                    >
                      {pago.plazaId || "N/A"}
                    </td>
                    <td
                      onClick={(e) => handleRowToggle(e, pago, "empleado")}
                      className="celda-clickable text-center"
                    >
                      {pago.claveCct || "N/A"}
                    </td>
                    <td className="text-center">{pago.rfc || "N/A"}</td>
                    <td className="text-center">{pago.cheque || "N/A"}</td>
                    <td className="text-center">{pago.desde || "N/A"}</td>
                    <td className="text-center">{pago.hasta || "N/A"}</td>
                    <td className="text-center">{pago.proc || "N/A"}</td>
                    <td className="text-center">{pago.status || "-"}</td>
                    <td className="text-center">
                      {pago.totalNeto
                        ? parseFloat(pago.totalNeto).toLocaleString("es-MX", {
                            style: "currency",
                            currency: "MXN",
                          })
                        : "$0.00"}
                    </td>
                    <td className="celda-opciones-contenedor">
                      <Dropdown align="end" drop="end">
                        <Dropdown.Toggle
                          as="div"
                          className="bg-red-500 text-white rounded-circle d-flex align-items-center justify-content-center"
                          style={{
                            width: "36px",
                            height: "36px",
                            cursor: "pointer",
                          }}
                        >
                          <BsThreeDots size={20} />
                        </Dropdown.Toggle>
                        <Dropdown.Menu>
                          {/* <Dropdown.Item
                            key={`reporte${pago.id}`}
                            onClick={() => handleExportarPDFPeriodo()}
                          >
                            Reporte por conceptos
                          </Dropdown.Item> */}
                          <Dropdown.Item
                            key={`demasía${pago.id}`}
                            onClick={() =>
                              handleMarcarPagoIndividualEnDemasia(pago)
                            }
                          >
                            Marcar Pago en Demasía
                          </Dropdown.Item>
                        </Dropdown.Menu>
                      </Dropdown>
                    </td>
                  </tr>
                  {expandedRow.id === pago.id && (
                    <tr className="fila-detalle">
                      <td colSpan="12">
                        <div className="detalle-contenido p-3">
                          {expandedRow.type === "empleado" && (
                            <>
                              <p>
                                <strong>Nombre:</strong>{" "}
                                {`${pago.nombre} ${pago.primerApellido} ${pago.segundoApellido}`}
                              </p>
                              <p>
                                <strong>RFC:</strong> {pago.rfc}
                              </p>
                              <p>
                                <strong>CURP:</strong> {pago.curp || "N/A"}
                              </p>
                            </>
                          )}
                          {expandedRow.type === "plaza" && (
                            <>
                              <p>
                                <strong>Clave Centro de Trabajo:</strong>{" "}
                                {pago.claveCct}
                              </p>
                              <p>
                                <strong>Plaza ID:</strong> {pago.plazaId}
                              </p>
                              <p>
                                <strong>Puesto:</strong> {pago.descPuesto}
                              </p>
                              <p>
                                <strong>Clave Federal:</strong>{" "}
                                {pago.descClaveFederal}
                              </p>
                              <p>
                                <strong>Categoría:</strong> {pago.descCategoria}
                              </p>
                            </>
                          )}
                        </div>
                      </td>
                    </tr>
                  )}
                  {expandedDetailId === pago.id && (
                    <tr className="fila-detalle-pago">
                      <td colSpan="12" className="p-0 border-0">
                        <div className="p-3">
                          <ReportePagoDetalle
                            selectedPagoDetails={detallesParaModal}
                            percepciones={detallesParaModal.conceptos.filter(
                              (c) => c.tipoConcepto === "PERCEPCION"
                            )}
                            deducciones={detallesParaModal.conceptos.filter(
                              (c) => c.tipoConcepto === "DEDUCCION"
                            )}
                            totalNeto={detallesParaModal.totalNeto}
                            totalDeducciones={
                              detallesParaModal.totalDeducciones
                            }
                            totalPercepciones={
                              detallesParaModal.totalPercepciones
                            }
                            onExportarPDF={() => handleExportarPDF(pago)}
                          />
                        </div>
                      </td>
                    </tr>
                  )}
                </React.Fragment>
              );
            })}
        </TableContainer>
        {!loading && haBuscado && pagos.length > 0 && (
          <div className="d-flex justify-content-between align-items-center p-2">
            <span>
              Mostrando {pagos.length} de {paginationInfo.totalElements}{" "}
              resultados
            </span>
            <div className="d-flex gap-2">
              <Button
                onClick={() => handlePageChange(paginationInfo.currentPage - 1)}
                disabled={paginationInfo.currentPage === 0}
              >
                Anterior
              </Button>
              <span>
                Página {paginationInfo.currentPage + 1} de{" "}
                {paginationInfo.totalPages}
              </span>
              <Button
                onClick={() => handlePageChange(paginationInfo.currentPage + 1)}
                disabled={
                  paginationInfo.currentPage >= paginationInfo.totalPages - 1
                }
              >
                Siguiente
              </Button>
            </div>
          </div>
        )}
      </Card>
    </>
  );
}

export default PantallaBusquedaConTailwind;
