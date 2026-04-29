import EmpleadoService from "@services/empleado.service";
import React, { useState, useRef, useEffect } from "react";
import { Form, Button, Spinner } from "react-bootstrap";

/**
 * Un componente de búsqueda que permite encontrar un empleado por RFC, nombre o número.
 * @param {object} props - Propiedades del componente.
 * @param {function} props.onEmpleadoSeleccionado - La función que se llamará cuando un empleado sea seleccionado.
 */
const BuscadorEmpleado = ({ onEmpleadoSeleccionado }) => {
  // --- ESTADOS Y REFERENCIAS ---
  const [criterio, setCriterio] = useState("");
  const [resultados, setResultados] = useState([]);
  const [mostrarResultados, setMostrarResultados] = useState(false);
  const [highlightedIndex, setHighlightedIndex] = useState(0); // Índice para resaltar con teclado
  const [cargando, setCargando] = useState(false);
  const [error, setError] = useState("");
  const optionRefs = useRef([]); // Referencias para hacer scroll a la opción seleccionada

  // --- LÓGICA DE BÚSQUEDA ---
  const handleBuscar = async () => {
    if (!criterio.trim()) {
      setError("El criterio de búsqueda no puede estar vacío.");
      setResultados([]);
      setMostrarResultados(true);
      return;
    }
    setCargando(true);
    setError("");
    setResultados([]);

    try {
      // Usamos el endpoint que creamos anteriormente
      const response = await EmpleadoService.getEmpleadoByBuscar(criterio);

      console.log(response);

      if (response.status === 204) {
        // 204 No Content significa que la búsqueda fue exitosa pero no arrojó resultados
        setError("No se encontraron empleados con ese criterio.");
        setResultados([]);
      } else {
        const data = await response.data;
        setResultados(data);
      }
    } catch (err) {
      setError("Error al conectar con el servicio. Inténtalo de nuevo.");
      console.error("Error en la búsqueda:", err);
    } finally {
      setCargando(false);
      setMostrarResultados(true);
      setHighlightedIndex(0); // Resaltar el primer resultado
    }
  };

  // --- LÓGICA DE SELECCIÓN ---
  const handleSeleccionar = (empleado) => {
    onEmpleadoSeleccionado(empleado);
    const nombreCompleto = `${empleado.empleado.persona.nombre} ${empleado.empleado.persona.primerApellido}`;
    setCriterio(nombreCompleto);
    setMostrarResultados(false);
    setResultados([]);
    setError("");
  };

  // --- MANEJO DE TECLADO ---
  const handleKeyDown = (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      if (mostrarResultados && resultados[highlightedIndex]) {
        handleSeleccionar(resultados[highlightedIndex]);
      } else {
        handleBuscar();
      }
    } else if (e.key === "ArrowDown") {
      e.preventDefault();
      setHighlightedIndex((prev) =>
        prev < resultados.length - 1 ? prev + 1 : 0
      );
    } else if (e.key === "ArrowUp") {
      e.preventDefault();
      setHighlightedIndex((prev) =>
        prev > 0 ? prev - 1 : resultados.length - 1
      );
    } else if (e.key === "Escape") {
      setMostrarResultados(false);
    }
  };

  // Efecto para hacer scroll automático al elemento resaltado
  useEffect(() => {
    if (highlightedIndex >= 0 && optionRefs.current[highlightedIndex]) {
      optionRefs.current[highlightedIndex].scrollIntoView({
        behavior: "smooth",
        block: "nearest",
      });
    }
  }, [highlightedIndex]);

  // --- RENDERIZADO DEL COMPONENTE ---
  return (
    <Form.Group className="mb-3">
      <Form.Label className="fw-bold">Buscar Empleado:</Form.Label>
      <div className="d-flex align-items-center gap-2">
        <div className="flex-grow-1 position-relative">
          <Form.Control
            type="text"
            placeholder="Buscar por RFC, Nombre o Número de Empleado..."
            value={criterio}
            onChange={(e) => {
              setCriterio(e.target.value);
              if (error) setError("");
            }}
            onKeyDown={handleKeyDown}
          />
          {mostrarResultados && (
            <div
              style={{
                position: "absolute",
                zIndex: 1000,
                width: "100%",
                maxHeight: "200px",
                overflowY: "auto",
                border: "1px solid #ccc",
                borderRadius: ".25rem",
                backgroundColor: "white",
                marginTop: "4px",
              }}
            >
              {cargando && (
                <div className="p-2 text-center text-muted">Buscando...</div>
              )}
              {error && (
                <div className="p-2 text-center text-danger">{error}</div>
              )}
              {!cargando &&
                !error &&
                resultados.map((resultado, index) => (
                  <div
                    key={resultado.empleado.idNumeroEmpleado}
                    ref={(el) => (optionRefs.current[index] = el)}
                    className={`px-3 py-2 ${
                      highlightedIndex === index ? "bg-primary text-white" : ""
                    }`}
                    style={{
                      cursor: "pointer",
                      borderBottom: "1px solid #eee",
                    }}
                    onClick={() => handleSeleccionar(resultado)}
                    onMouseEnter={() => setHighlightedIndex(index)} // Opcional: Resaltar con el mouse
                  >
                    <strong>{resultado.empleado.persona.rfc}</strong> -{" "}
                    {resultado.empleado.persona.nombre}{" "}
                    {resultado.empleado.persona.primerApellido}{" "}
                    {resultado.empleado.persona.segundoApellido}
                  </div>
                ))}
            </div>
          )}
        </div>
        <Button
          variant="outline-secondary"
          onClick={handleBuscar}
          disabled={cargando}
        >
          {cargando ? (
            <Spinner as="span" animation="border" size="sm" />
          ) : (
            "Buscar"
          )}
        </Button>
      </div>
    </Form.Group>
  );
};

export default BuscadorEmpleado;
