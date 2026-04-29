import React, { useState, useEffect, useCallback } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import Card from "@utilitiesComponents/card/Card";
import "./Pagos.css";
import TableContainer from "@common/TableContainer";
import Swal from "sweetalert2";
import { Dropdown, Button } from "react-bootstrap";
import { BsThreeDots } from "react-icons/bs";
import { MdArrowBack } from "react-icons/md";
import pagosConceptosService from "@services/pagosConceptos.service";
import { STATUS } from "@utils/constantes-sistema/statusPagos";
import { axiosInstance } from "@utils/axios.config";

const percepcionesOpciones = [
  { value: "01", label: "01-SUELDO" },
  { value: "02", label: "02-COMPENSACION" },
  { value: "03", label: "03-AGUINALDO" },
  { value: "04", label: "04-PRIMA VACACIONAL" },
  { value: "05", label: "05-BENEFICIO DE SUPERVIVENCIA SEG SOC" },
  { value: "06", label: "06-EST 35 AÑOS DE SERV" },
  { value: "07", label: "07-EST AL PERSONAL" },
  { value: "08", label: "08-EST DE CM XV ETAPA" },
  { value: "09", label: "09-ASIGNACION DOC" },
  { value: "10", label: "10-MATERIAL DIDACTICO" },
  { value: "11", label: "11-CARRERA ADMIVA NIVEL 3" },
  { value: "13", label: "13-DESPENSA" },
  { value: "14", label: "14-ASIGNACION PEDAGOGICA" },
  { value: "15", label: "15-QUINQUENIOS DOC Y ADMVO" },
  { value: "16", label: "16-FORTALECIMIENTO CURRICULAR" },
];

const deduccionesOpciones = [
  { value: "50", label: "I S R" },
  { value: "52", label: "CUOTAS SINDICALES" },
  { value: "CUOTA_ISSSTEZAC", label: "CUOTA ISSSTEZAC" },
  { value: "INBURSA", label: "INBURSA" },
  { value: "CREDITO_INFONAVIT", label: "CRÉDITO INFONAVIT" },
  { value: "FONDO_AHORRO", label: "FONDO DE AHORRO" },
];

const statusDisponibles = STATUS.filter(
  (status) => status.value !== "PRE_NOMINA"
);

