import EmpleadoService from "@services/empleado.service";
import React, { useState, useRef, useEffect } from "react";
import { Form, Button } from "react-bootstrap";
import { loadHook as loadState } from "@utils/lattice-design";
import PlazaService from "@services/plaza.service";
import pagosConceptosService from "@services/pagosConceptos.service";

const BusquedaEmpleadoRFC = ({
  onEmpleadoSeleccionado,
  statusToSearch = "PAGO_DEMASIA",
}) => {
  const [isLoading, setIsLoading] = loadState("useLoader");
  const [busqueda, setBusqueda] = useState("");
  const [resultados, setResultados] = useState([]);
  const [mensajeBusqueda, setMensajeBusqueda] = useState("");
  const [highlightedIndex, setHighlightedIndex] = useState(-1);
  const optionRefs = useRef([]);

  const [empleadoId, setEmpleadoId] = useState(null); //  nuevo estado local
  const [historicoData, setHistoricoData] = useState(null); //  nuevo (objeto del servicio)
  const [loadingHistorico, setLoadingHistorico] = useState(false); //  falta esta

  const handleBuscar = async () => {
    setIsLoading(true);
    setMensajeBusqueda("");
    setResultados([]);
    const filtro = busqueda.trim().toUpperCase();

    if (!filtro) {
      setMensajeBusqueda("Por favor, ingrese un RFC para buscar.");
      setIsLoading(false);
      return;
    }

    try {
      const empleados = await EmpleadoService.getEmpleadosPaginados(
        "",
        "",
        filtro
      );

      if (empleados?.content?.length > 0) {
        setResultados(empleados.content);
        setHighlightedIndex(0);

        // guardar idNumeroEmpleado del primero en el estado local
        setEmpleadoId(empleados.content[0].idNumeroEmpleado);
        console.log(
          "Empleado encontrado:",
          empleados.content[0].idNumeroEmpleado
        );
      } else {
        setMensajeBusqueda("No se encontraron empleados con ese RFC.");
      }
    } catch (error) {
      console.error("Error al buscar empleados:", error);
      setMensajeBusqueda("Error en la búsqueda, intenta de nuevo.");
    } finally {
      setIsLoading(false);
    }
  };

  // Transforma una plaza del histórico al shape de la tabla
  const mapPlazaHistoricoToRow = (p) => ({
    cod: p?.codigoPago ?? p?.cod ?? "-", // Código de Pago
    unidad: p?.unidad ?? "-", // Unidad
    subUnidad: p?.subUnidad ?? "-", // Sub Unidad
    cvefed: p?.puesto?.cvefed ?? p?.cvefed ?? "-", // Clave Federal
    horas: p?.horas ?? "-", // ← esto conserva el 0                             // Horas
    nivel_sueldo: p?.puesto?.categoriaName ?? p?.nivel_sueldo ?? "-", // Nivel de Sueldo
    motivo: p?.motivo ?? "-", // Motivo (si no viene en API, queda "-")
    estatus: p?.hasta ? "Inactivo" : "Activo", // Estatus (derivado de 'hasta')
  });

  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      if (resultados.length > 0 && highlightedIndex >= 0) {
        handleSeleccionar(resultados[highlightedIndex]);
      } else {
        handleBuscar();
      }
    } else if (e.key === "ArrowDown") {
      setHighlightedIndex((prev) =>
        prev < resultados.length - 1 ? prev + 1 : prev
      );
    } else if (e.key === "ArrowUp") {
      setHighlightedIndex((prev) => (prev > 0 ? prev - 1 : 0));
    } else if (e.key === "Tab" || e.key === "Escape") {
      setResultados([]);
      setMensajeBusqueda("");
    }
  };

  const handleSeleccionar = async (empleado) => {
    setIsLoading(true);
    setBusqueda(empleado.persona.rfc);
    setResultados([]);

    try {
      // conceptos
      const filtros = [
        { campo: "rfc", operador: "=", valor: empleado.persona.rfc },
        { campo: "conceptos.status", operador: "in", valor: statusToSearch },
      ];
      const promisePagos = pagosConceptosService.buscarConceptos({ filtros });
      const promiseHistorico = EmpleadoService.getHistoricoPlazasByEmpleadoId(
        empleado.idNumeroEmpleado
      );

      const [
        respuestaPagos,
        historicoData, 
      ] = await Promise.all([promisePagos, promiseHistorico]);
      const pagosEncontrados = respuestaPagos?.content ?? [];
      const ctEmpleado = empleado?.ct ?? pagosEncontrados[0]?.claveCct ?? null;

      const searchResult = pagosEncontrados.flatMap((pago) =>
        (pago?.conceptos ?? []).map((concepto) => ({
          ...concepto,
          pagoId: pago?.id,
          cheque: pago?.cheque,
          plazaId: pago?.plazaId,
          nombreEmpleado: [pago?.nombre, pago?.primerApellido]
            .filter(Boolean)
            .join(" "),
        }))
      );
      const plazasActuales = historicoData?.plazas_actuales ?? [];
      const plazasHistoricas =
        historicoData?.plazas_historicos ??
        historicoData?.plazas_historicas ??
        [];
      const historicoPlazas = [...plazasActuales, ...plazasHistoricas].map(
        mapPlazaHistoricoToRow
      );
      const regionEmpleado =
        historicoData?.plazas_actuales?.[0]?.region ?? null;
      const empleadoCompleto = {
        ...empleado,
        historicoPlazas,
        conceptosDemasia: searchResult,
        cct: ctEmpleado,
        region: regionEmpleado, 
      };
      console.log("DATA EMPLEADO FINAL----->",empleadoCompleto)
      onEmpleadoSeleccionado?.(empleadoCompleto);
    } catch (error) {
      console.error("Error al obtener los detalles del empleado:", error);
      setMensajeBusqueda("No fue posible obtener los detalles del empleado.");
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (highlightedIndex >= 0 && optionRefs.current[highlightedIndex]) {
      optionRefs.current[highlightedIndex].scrollIntoView({
        behavior: "smooth",
        block: "nearest",
      });
    }
  }, [highlightedIndex]);

  return (
    <Form.Group className="mb-3">
      <Form.Label className="fw-bold">Buscar RFC del Empleado:</Form.Label>
      <div className="d-flex align-items-center gap-2">
        <div className="flex-grow-1 position-relative">
          <Form.Control
            type="text"
            placeholder="Escribe el RFC"
            value={busqueda}
            onChange={(e) => {
              setBusqueda(e.target.value.toUpperCase());
              if (resultados.length > 0) setResultados([]);
              if (mensajeBusqueda) setMensajeBusqueda("");
            }}
            onKeyDown={handleKeyDown}
          />
          {resultados.length > 0 && (
            <div
              style={{
                maxHeight: 150,
                overflowY: "auto",
                border: "1px solid #ccc",
                marginTop: 4,
                position: "absolute",
                width: "100%",
                zIndex: 1000,
                backgroundColor: "white",
              }}
            >
              {resultados.map((empleado, index) => (
                <div
                  key={empleado.idNumeroEmpleado}
                  ref={(el) => (optionRefs.current[index] = el)}
                  className={`px-2 py-1 ${
                    highlightedIndex === index ? "bg-secondary text-white" : ""
                  }`}
                  style={{ cursor: "pointer", borderBottom: "1px solid #eee" }}
                  onClick={() => handleSeleccionar(empleado)}
                >
                  <strong>{empleado.persona.rfc}</strong> -{" "}
                  {empleado.persona.nombre} {empleado.persona.primerApellido}{" "}
                  {empleado.persona.segundoApellido}
                </div>
              ))}
            </div>
          )}
        </div>

        <Button variant="primary" onClick={handleBuscar}>
          Buscar
        </Button>
      </div>
    </Form.Group>
  );
};

export default BusquedaEmpleadoRFC;