const ConceptosEstatalesPage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const empleado = location.state?.empleado;
  const pagoSeleccionado = location.state?.pagoSeleccionado;
  const filtrosAplicados = location.state?.filtrosAplicados;

  const [totalImporte, setTotalImporte] = useState(0);
  const [openActionMenuIndex, setOpenActionMenuIndex] = useState(null);

  const [filtros, setFiltros] = useState({
    tipoConcepto: "TODOS",
    claveEstatal: "",
    status: "TODOS",
  });
  const [searchResults, setSearchResults] = useState([]);
  const [loading, setLoading] = useState(false);
  const [haBuscado, setHaBuscado] = useState(false);
  const [showConfirmModal, setShowConfirmModal] = useState(false);

  const [modalMessage, setModalMessage] = useState("");
  const [itemToConfirm, setItemToConfirm] = useState(null);
  const [paginationInfo, setPaginationInfo] = useState({
    currentPage: 0,
    totalPages: 0,
    totalElements: 0,
    size: 1000,
  });

  useEffect(() => {
    if (!empleado || !pagoSeleccionado) {
      Swal.fire(
        "Error",
        "No se recibieron datos del empleado o del pago para mostrar.",
        "error"
      );
      navigate(-1);
    }
  }, [empleado, pagoSeleccionado, navigate]);

  const handleBuscar = useCallback(
    async (page = 0) => {
      setLoading(true);
      setHaBuscado(true);

      const filtrosParaApi = [];

      if (empleado?.rfc) {
        filtrosParaApi.push({
          campo: "rfc",
          operador: "=",
          valor: empleado.rfc,
        });
      }
      if (filtros.claveEstatal) {
        filtrosParaApi.push({
          campo: "conceptos.claveEstatal",
          operador: "=",
          valor: filtros.claveEstatal,
        });
      }
      if (pagoSeleccionado?.desde) {
        filtrosParaApi.push({
          campo: "desde",
          operador: ">=",
          valor: pagoSeleccionado.desde,
        });
      }
      if (pagoSeleccionado?.hasta) {
        filtrosParaApi.push({
          campo: "hasta",
          operador: "<=",
          valor: pagoSeleccionado.hasta,
        });
      }
      if (filtros.status && filtros.status !== "TODOS") {
        filtrosParaApi.push({
          campo: "conceptos.status",
          operador: "=",
          valor: filtros.status,
        });
      } else {
        filtrosParaApi.push({
          campo: "conceptos.status",
          operador: "!=",
          valor: "PRE_NOMINA",
        });
      }
      const body = { filtros: filtrosParaApi };
      console.log("Buscando:", JSON.stringify(body, null, 2));
      try {
        const data = await pagosConceptosService.buscarConceptos(
          body,
          page,
          paginationInfo.size
        );
        if (data && Array.isArray(data.content)) {
          const conceptosDeLaPagina = data.content.flatMap((pago) =>
            pago.conceptos
              .filter((c) => {
                if (filtros.tipoConcepto === "TODOS") {
                  return true;
                }
                return c.tipoConcepto === filtros.tipoConcepto;
              })
              .map((concepto) => ({
                ...concepto,
                uniqueId: `${pago.id}-${concepto.id}`,
                plaza: pago.plazaId,
                cheque: pago.cheque || "N/A",
                monto: concepto.monto || 0,
                estatusPago: concepto.status || "N/A",
              }))
          );

          const conceptosUnicos = Array.from(
            new Map(
              conceptosDeLaPagina.map((item) => [item.uniqueId, item])
            ).values()
          );
          setSearchResults(conceptosUnicos);

          const total = conceptosUnicos.reduce(
            (acc, item) => acc + item.monto,
            0
          );
          setTotalImporte(total);

          setPaginationInfo({
            currentPage: data.number,
            totalPages: data.totalPages,
            totalElements: data.totalElements,
            size: data.size,
          });
        } else {
          setSearchResults([]);
          setTotalImporte(0);
          console.warn("API response is not in the expected format:", data);
        }
      } catch (error) {
        console.error("Error en la búsqueda de conceptos:", error);
        setSearchResults([]);
        Swal.fire(
          "Información",
          "No se encontraron conceptos, intente con otro filtro.",
          "info"
        );
      } finally {
        setLoading(false);
      }
    },
    [filtros, empleado, pagoSeleccionado, paginationInfo.size]
  );

  const handleGoBack = () => {
    navigate(-1);
  };

  const handleFiltroChange = (e) => {
    const { name, value } = e.target;
    setFiltros((prev) => ({ ...prev, [name]: value }));
  };

  const handleTipoConceptoChange = (e) => {
    const newTipoConcepto = e.target.value;
    setFiltros({
      ...filtros,
      tipoConcepto: newTipoConcepto,
      claveEstatal: "",
    });
  };

  const formatCurrency = (amount) => {
    const number = parseFloat(amount);
    return isNaN(number)
      ? "$0.00"
      : number.toLocaleString("es-MX", { style: "currency", currency: "MXN" });
  };

  const handleMarcarPagoDemacia = (item) => {
    const message = `El concepto por ${formatCurrency(
      item.monto
    )}, se marcará como pago en Demasía`;
    setModalMessage(message);
    setItemToConfirm(item);
    setShowConfirmModal(true);
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < paginationInfo.totalPages) {
      handleBuscar(newPage);
    }
  };

  const handleConfirmAction = async () => {
    if (itemToConfirm) {
      try {
        const response = await pagosConceptosService.actualizarStatusConcepto(
          itemToConfirm.id,
          "PAGO_DEMASIA"
        );
        if (Array.isArray(response) && response.length === 0) {
          throw new Error("La respuesta del servicio no fue exitosa.");
        }
        Swal.fire(
          "¡Éxito!",
          "El estatus del concepto ha sido actualizado.",
          "success"
        );
        handleBuscar(paginationInfo.currentPage);
      } catch (error) {
        console.error("Error al confirmar la acción:", error);
        Swal.fire(
          "Error",
          "No se pudo actualizar el estatus del concepto. Revise la consola para más detalles.",
          "error"
        );
      }
    }
    setShowConfirmModal(false);
    setItemToConfirm(null);
  };

  const handleGeneratePdf = async () => {
    const url = `/recursos_humanos/reportes-pagos/pdfPagoIngresoConcepto`;

    const today = new Date();
    const fechaActual = today.toLocaleDateString("es-MX");

    const registrosParaPdf = searchResults.map((item) => ({
      plaza: item.plaza,
      cheque: item.cheque || "N/A",
      qnaInicio: item.desde || "N/A",
      qnaFin: item.hasta || "N/A",
      liquido: item.monto.toString(),
    }));

    let prefijoConcepto = "";
    let labelConcepto = "";
    const opciones =
      filtros.tipoConcepto === "PERCEPCION"
        ? percepcionesOpciones
        : deduccionesOpciones;
    const opcionSeleccionada = opciones.find(
      (opt) => opt.value === filtros.claveEstatal
    );
    if (opcionSeleccionada) {
      prefijoConcepto = opcionSeleccionada.value;
      labelConcepto = opcionSeleccionada.label
        .split("-")
        .slice(1)
        .join("-")
        .trim();
    } else {
      labelConcepto = "TODOS";
    }

    const tipoConceptoFinal = `${prefijoConcepto} ${labelConcepto}`.trim();

    const payload = {
      fecha: fechaActual,
      nombre: empleado?.nombre || "N/A",
      rfc: empleado?.rfc || "N/A",
      tipoConcepto: tipoConceptoFinal,
      qnaInicio: pagoSeleccionado?.desde || "N/A",
      qnaFin: pagoSeleccionado?.hasta || "N/A",
      total: totalImporte.toString(),
      registros: registrosParaPdf,
    };

    try {
      const response = await axiosInstance.post(url, payload, {
        responseType: "blob",
      });

      const blob = response.data;
      const pdfUrl = window.URL.createObjectURL(blob);

      Swal.fire({
        title: "Reporte generado exitosamente",
        html: `<iframe src="${pdfUrl}" style="width: 100%; height: 65vh;"></iframe>`,
        width: "65vw",
        showCancelButton: true,
        confirmButtonText: "Descargar",
        cancelButtonText: "Cerrar",
      }).then((result) => {
        if (result.isConfirmed) {
          const a = document.createElement("a");
          a.href = pdfUrl;
          a.download = `reporte_conceptos_${empleado?.rfc || "empleado"}.pdf`;
          document.body.appendChild(a);
          a.click();
          document.body.removeChild(a);
        }
        URL.revokeObjectURL(pdfUrl);
      });
    } catch (error) {
      let errorText = "Hubo un problema al intentar generar el PDF.";

      if (error.response && error.response.data) {
        // Si la respuesta de error es un Blob, intentamos leerla como texto
        if (error.response.data instanceof Blob) {
          try {
            errorText = await error.response.data.text();
          } catch (e) {
            console.error("No se pudo leer el blob del error", e);
          }
        } else {
          errorText =
            typeof error.response.data === "object"
              ? JSON.stringify(error.response.data)
              : error.response.data;
        }
      }

      Swal.fire("Error", `No se pudo generar el PDF: ${errorText}`, "error");
    }
  };

  const obtenerOpcionesDeConcepto = () => {
    const percepciones = percepcionesOpciones || [];
    const deducciones = deduccionesOpciones || [];

    let opciones;

    if (filtros.tipoConcepto === "PERCEPCION") {
      opciones = percepciones;
    } else if (filtros.tipoConcepto === "DEDUCCION") {
      opciones = deducciones;
    } else {
      opciones = [...percepciones, ...deducciones];
    }
    return opciones;
  };

  const opcionesDeEstatusParaSelect = [
    { value: "TODOS", label: "TODOS LOS ESTATUS" },
    ...statusDisponibles,
  ];

  return (
    <div className="pantalla-conceptos-estatales-container">
      <Card title="Reporte por Conceptos">
        <div className="modal-header-info">
          <p>
            <strong>Nombre:</strong> {empleado?.nombre || "N/A"}
          </p>
          <p>
            <strong>RFC:</strong> {empleado?.rfc || "N/A"}
          </p>
          <p>
            <strong>Número Empleado:</strong>{" "}
            {empleado?.numeroEmpleado || "N/A"}
          </p>
          <p className="filtro-fecha-activo">
            <strong>
              De la quincena {pagoSeleccionado?.desde || "N/A"} a la{" "}
              {pagoSeleccionado?.hasta || "N/A"}
            </strong>
          </p>
        </div>

        <div className="modal-body-conceptos">
          <div className="radio-group">
            <label>
              <input
                type="radio"
                name="tipoConcepto"
                value="TODOS"
                checked={filtros.tipoConcepto === "TODOS"}
                onChange={handleTipoConceptoChange}
              />
              Todos
            </label>
            <label>
              <input
                type="radio"
                name="tipoConcepto"
                value="PERCEPCION"
                checked={filtros.tipoConcepto === "PERCEPCION"}
                onChange={handleTipoConceptoChange}
              />
              Percepción
            </label>
            <label>
              <input
                type="radio"
                name="tipoConcepto"
                value="DEDUCCION"
                checked={filtros.tipoConcepto === "DEDUCCION"}
                onChange={handleTipoConceptoChange}
              />
              Deducción
            </label>
          </div>
          <select
            name="claveEstatal"
            value={filtros.claveEstatal}
            onChange={handleFiltroChange}
            className="form-input-select"
          >
            <option value="">TODOS LOS CONCEPTOS</option>
            {obtenerOpcionesDeConcepto().map((opt) => (
              <option key={opt.value} value={opt.value}>
                {opt.label}
              </option>
            ))}
          </select>
          <select
            name="status"
            value={filtros.status}
            onChange={handleFiltroChange}
            className="form-input-select"
          >
            {opcionesDeEstatusParaSelect.map((opt) => (
              <option key={opt.value} value={opt.value}>
                {opt.label}
              </option>
            ))}
          </select>
          <div className="d-flex gap-2" style={{ flex: 1 }}>
            <Button
              variant="primary"
              className="w-100"
              onClick={() => handleBuscar(0)}
              disabled={loading}
            >
              {loading ? "Buscando..." : "Buscar"}
            </Button>
            <Button
              onClick={handleGeneratePdf}
              variant="primary"
              disabled={searchResults.length === 0}
              className="w-100"
            >
              Generar PDF
            </Button>
          </div>
        </div>
        <div className="mt-4">
          <TableContainer
            title="Resultados de la Búsqueda"
            containerClassName="tabla-con-scroll"
            tableHeads={[
              "ID",
              "CLAVE ESTATAL",
              "DESCRIPCIÓN",
              "Q.INICIO",
              "Q.FIN",
              "CHEQUE",
              "ESTATUS",
              "IMPORTE",
              "ACCIONES",
            ]}
          >
            {loading && (
              <tr>
                <td
                  colSpan="9"
                  style={{ textAlign: "center", padding: "5rem 0" }}
                >
                  Buscando...
                </td>
              </tr>
            )}
            {!loading && haBuscado && searchResults.length === 0 && (
              <tr>
                <td
                  colSpan="9"
                  style={{ textAlign: "center", padding: "5rem 0" }}
                >
                  No se encontraron resultados para tu búsqueda.
                </td>
              </tr>
            )}
            {!loading && !haBuscado && (
              <tr>
                <td
                  colSpan="9"
                  style={{ textAlign: "center", padding: "5rem 0" }}
                >
                  Utiliza los filtros para realizar una búsqueda.
                </td>
              </tr>
            )}
            {!loading &&
              searchResults.map((item) => (
                <tr key={item.uniqueId}>
                  <td className="text-center">{item.id}</td>
                  <td className="text-center">{item.claveEstatal}</td>
                  <td className="text-center">{item.descripcion}</td>
                  <td className="text-center">{item.desde || "N/A"}</td>
                  <td className="text-center">{item.hasta || "N/A"}</td>
                  <td className="text-center">{item.cheque}</td>
                  <td className="text-center">{item.estatusPago}</td>
                  <td className="text-center">{formatCurrency(item.monto)}</td>
                  <td className="text-center">
                    <Dropdown align="end">
                      <Dropdown.Toggle
                        as="div"
                        style={{
                          width: "36px",
                          height: "36px",
                          cursor: "pointer",
                        }}
                      >
                        <BsThreeDots size={15} />
                      </Dropdown.Toggle>
                      <Dropdown.Menu>
                        <Dropdown.Item
                          onClick={() => handleMarcarPagoDemacia(item)}
                        >
                          Marcar Pago en Demasía
                        </Dropdown.Item>
                      </Dropdown.Menu>
                    </Dropdown>
                  </td>
                </tr>
              ))}
          </TableContainer>
        </div>
        {!loading && haBuscado && searchResults.length > 0 && (
          <div className="d-flex justify-content-between align-items-center p-2 mt-3">
            <span>
              Mostrando resultados para {paginationInfo.totalElements} conceptos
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
        <div className="d-flex justify-content-end mt-3">
          <button className="btn" onClick={handleGoBack}>
            <MdArrowBack className="fs-3" /> Regresar a la consulta
          </button>
        </div>
      </Card>

      {showConfirmModal && (
        <div className="modal-overlay">
          <div className="modal-content-confirmacion">
            <p className="modal-message">{modalMessage}</p>
            <div className="modal-actions-confirmacion">
              <button
                className="boton-aceptar-confirmacion"
                onClick={handleConfirmAction}
              >
                Aceptar
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default ConceptosEstatalesPage;
